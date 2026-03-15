package com.example.assignment1

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val TAG = "GymnasticsApp"
    private val scoreManager = ScoreManager()
    private lateinit var scoreText: TextView// UI property
    private lateinit var elementText: TextView
    private lateinit var statusText: TextView
    private lateinit var performButton: Button
    private lateinit var deductionButton: Button
    private lateinit var resetButton: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        this.setContentView(R.layout.activity_main)
        Log.d(TAG, "Activity created")
        //initialize UI property
        scoreText = findViewById<TextView>(R.id.scoreText)
        elementText = findViewById<TextView>(R.id.elementNumberText)
        statusText = findViewById<TextView>(R.id.status)
        deductionButton = findViewById<Button>(R.id.deductionButton)
        performButton = findViewById<Button>(R.id.performButton)
        resetButton = findViewById<Button>(R.id.resetButton)

        this.update()//Refresh the UI to update the displayed content based on the current program status, not hardcode

        // Restore state if the activity was previously destroyed
        savedInstanceState?.let {
            this.scoreManager.score = it.getInt("score")
            this.scoreManager.element = it.getInt("element")
            this.scoreManager.state = RoutineState.valueOf(it.getString("status") ?: "")
            Log.d(TAG, "State restored: score=${scoreManager.score}, " +
                    "element=${scoreManager.element}, state=${scoreManager.state}")
            this.update()// Update UI
        }
        // Set click listener for perform button
        performButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                Log.d(TAG, "Perform button clicked")
                this@MainActivity.scoreManager.perform()
                this@MainActivity.update()
            }
        })

        // Set click listener for rest button
        resetButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                Log.d(TAG, "Reset button clicked")
                this@MainActivity.scoreManager.reset()
                Log.d(TAG, "After reset: element=${scoreManager.element}  " +
                        "score=${scoreManager.score}" + "state=${scoreManager.state}")
                this@MainActivity.update()

            }
        })
        // Set click listener for deduction button
        deductionButton.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                Log.d(TAG, "DeductionButton button clicked")
                this@MainActivity.scoreManager.deduction()
                Log.d(TAG, "After deduction: score=${scoreManager.score}, " +
                        "element=${scoreManager.element}, state=${scoreManager.state}")
                this@MainActivity.update()
            }

        })

    }


    // Update UI components
    private fun update(): Unit {
        when (this.scoreManager.state) {
            RoutineState.IN_PROGRESS -> {
                this.statusText.text = getString(R.string.in_progress)
                this.performButton.isEnabled = true
                this.deductionButton.isEnabled = true
                if (this.scoreManager.score == 0){
                    this.resetButton.isEnabled = false
                    this.deductionButton.isEnabled = false
                }
                else {
                    this.resetButton.isEnabled = true
                    this.deductionButton.isEnabled = true
                }
            }

            RoutineState.DEDUCTED -> {
                this.statusText.text = getString(R.string.deduction_taken)
                this.deductionButton.isEnabled = false
                this.performButton.isEnabled = false
            }

            RoutineState.FINISHED -> {
                this.statusText.text = getString(R.string.routine_complete)
                this.deductionButton.isEnabled = false
                this.performButton.isEnabled = false
                this.resetButton.isEnabled = true

            }

        }

        // debug log
//        if(this.resetButton.isEnabled){
//            Log.d("debug", "reset button enable ")
//        }else{
//            Log.d("debug", "reset button disable ")
//
//        }

        this.scoreText.text = "${getString(R.string.score_format)}"+ "${this.scoreManager.score}"
        this.elementText.text = "${getString(R.string.element_format)}"+ "${this.scoreManager.element}"
        this.scoreText.setTextColor(this.setColor())
        val currentColor = this.scoreText.currentTextColor// Get the current color
        val hexColor = String.format("#%06X", 0xFFFFFF and currentColor)// Convert to #RRGGBB format
        Log.d(TAG, "Update UI: element=${scoreManager.element}, " +
                "score=${scoreManager.score}, state=${scoreManager.state}" + " ,scoreColor=$hexColor")
    }

    // Get color based on element number
    private fun setColor(): Int{
        var color : Int = getColor(R.color.low)
        when(this.scoreManager.element){
            in 1..3 ->  color = getColor(R.color.low)
            in 4..7 -> color = getColor(R.color.medium)
            in 8 ..10 -> color = getColor(R.color.high)
        }
        return color
    }

    //save current state
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("score", this.scoreManager.score)
        outState.putInt("element", this.scoreManager.element)
        outState.putString("status", this.scoreManager.state.toString())
        Log.d(TAG, "State saved: score=${scoreManager.score}, " +
                "element=${scoreManager.element}, state=${scoreManager.state}")
    }
}