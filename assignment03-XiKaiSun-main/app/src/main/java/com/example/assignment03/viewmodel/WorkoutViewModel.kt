package com.example.assignment03.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.assignment03.data.WorkoutDatabase
import com.example.assignment03.data.WorkoutRecord
import com.example.assignment03.data.WorkoutRepository
import kotlinx.coroutines.launch

class WorkoutViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WorkoutRepository

    val allWorkouts: LiveData<List<WorkoutRecord>>

    // Selected workout for detail screen
    var selectedWorkout: LiveData<WorkoutRecord?>? = null

    // Editing workout ID
    private val _editingWorkoutId = MutableLiveData<Int?>()
    val editingWorkoutId: LiveData<Int?> = _editingWorkoutId

    // Message for Toast
    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private val TAG = "WorkoutVM"

    init {
        val workoutDao = WorkoutDatabase.getDatabase(application).workoutDao()
        repository = WorkoutRepository(workoutDao)
        allWorkouts = repository.allWorkouts
    }

    // Insert workout
    fun insertWorkout(workout: WorkoutRecord) = viewModelScope.launch {
        Log.d(TAG, "addWorkout: start type=${workout.exerciseType}")
        try {
            val id = repository.insert(workout)
            _message.value = "Workout saved (ID: $id)"
        } catch (e: Exception) {
            _message.value = "Save failed: ${e.message}"
        }
    }

    // Get workout by ID
    fun getWorkoutById(id: Int): LiveData<WorkoutRecord?> {
        Log.d(TAG, "getWorkoutById: id=$id")
        return repository.getWorkoutById(id)
    }

    // Update workout
    fun updateWorkout(workout: WorkoutRecord) = viewModelScope.launch {
        Log.d(TAG, "updateWorkout: start id=${workout.id}")
        try {
            repository.update(workout)
            _message.value = "Updated successfully"
        } catch (e: Exception) {
            _message.value = "Update failed: ${e.message}"
        }
    }

    // Delete workout
    fun deleteWorkout(workout: WorkoutRecord) = viewModelScope.launch {
        Log.d(TAG, "deleteWorkout: start id=${workout.id}")
        try {
            repository.delete(workout)
            _message.value = "Deleted"
        } catch (e: Exception) {
            _message.value = "Delete failed: ${e.message}"
        }
    }

    // Select workout for detail screen
    fun selectWorkout(workout: WorkoutRecord) = viewModelScope.launch{
        Log.d(TAG, "selectWorkout: id=${workout.id}, type=${workout.exerciseType}")
        selectedWorkout = getWorkoutById(workout.id)
    }

    // Set editing workout ID
    fun setEditingWorkout(id: Int?) {
        Log.d(TAG, "setEditingWorkout: id=$id")
        _editingWorkoutId.value = id
    }

    // Clear message after showing
    fun clearMessage() {
        _message.value = null
    }
}