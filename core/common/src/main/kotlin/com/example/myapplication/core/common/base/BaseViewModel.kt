package com.example.myapplication.core.common.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.core.common.result.Result
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Base ViewModel class providing common functionality.
 *
 * Features:
 * - Standardized error handling
 * - Loading state management
 * - Safe coroutine launching with exception handling
 */
abstract class BaseViewModel<State : UiState, Event : UiEvent> : ViewModel() {

    private val _uiState = MutableStateFlow(initialState())
    val uiState: StateFlow<State> = _uiState.asStateFlow()

    protected val currentState: State get() = _uiState.value

    private val _events = MutableSharedFlow<Event>()
    val events: SharedFlow<Event> = _events.asSharedFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableSharedFlow<AppException>()
    val error: SharedFlow<AppException> = _error.asSharedFlow()

    protected abstract fun initialState(): State

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        viewModelScope.launch {
            handleException(throwable)
        }
    }

    protected fun updateState(reducer: State.() -> State) {
        _uiState.value = currentState.reducer()
    }

    protected fun sendEvent(event: Event) {
        viewModelScope.launch {
            _events.emit(event)
        }
    }

    protected fun setLoading(isLoading: Boolean) {
        _isLoading.value = isLoading
    }

    protected suspend fun emitError(exception: AppException) {
        _error.emit(exception)
    }

    protected fun launchSafe(
        onError: ((Throwable) -> Unit)? = null,
        block: suspend CoroutineScope.() -> Unit,
    ): Job {
        return viewModelScope.launch(exceptionHandler) {
            try {
                block()
            } catch (e: Exception) {
                onError?.invoke(e) ?: handleException(e)
            }
        }
    }

    protected fun <T> launchWithResult(
        onLoading: () -> Unit = { setLoading(true) },
        onSuccess: (T) -> Unit,
        onError: (AppException) -> Unit = { viewModelScope.launch { emitError(it) } },
        onComplete: () -> Unit = { setLoading(false) },
        block: suspend () -> Result<T>,
    ): Job {
        return viewModelScope.launch(exceptionHandler) {
            onLoading()
            when (val result = block()) {
                is Result.Success -> onSuccess(result.data)
                is Result.Error -> onError(result.exception)
                is Result.Loading -> { /* Already handled by onLoading */ }
            }
            onComplete()
        }
    }

    private suspend fun handleException(throwable: Throwable) {
        val exception = when (throwable) {
            is AppException -> throwable
            else -> AppException.Unknown(throwable.message ?: "Unknown error", throwable)
        }
        emitError(exception)
    }
}

/**
 * Marker interface for UI State
 */
interface UiState

/**
 * Marker interface for UI Events (one-time events)
 */
interface UiEvent
