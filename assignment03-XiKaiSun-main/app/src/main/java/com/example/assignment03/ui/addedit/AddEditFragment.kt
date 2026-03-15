package com.example.assignment03.ui.addedit

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.assignment03.R
import com.example.assignment03.data.ExerciseTypes
import com.example.assignment03.data.WorkoutCategory
import com.example.assignment03.data.WorkoutRecord
import com.example.assignment03.databinding.FragmentAddEditBinding
import com.example.assignment03.viewmodel.WorkoutViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// AddEditFragment, A Fragment for adding or editing a workout record.
class AddEditFragment : Fragment() {

    private var _binding: FragmentAddEditBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WorkoutViewModel by activityViewModels()

    // Calendar instance for tracking the selected date and time
    private val calendar = Calendar.getInstance()

    // Currently selected workout category
    private var selectedCategory = WorkoutCategory.CARDIO

    // Editing mode: if -1, adding new record, otherwise editing existing record
    private var editingWorkoutId: Int = -1

    private val TAG = "AddEditFrag"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddEditBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupToolbar()
        setupExerciseTypeDropdown()
        setupCategoryRadioGroup()
        setupDateTimePicker()
        setupButtons()
        loadEditingData()
    }

   //Configure toolbar navigation.
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

   //Configure exercise type dropdown list.
    private fun setupExerciseTypeDropdown() {
        val exercises = ExerciseTypes.getAllExercises()
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            exercises
        )
        binding.actvExerciseType.setAdapter(adapter)

        // Automatically select category based on the chosen exercise type
        binding.actvExerciseType.setOnItemClickListener { _, _, position, _ ->
            val exerciseType = exercises[position]
            autoSelectCategory(exerciseType)
        }
    }

    //select category based on the exercise type.
    private fun autoSelectCategory(exerciseType: String) {
        when {
            ExerciseTypes.cardioExercises.contains(exerciseType) -> {
                binding.rbCardio.isChecked = true
            }
            ExerciseTypes.strengthExercises.contains(exerciseType) -> {
                binding.rbStrength.isChecked = true
            }
            ExerciseTypes.flexibilityExercises.contains(exerciseType) -> {
                binding.rbFlexibility.isChecked = true
            }
        }
    }

 //Configure category radio buttons.
    private fun setupCategoryRadioGroup() {
        binding.rgCategory.setOnCheckedChangeListener { _, checkedId ->
            selectedCategory = when (checkedId) {
                R.id.rbCardio -> WorkoutCategory.CARDIO
                R.id.rbStrength -> WorkoutCategory.STRENGTH
                R.id.rbFlexibility -> WorkoutCategory.FLEXIBILITY
                else -> WorkoutCategory.CARDIO
            }
        }
    }


     // Configure date and time picker.
    private fun setupDateTimePicker() {
        updateDateTimeDisplay()

        binding.etDateTime.setOnClickListener {
            showDatePicker()
        }
    }

    /**
     * Show date picker dialog.
     */
    private fun showDatePicker() {
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                showTimePicker()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    //Show time picker dialog.
    private fun showTimePicker() {
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                calendar.set(Calendar.MINUTE, minute)
                updateDateTimeDisplay()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    /**
     * Update date and time display.
     */
    private fun updateDateTimeDisplay() {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        binding.etDateTime.setText(sdf.format(calendar.time))
    }

    /**
     * Configure save and cancel buttons.
     */
    private fun setupButtons() {
        binding.btnSave.setOnClickListener {
            Log.d(TAG, "save clicked: mode=${if (editingWorkoutId != -1) "edit" else "add"} id=$editingWorkoutId}")
            saveWorkout()
        }

        binding.btnCancel.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    /**
     * Load workout data if editing mode is active.
     */
    private fun loadEditingData() {
        viewModel.editingWorkoutId.observe(viewLifecycleOwner) { workoutId ->
            workoutId?.let {
                if (it != -1) {
                    editingWorkoutId = it
                    binding.toolbar.title = "Edit Workout"
                    loadWorkoutData(it)
                }
            }
        }
    }

    /**
     * Load existing workout record data into the form.
     */
    private fun loadWorkoutData(workoutId: Int) {
        viewModel.getWorkoutById(workoutId).observe(viewLifecycleOwner) { workout ->
            workout?.let {
                binding.actvExerciseType.setText(it.exerciseType, false)

                when (it.category) {
                    WorkoutCategory.CARDIO -> binding.rbCardio.isChecked = true
                    WorkoutCategory.STRENGTH -> binding.rbStrength.isChecked = true
                    WorkoutCategory.FLEXIBILITY -> binding.rbFlexibility.isChecked = true
                }

                calendar.timeInMillis = it.date
                updateDateTimeDisplay()

                binding.etDuration.setText(it.duration.toString())
                binding.etSets.setText(it.sets?.toString() ?: "")
                binding.etReps.setText(it.reps?.toString() ?: "")
                binding.etWeight.setText(it.weight?.toString() ?: "")
                binding.etCalories.setText(it.calories?.toString() ?: "")
                binding.etNotes.setText(it.notes ?: "")
            }
        }
    }

    /**
     * Validate and save workout record.
     */
    private fun saveWorkout() {
        if (!validateInput()) return

        val exerciseType = binding.actvExerciseType.text.toString()
        val duration = binding.etDuration.text.toString().toInt()
        val sets = binding.etSets.text.toString().toIntOrNull()
        val reps = binding.etReps.text.toString().toIntOrNull()
        val weight = binding.etWeight.text.toString().toDoubleOrNull()
        val calories = binding.etCalories.text.toString().toIntOrNull()
        val notes = binding.etNotes.text.toString()

        val workout = WorkoutRecord(
            id = if (editingWorkoutId != -1) editingWorkoutId else 0,
            exerciseType = exerciseType,
            category = selectedCategory,
            duration = duration,
            date = calendar.timeInMillis,
            sets = sets,
            reps = reps,
            weight = weight,
            calories = calories,
            notes = notes.ifEmpty { null }
        )
        if (editingWorkoutId != -1) {
            viewModel.updateWorkout(workout)
        } else {
            viewModel.insertWorkout(workout)
        }
        Log.d(TAG, "save success, navigateUp")
        findNavController().navigateUp()
    }

    /**
     * Validate input fields.
     */
    private fun validateInput(): Boolean {
        binding.apply {
            if (actvExerciseType.text.isNullOrEmpty()) {
                tilExerciseType.error = "Please select an exercise type"
                return false
            }
            tilExerciseType.error = null

            if (etDuration.text.isNullOrEmpty()) {
                tilDuration.error = "Please enter duration"
                return false
            }
            val duration = etDuration.text.toString().toIntOrNull()
            if (duration == null || duration <= 0) {
                tilDuration.error = "Please enter a valid duration"
                return false
            }
            tilDuration.error = null

            return true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
