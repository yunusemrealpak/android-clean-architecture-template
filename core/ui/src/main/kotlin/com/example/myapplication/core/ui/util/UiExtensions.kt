package com.example.myapplication.core.ui.util

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.flow.Flow

/**
 * Collects a Flow in a lifecycle-aware manner.
 *
 * The collection will start when the lifecycle is at least in the given [minState]
 * and will suspend when it goes below that state.
 */
@SuppressLint("ComposableNaming")
@Composable
fun <T> Flow<T>.collectAsEffect(
    minState: Lifecycle.State = Lifecycle.State.STARTED,
    collector: suspend (T) -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(this, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(minState) {
            collect { collector(it) }
        }
    }
}

/**
 * Collects a Flow once as a side effect.
 */
@SuppressLint("ComposableNaming")
@Composable
fun <T> Flow<T>.collectOnce(
    collector: suspend (T) -> Unit,
) {
    LaunchedEffect(Unit) {
        collect { collector(it) }
    }
}
