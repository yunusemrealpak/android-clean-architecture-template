package com.example.myapplication.feature.home.presentation.home

import androidx.lifecycle.viewModelScope
import com.example.myapplication.core.common.base.BaseViewModel
import com.example.myapplication.core.common.base.UiEvent
import com.example.myapplication.core.common.base.UiState
import com.example.myapplication.core.common.result.AppException
import com.example.myapplication.core.common.result.Result
import com.example.myapplication.feature.home.domain.model.User
import com.example.myapplication.feature.home.domain.usecase.GetUsersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getUsersUseCase: GetUsersUseCase,
) : BaseViewModel<HomeUiState, HomeEvent>() {

    override fun initialState(): HomeUiState = HomeUiState()

    init {
        loadUsers()
    }

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.RefreshUsers -> refreshUsers()
            is HomeAction.UserClicked -> onUserClicked(action.user)
        }
    }

    private fun loadUsers() {
        getUsersUseCase()
            .onEach { result ->
                when (result) {
                    is Result.Loading -> {
                        updateState { copy(isLoading = true, error = null) }
                    }
                    is Result.Success -> {
                        updateState {
                            copy(
                                isLoading = false,
                                users = result.data,
                                error = null,
                            )
                        }
                    }
                    is Result.Error -> {
                        updateState {
                            copy(
                                isLoading = false,
                                error = result.exception,
                            )
                        }
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun refreshUsers() {
        loadUsers()
    }

    private fun onUserClicked(user: User) {
        sendEvent(HomeEvent.NavigateToUserDetail(user.id))
    }
}

data class HomeUiState(
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val error: AppException? = null,
) : UiState

sealed interface HomeEvent : UiEvent {
    data class NavigateToUserDetail(val userId: String) : HomeEvent
    data class ShowError(val message: String) : HomeEvent
}

sealed interface HomeAction {
    data object RefreshUsers : HomeAction
    data class UserClicked(val user: User) : HomeAction
}
