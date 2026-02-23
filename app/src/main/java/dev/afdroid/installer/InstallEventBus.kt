package dev.afdroid.installer

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface InstallEvent {
    val packageName: String
    data class Success(override val packageName: String) : InstallEvent
    data class Failure(override val packageName: String, val message: String) : InstallEvent
}

object InstallEventBus {
    private val _events = MutableSharedFlow<InstallEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<InstallEvent> = _events.asSharedFlow()

    fun emit(event: InstallEvent) { _events.tryEmit(event) }
}
