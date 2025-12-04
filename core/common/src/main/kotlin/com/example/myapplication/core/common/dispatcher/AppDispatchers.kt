package com.example.myapplication.core.common.dispatcher

import javax.inject.Qualifier

/**
 * Dispatcher Qualifiers for Hilt injection.
 *
 * Use these qualifiers to inject specific dispatchers into your classes.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val appDispatcher: AppDispatchers)

enum class AppDispatchers {
    Default,
    IO,
    Main,
    Unconfined,
}
