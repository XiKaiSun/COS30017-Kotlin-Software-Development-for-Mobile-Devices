package com.example.assignment03.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface WorkoutDao {

    // CREATE
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: WorkoutRecord): Long

    // READ, Get all workouts
    @Query("SELECT * FROM workout_records ORDER BY date DESC")
    fun getAllWorkouts(): LiveData<List<WorkoutRecord>>

    // READ, Get single workout by ID
    @Query("SELECT * FROM workout_records WHERE id = :id")
    fun getWorkoutById(id: Int): LiveData<WorkoutRecord?>

    // READ, Filter by category
    @Query("SELECT * FROM workout_records WHERE category = :category ORDER BY date DESC")
    fun getWorkoutsByCategory(category: String): LiveData<List<WorkoutRecord>>

    // UPDATE
    @Update
    suspend fun update(workout: WorkoutRecord)

    // DELETE
    @Delete
    suspend fun delete(workout: WorkoutRecord)

    @Query("DELETE FROM workout_records WHERE id = :id")
    suspend fun deleteById(id: Int)
}