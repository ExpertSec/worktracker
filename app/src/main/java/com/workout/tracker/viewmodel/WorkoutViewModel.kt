package com.workout.tracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.workout.tracker.data.model.*
import com.workout.tracker.data.repository.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class WorkoutViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = WorkoutRepository(app)

    private val _workouts = MutableStateFlow<List<Workout>>(emptyList())
    val workouts = _workouts.asStateFlow()

    private val _history = MutableStateFlow<List<Workout>>(emptyList())
    val history = _history.asStateFlow()

    private val _activeWorkout = MutableStateFlow<Workout?>(null)
    val activeWorkout = _activeWorkout.asStateFlow()

    private var workoutStartTime: Long = 0L

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _workouts.value = repo.loadWorkouts()
            _history.value  = repo.loadHistory()
        }
    }

    // ── Weekly stats ──────────────────────────────────────────────────────────

    val weeklyStats: Map<String, Int>
        get() {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            }
            val weekStart = cal.timeInMillis
            val thisWeek = _history.value.filter { it.completedAt != null && it.completedAt >= weekStart }
            return mapOf(
                "sessions"  to thisWeek.size,
                "minutes"   to thisWeek.sumOf { it.durationMinutes ?: 0 },
                "exercises" to thisWeek.sumOf { it.exercises.size },
            )
        }

    // ── Workout actions ───────────────────────────────────────────────────────

    fun startWorkout(workout: Workout) {
        _activeWorkout.value = workout.copy(
            exercises = workout.exercises.map { it.copy(isCompleted = false) }
        )
        workoutStartTime = System.currentTimeMillis()
    }

    fun completeExercise(exerciseId: String) {
        updateExercise(exerciseId, true)
    }

    fun uncompleteExercise(exerciseId: String) {
        updateExercise(exerciseId, false)
    }

    private fun updateExercise(id: String, completed: Boolean) {
        _activeWorkout.value = _activeWorkout.value?.let { w ->
            w.copy(exercises = w.exercises.map {
                if (it.id == id) it.copy(isCompleted = completed) else it
            })
        }
    }

    fun finishWorkout() {
        val active = _activeWorkout.value ?: return
        val durationMin = ((System.currentTimeMillis() - workoutStartTime) / 60000).toInt()
        val completed = active.copy(
            completedAt     = System.currentTimeMillis(),
            durationMinutes = durationMin,
        )
        val newHistory = listOf(completed) + _history.value
        _history.value    = newHistory
        _activeWorkout.value = null
        viewModelScope.launch(Dispatchers.IO) { repo.saveHistory(newHistory) }
    }

    fun cancelWorkout() {
        _activeWorkout.value = null
    }

    fun addWorkout(workout: Workout) {
        val updated = _workouts.value + workout
        _workouts.value = updated
        viewModelScope.launch(Dispatchers.IO) { repo.saveWorkouts(updated) }
    }

    fun deleteWorkout(id: String) {
        val updated = _workouts.value.filter { it.id != id }
        _workouts.value = updated
        viewModelScope.launch(Dispatchers.IO) { repo.saveWorkouts(updated) }
    }
}
