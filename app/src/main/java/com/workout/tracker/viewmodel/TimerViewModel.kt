package com.workout.tracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class TimerState { IDLE, RUNNING, PAUSED, FINISHED }

class TimerViewModel : ViewModel() {

    private var totalSeconds = 60
    private val _remaining = MutableStateFlow(60)
    val remaining = _remaining.asStateFlow()

    private val _state = MutableStateFlow(TimerState.IDLE)
    val state = _state.asStateFlow()

    val progress: Float get() = if (totalSeconds > 0) _remaining.value / totalSeconds.toFloat() else 0f

    val formattedTime: String
        get() {
            val s = _remaining.value
            return "%02d:%02d".format(s / 60, s % 60)
        }

    var onFinished: (() -> Unit)? = null

    private var timerJob: Job? = null

    fun setDuration(seconds: Int) {
        timerJob?.cancel()
        totalSeconds  = seconds
        _remaining.value = seconds
        _state.value  = TimerState.IDLE
    }

    fun start() {
        if (_state.value == TimerState.RUNNING) return
        _state.value = TimerState.RUNNING
        timerJob = viewModelScope.launch {
            while (_remaining.value > 0 && isActive) {
                delay(1_000)
                _remaining.value -= 1
            }
            if (_remaining.value <= 0) {
                _state.value = TimerState.FINISHED
                onFinished?.invoke()
            }
        }
    }

    fun pause() {
        if (_state.value != TimerState.RUNNING) return
        timerJob?.cancel()
        _state.value = TimerState.PAUSED
    }

    fun resume() {
        if (_state.value != TimerState.PAUSED) return
        start()
    }

    fun reset() {
        timerJob?.cancel()
        _remaining.value = totalSeconds
        _state.value  = TimerState.IDLE
    }

    fun stop() {
        timerJob?.cancel()
        _remaining.value = totalSeconds
        _state.value  = TimerState.IDLE
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
