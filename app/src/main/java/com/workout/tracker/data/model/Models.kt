package com.workout.tracker.data.model

import java.util.UUID

enum class ExerciseType { STRENGTH, CARDIO, FLEXIBILITY }

data class Exercise(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val muscleGroup: String,
    val type: ExerciseType,
    val sets: Int = 3,
    val reps: Int = 10,
    val restSeconds: Int = 60,
    val notes: String? = null,
    val isCompleted: Boolean = false,
) {
    fun copyWithCompleted(completed: Boolean) = copy(isCompleted = completed)
}

data class Workout(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: String,
    val exercises: List<Exercise>,
    val completedAt: Long? = null,       // epoch millis
    val durationMinutes: Int? = null,
) {
    val completionProgress: Float
        get() = if (exercises.isEmpty()) 0f
                else exercises.count { it.isCompleted }.toFloat() / exercises.size

    val totalSets: Int get() = exercises.sumOf { it.sets }
}

// ── Preset workouts ────────────────────────────────────────────────────────────

val presetWorkouts: List<Workout> = listOf(
    Workout(
        name = "Full Body Strength", category = "Strength",
        exercises = listOf(
            Exercise(name = "Push Up",  muscleGroup = "Chest",  type = ExerciseType.STRENGTH, sets = 3, reps = 15, restSeconds = 60),
            Exercise(name = "Squat",    muscleGroup = "Legs",   type = ExerciseType.STRENGTH, sets = 3, reps = 20, restSeconds = 60),
            Exercise(name = "Pull Up",  muscleGroup = "Back",   type = ExerciseType.STRENGTH, sets = 3, reps = 8,  restSeconds = 90),
            Exercise(name = "Plank",    muscleGroup = "Core",   type = ExerciseType.STRENGTH, sets = 3, reps = 1,  restSeconds = 60, notes = "Hold 30 seconds"),
            Exercise(name = "Lunges",   muscleGroup = "Legs",   type = ExerciseType.STRENGTH, sets = 3, reps = 12, restSeconds = 60),
        )
    ),
    Workout(
        name = "HIIT Cardio Blast", category = "Cardio",
        exercises = listOf(
            Exercise(name = "Jumping Jacks",    muscleGroup = "Full Body", type = ExerciseType.CARDIO, sets = 4, reps = 30, restSeconds = 30),
            Exercise(name = "Burpees",          muscleGroup = "Full Body", type = ExerciseType.CARDIO, sets = 3, reps = 10, restSeconds = 45),
            Exercise(name = "High Knees",       muscleGroup = "Legs",      type = ExerciseType.CARDIO, sets = 4, reps = 20, restSeconds = 30),
            Exercise(name = "Mountain Climbers",muscleGroup = "Core",      type = ExerciseType.CARDIO, sets = 3, reps = 20, restSeconds = 30),
        )
    ),
    Workout(
        name = "Upper Body Power", category = "Strength",
        exercises = listOf(
            Exercise(name = "Dumbbell Press",  muscleGroup = "Chest",     type = ExerciseType.STRENGTH, sets = 4, reps = 10, restSeconds = 90),
            Exercise(name = "Shoulder Press",  muscleGroup = "Shoulders", type = ExerciseType.STRENGTH, sets = 3, reps = 12, restSeconds = 60),
            Exercise(name = "Bicep Curl",      muscleGroup = "Arms",      type = ExerciseType.STRENGTH, sets = 3, reps = 15, restSeconds = 60),
            Exercise(name = "Tricep Dip",      muscleGroup = "Arms",      type = ExerciseType.STRENGTH, sets = 3, reps = 12, restSeconds = 60),
            Exercise(name = "Lateral Raise",   muscleGroup = "Shoulders", type = ExerciseType.STRENGTH, sets = 3, reps = 12, restSeconds = 60),
        )
    ),
    Workout(
        name = "Morning Stretch", category = "Flexibility",
        exercises = listOf(
            Exercise(name = "Cat-Cow Stretch",   muscleGroup = "Spine", type = ExerciseType.FLEXIBILITY, sets = 2, reps = 10, restSeconds = 30),
            Exercise(name = "Hip Flexor Stretch",muscleGroup = "Hips",  type = ExerciseType.FLEXIBILITY, sets = 2, reps = 1,  restSeconds = 30, notes = "Hold 30 seconds each side"),
            Exercise(name = "Child's Pose",      muscleGroup = "Back",  type = ExerciseType.FLEXIBILITY, sets = 2, reps = 1,  restSeconds = 30, notes = "Hold 45 seconds"),
            Exercise(name = "Pigeon Pose",       muscleGroup = "Hips",  type = ExerciseType.FLEXIBILITY, sets = 2, reps = 1,  restSeconds = 30, notes = "Hold 30 seconds each side"),
        )
    ),
)
