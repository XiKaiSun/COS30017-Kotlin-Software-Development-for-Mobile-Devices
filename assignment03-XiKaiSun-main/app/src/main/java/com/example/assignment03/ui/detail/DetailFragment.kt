package com.example.assignment03.ui.detail

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.assignment03.R
import com.example.assignment03.data.WorkoutCategory
import com.example.assignment03.data.WorkoutRecord
import com.example.assignment03.databinding.FragmentDetailBinding
import com.example.assignment03.viewmodel.WorkoutViewModel

//DetailFragment, displays the full details of a single workout record
class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: WorkoutViewModel by activityViewModels()
    private var currentWorkout: WorkoutRecord? = null

    private val TAG = "DetailFrag"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated")
        setupToolbar()
        observeData()
    }

    //Setup toolbar and menu actions
    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            Log.d(TAG, "toolbar back clicked")
            findNavController().navigateUp()
        }

        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit -> {
                    currentWorkout?.let {
                        Log.d(TAG, "menu edit clicked, id=${currentWorkout?.id}")
                        viewModel.setEditingWorkout(it.id)
                        findNavController().navigate(R.id.action_detail_to_edit)
                    }
                    true
                }
                R.id.action_delete -> {
                    Log.d(TAG, "menu delete clicked, id=${currentWorkout?.id}")
                    showDeleteDialog()
                    true
                }
                else -> false
            }
        }
    }

    // Observe selected workout data
    private fun observeData() {
        Log.d(TAG, "observeData: start observing selectedWorkout")
        viewModel.selectedWorkout?.observe(viewLifecycleOwner) { workout ->
            Log.d(TAG, "selectedWorkout updated: id=${workout?.id}, type=${workout?.exerciseType}")
            workout?.let {
                currentWorkout = it
                displayWorkout(it)
            }
        }
    }

    //Display workout details in the UI
    private fun displayWorkout(workout: WorkoutRecord) {
        Log.d(TAG, "displayWorkout: id=${workout.id}, updatedAt=${workout.date}")
        binding.apply {
            // Icon
            tvIcon.text = getExerciseIcon(workout.exerciseType)

            // Exercise type
            tvExerciseType.text = workout.exerciseType

            // Date and time
            tvDateTime.text = workout.getFormattedDate()

            // Duration
            tvDuration.text = "${workout.duration} min"

            // Strength training details
            if (workout.category == WorkoutCategory.STRENGTH &&
                (workout.sets != null || workout.weight != null)
            ) {
                llTrainingDetails.visibility = View.VISIBLE

                val details = buildString {
                    if (workout.sets != null && workout.reps != null) {
                        append("${workout.sets} sets × ${workout.reps} reps")
                    }
                    if (workout.weight != null) {
                        if (isNotEmpty()) append("\n")
                        append("Weight: ${workout.weight} kg")
                    }
                }
                tvTrainingDetails.text = details
            } else {
                llTrainingDetails.visibility = View.GONE
            }

            // Calories
            if (workout.calories != null) {
                llCalories.visibility = View.VISIBLE
                tvCalories.text = "${workout.calories} kcal"
            } else {
                llCalories.visibility = View.GONE
            }

            // Notes
            if (!workout.notes.isNullOrEmpty()) {
                llNotes.visibility = View.VISIBLE
                tvNotes.text = workout.notes
            } else {
                llNotes.visibility = View.GONE
            }

            // Category
            tvCategory.text = getCategoryText(workout.category)
            tvCategory.setBackgroundColor(getCategoryColor(workout.category))
        }
    }

    /** Get exercise icon based on exercise type */
    private fun getExerciseIcon(exerciseType: String): String {
        return when (exerciseType) {
            "Running" -> "🏃"
            "Cycling" -> "🚴"
            "Swimming" -> "🏊"
            "Jump Rope" -> "🤸"
            "Squats", "Bench Press", "Deadlift" -> "🏋️"
            "Pull-ups", "Push-ups", "Dumbbell Curls" -> "💪"
            "Yoga", "Pilates" -> "🧘"
            "Static Stretch", "Dynamic Stretch" -> "🤸"
            "Stairs" -> "🚶"
            "Elliptical" -> "🏃"
            else -> "💪"
        }
    }

    /** Get display text for category */
    private fun getCategoryText(category: String): String {
        return when (category) {
            WorkoutCategory.CARDIO -> "Cardio"
            WorkoutCategory.STRENGTH -> "Strength Training"
            WorkoutCategory.FLEXIBILITY -> "Flexibility"
            else -> category
        }
    }

    /** Get display color for category */
    private fun getCategoryColor(category: String): Int {
        return when (category) {
            WorkoutCategory.CARDIO -> Color.parseColor("#2196F3")      // Blue
            WorkoutCategory.STRENGTH -> Color.parseColor("#F44336")    // Red
            WorkoutCategory.FLEXIBILITY -> Color.parseColor("#4CAF50") // Green
            else -> Color.parseColor("#9E9E9E")                        // Gray
        }
    }

    /** Show delete confirmation dialog */
    private fun showDeleteDialog() {
        currentWorkout?.let { workout ->
            AlertDialog.Builder(requireContext())
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete the '${workout.exerciseType}' record?")
                .setPositiveButton("Delete") { _, _ ->
                    viewModel.deleteWorkout(workout)
                    findNavController().navigateUp()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
