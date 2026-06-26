package com.workout.tracker.data.repository

import android.content.Context
import com.workout.tracker.data.model.*
import org.json.JSONArray
import org.json.JSONObject

class WorkoutRepository(context: Context) {

    private val prefs = context.getSharedPreferences("workout_prefs", Context.MODE_PRIVATE)

    // ── Serialization ─────────────────────────────────────────────────────────

    private fun Exercise.toJson() = JSONObject().apply {
        put("id", id); put("name", name); put("muscleGroup", muscleGroup)
        put("type", type.ordinal); put("sets", sets); put("reps", reps)
        put("restSeconds", restSeconds); put("notes", notes ?: JSONObject.NULL)
        put("isCompleted", isCompleted)
    }

    private fun JSONObject.toExercise() = Exercise(
        id           = getString("id"),
        name         = getString("name"),
        muscleGroup  = getString("muscleGroup"),
        type         = ExerciseType.values()[getInt("type")],
        sets         = getInt("sets"),
        reps         = getInt("reps"),
        restSeconds  = getInt("restSeconds"),
        notes        = if (isNull("notes")) null else getString("notes"),
        isCompleted  = optBoolean("isCompleted", false),
    )

    private fun Workout.toJson() = JSONObject().apply {
        put("id", id); put("name", name); put("category", category)
        put("exercises", JSONArray(exercises.map { it.toJson() }))
        put("completedAt", completedAt ?: JSONObject.NULL)
        put("durationMinutes", durationMinutes ?: JSONObject.NULL)
    }

    private fun JSONObject.toWorkout() = Workout(
        id              = getString("id"),
        name            = getString("name"),
        category        = getString("category"),
        exercises       = JSONArray(getString("exercises")).let { arr ->
            (0 until arr.length()).map { arr.getJSONObject(it).toExercise() }
        },
        completedAt     = if (isNull("completedAt")) null else getLong("completedAt"),
        durationMinutes = if (isNull("durationMinutes")) null else getInt("durationMinutes"),
    )

    // ── Workouts ──────────────────────────────────────────────────────────────

    fun loadWorkouts(): List<Workout> {
        val json = prefs.getString("workouts", null) ?: return presetWorkouts
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { arr.getJSONObject(it).toWorkout() }
        } catch (e: Exception) { presetWorkouts }
    }

    fun saveWorkouts(workouts: List<Workout>) {
        prefs.edit().putString("workouts", JSONArray(workouts.map { it.toJson() }).toString()).apply()
    }

    // ── History ───────────────────────────────────────────────────────────────

    fun loadHistory(): List<Workout> {
        val json = prefs.getString("history", null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { arr.getJSONObject(it).toWorkout() }
        } catch (e: Exception) { emptyList() }
    }

    fun saveHistory(history: List<Workout>) {
        prefs.edit().putString("history", JSONArray(history.map { it.toJson() }).toString()).apply()
    }
}
