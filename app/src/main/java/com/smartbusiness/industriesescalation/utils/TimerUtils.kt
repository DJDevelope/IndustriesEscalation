package com.smartbusiness.industriesescalation.utils

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import kotlinx.coroutines.*



class TimerUtils(
    private val onTimeout: () -> Unit,
    private val durationMillis: Long = 120000L) : LifecycleObserver {
    private var job: Job? = null

    // Starts the timer; calls onTimeout after duration
    fun startTimer() {
        job?.cancel() // Cancel any existing timer
        job = CoroutineScope(Dispatchers.Main).launch {
            delay(durationMillis)
            onTimeout()
        }
    }

    // Cancels the timer
    fun cancelTimer() {
        job?.cancel()
        job = null
    }

    // Lifecycle callback: Cancel timer when lifecycle is destroyed
    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun onDestroy() {
        cancelTimer()
    }
}
