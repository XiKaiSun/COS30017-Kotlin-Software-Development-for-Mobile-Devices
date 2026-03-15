package com.example.assignment03.data

import android.util.Log
import androidx.lifecycle.LiveData

class WorkoutRepository(private val workoutDao: WorkoutDao) {


    // Get all workouts
    val allWorkouts: LiveData<List<WorkoutRecord>> = workoutDao.getAllWorkouts()

    private val TAG = "WorkoutRepo"

    // Get workout by ID
    fun getWorkoutById(id: Int): LiveData<WorkoutRecord?> {
        Log.d(TAG, "getWorkoutById(LD): id=$id")
        return workoutDao.getWorkoutById(id)
    }

    // Insert new workout
    suspend fun insert(workout: WorkoutRecord): Long {
        Log.d(TAG, "insert: type=${workout.exerciseType}")
        return workoutDao.insert(workout)
    }

    // Update workout
    suspend fun update(workout: WorkoutRecord) {
        Log.d(TAG, "update: id=${workout.id}")
        workoutDao.update(workout)
    }

    // Delete workout
    suspend fun delete(workout: WorkoutRecord) {
        Log.d(TAG, "delete: id=${workout.id}")
        workoutDao.delete(workout)
    }

}