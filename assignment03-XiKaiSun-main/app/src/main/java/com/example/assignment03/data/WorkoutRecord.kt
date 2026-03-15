package com.example.assignment03.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date


@Entity(tableName = "workout_records")
data class WorkoutRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val exerciseType: String,      // Exercise type
    val category: String,           // Category: Cardio, Strength, Flexibility
    val duration: Int,              // Duration in minutes
    val date: Long,                 // Date and time (timestamp)

    // Optional fields for certain exercise types
    val sets: Int? = null,          // Number of sets
    val reps: Int? = null,          // Reps per set
    val weight: Double? = null,     // Weight in kg
    val calories: Int? = null,      // Calories burned
    val notes: String? = null       // User notes
) {
    //Get formatted date string

    fun getFormattedDate(): String {
        val formatDate = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
        return formatDate.format(Date(date))
    }

    //Get summary text for display

    fun getSummary(): String {
        return when (category) {
            "Strength" -> {
                if (sets != null && reps != null) {
                    "${sets} sets × ${reps} reps" + if (weight != null) " • ${weight}kg" else ""
                } else {
                    "${duration} min"
                }
            }
            else -> "${duration} min" + if (calories != null) " • ${calories} kcal" else ""
        }
    }
}

//Workout category constants

object WorkoutCategory {
    const val CARDIO = "Cardio"           // Cardio exercises
    const val STRENGTH = "Strength"       // Strength training
    const val FLEXIBILITY = "Flexibility" // Flexibility/Stretching

    fun getAll() = listOf(CARDIO, STRENGTH, FLEXIBILITY)
}

//exercise types
object ExerciseTypes {
    // Cardio exercises
    val cardioExercises = listOf("Running", "Cycling", "Swimming", "Jump Rope", "Stairs", "Elliptical")

    // Strength training
    val strengthExercises = listOf("Squats", "Bench Press", "Deadlift", "Pull-ups", "Push-ups", "Dumbbell Curls")

    // Flexibility exercises
    val flexibilityExercises = listOf("Yoga", "Pilates", "Static Stretch", "Dynamic Stretch")

    fun getAllExercises() = cardioExercises + strengthExercises + flexibilityExercises

}
