package com.example.assignment03.ui.main

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.assignment03.R
import com.example.assignment03.data.WorkoutRecord
import com.example.assignment03.databinding.FragmentMainBinding
import com.example.assignment03.viewmodel.WorkoutViewModel

//MainFragment - Home Fragment
class MainFragment : Fragment() {

    // Use ViewBinding
    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    // Shared ViewModel with activity scope
    private val viewModel: WorkoutViewModel by activityViewModels()

    // RecyclerView adapter
    private lateinit var adapter: WorkoutAdapter

    private val TAG = "MainFrag"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupFab()
        observeData()
    }

    //Setup RecyclerView
    private fun setupRecyclerView() {
        adapter = WorkoutAdapter(
            onItemClick = { workout ->
                Log.d(TAG, "item clicked: id=${workout.id}")
                // Item click, navigate to detail page
                viewModel.selectWorkout(workout)
                findNavController().navigate(R.id.action_main_to_detail)
            },
            onItemLongClick = { workout ->
                Log.d(TAG, "item long clicked: id=${workout.id}")
                // Item long click, show delete confirmation dialog
                showDeleteDialog(workout)
                true
            }
        )

        binding.recyclerView.adapter = adapter
    }


     //Setup FloatingActionButton click event

    private fun setupFab() {
        binding.fabAdd.setOnClickListener {
            // Click + button - navigate to add page
            viewModel.setEditingWorkout(null) // Clear editing mode
            findNavController().navigate(R.id.action_main_to_add)
        }
    }


     //Observe LiveData changes

    private fun observeData() {
        // Observe all workout records
        viewModel.allWorkouts.observe(viewLifecycleOwner) { workouts ->
            Log.d(TAG, "workouts updated: size=${workouts.size}")
            // Update RecyclerView
            adapter.submitList(workouts)

            // Show or hide empty view
            if (workouts.isEmpty()) {
                binding.emptyView.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
            } else {
                binding.emptyView.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE
            }
        }

        // Observe operation result messages
        viewModel.message.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearMessage()
            }
        }
    }


    // Show delete confirmation dialog

    private fun showDeleteDialog(workout: WorkoutRecord) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Record")
            .setMessage("Are you sure you want to delete '${workout.exerciseType}' record?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteWorkout(workout)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
