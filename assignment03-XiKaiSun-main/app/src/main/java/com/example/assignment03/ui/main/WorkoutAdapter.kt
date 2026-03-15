package com.example.assignment03.ui.main

import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.assignment03.data.WorkoutCategory
import com.example.assignment03.data.WorkoutRecord
import com.example.assignment03.databinding.ItemWorkoutBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WorkoutAdapter(
    private val onItemClick: (WorkoutRecord) -> Unit,
    private val onItemLongClick: (WorkoutRecord) -> Boolean
) : ListAdapter<WorkoutRecord, WorkoutAdapter.WorkoutViewHolder>(WorkoutDiffCallback()) {
    //private var createCount = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkoutViewHolder {
        // createCount++;
        //Log.d("Adapter", "onCreateViewHolder number of calls: $createCount")

        val binding = ItemWorkoutBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return WorkoutViewHolder(binding, onItemClick, onItemLongClick)
    }

    override fun onBindViewHolder(holder: WorkoutViewHolder, position: Int) {
        //Log.d("Adapter", "onBindViewHolder position=$position")
       holder.bind(getItem(position))
    }

    class WorkoutViewHolder(
        private val binding: ItemWorkoutBinding,
        private val onItemClick: (WorkoutRecord) -> Unit,
        private val onItemLongClick: (WorkoutRecord) -> Boolean
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(workout: WorkoutRecord) {
            binding.apply {
                // set exercise icon
                iconView.text = getExerciseIcon(workout.exerciseType)

                // set exercise type
                tvExerciseType.text = workout.exerciseType

                // set time
                val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                tvTime.text = timeFormat.format(Date(workout.date))

                // set summary
                tvSummary.text = workout.getSummary()

                // set notes
                if (!workout.notes.isNullOrEmpty()) {
                    tvNotes.visibility = View.VISIBLE
                    tvNotes.text = workout.notes
                } else {
                    tvNotes.visibility = View.GONE
                }

                // Set Category Labels and Colors
                tvCategory.text = getCategoryText(workout.category)
                val categoryColor = getCategoryColor(workout.category)
                categoryIndicator.setBackgroundColor(categoryColor)
                tvCategory.setBackgroundColor(categoryColor)

                // Click event
                cardView.setOnClickListener {
                    onItemClick(workout)
                }

                // Long click event
                cardView.setOnLongClickListener {
                    onItemLongClick(workout)
                }
            }
        }

        //Get exercise icon base on the type
        private fun getExerciseIcon(exerciseType: String): String {
            return when (exerciseType) {
                "Running" -> "🏃"
                "Cycling" -> "🚴"
                "Swimming" -> "🏊"
                "Jump Rope" -> "🤸"
                "Squats" -> "🏋️"
                "Bench Press" -> "🏋️"
                "Deadlift" -> "🏋️"
                "Pull-ups" -> "💪"
                "Push-ups" -> "💪"
                "Yoga" -> "🧘"
                "Pilates" -> "🧘"
                "Static Stretch", "Dynamic Stretch" -> "🤸"
                "Stairs" -> "🚶"
                "Elliptical" -> "🏃"
                "Dumbbell Curls" -> "💪"
                else -> "💪"
            }
        }


        private fun getCategoryText(category: String): String {
            return when (category) {
                WorkoutCategory.CARDIO -> "Cardio"
                WorkoutCategory.STRENGTH -> "Strength"
                WorkoutCategory.FLEXIBILITY -> "Flexibility"
                else -> category
            }
        }

        private fun getCategoryColor(category: String): Int {
            return when (category) {
                WorkoutCategory.CARDIO -> Color.parseColor("#2196F3")      // Blue
                WorkoutCategory.STRENGTH -> Color.parseColor("#F44336")    // Red
                WorkoutCategory.FLEXIBILITY -> Color.parseColor("#4CAF50") // Green
                else -> Color.parseColor("#9E9E9E")                        // Gray
            }
        }
    }
}

class WorkoutDiffCallback : DiffUtil.ItemCallback<WorkoutRecord>() {
    override fun areItemsTheSame(oldItem: WorkoutRecord, newItem: WorkoutRecord): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: WorkoutRecord, newItem: WorkoutRecord): Boolean {
        return oldItem == newItem
    }
}
