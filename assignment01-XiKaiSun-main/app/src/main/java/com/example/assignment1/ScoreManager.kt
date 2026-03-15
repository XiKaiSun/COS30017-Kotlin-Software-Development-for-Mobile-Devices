package com.example.assignment1

import android.graphics.Color
import android.util.Log
import kotlin.collections.minusAssign
import kotlin.collections.plusAssign
import kotlin.compareTo
import kotlin.dec
import kotlin.inc

// app status
enum class RoutineState {
    IN_PROGRESS,
    DEDUCTED,
    FINISHED
}
class ScoreManager {
    public var score = 0 // Current score
    public var element = 1 // Current element number
    public var state = RoutineState.IN_PROGRESS; //default status
    //increase score based on element number
    fun perform(): Unit {
        Log.d("GymnasticsApp", "Perform called: element=$element, score=$score")
        if (this.state == RoutineState.IN_PROGRESS) {
            when (this.element) {
                in 1..3 -> this.score++
                in 4..7 -> this.score += 2
                in 8..10 -> this.score += 3
            }
            if (this.element < 10)
                this.element++

            if (this.score == 20) {
                this.state = RoutineState.FINISHED
            }
        }
        Log.d("GymnasticsApp", "Perform result: element=$element, score=$score, state=$state")
    }

    // decrease score based on element number
    fun deduction(): Unit {
        Log.d("GymnasticsApp", "Deduction called: element=$element, score=$score")
        if (this.state == RoutineState.IN_PROGRESS && this.score >= 1) {
            this.score = (this.score - 2).coerceAtLeast(0)
            this.element--
            this.state = RoutineState.DEDUCTED // Disable further actions after deduction
        }
        Log.d("GymnasticsApp", "Deduction result: element=$element, score=$score, state=$state")
    }

    // Reset score, element, and running data
    fun reset(): Unit {
        Log.d("GymnasticsApp", "Reset called")
        this.element = 1
        this.score = 0
        this.state = RoutineState.IN_PROGRESS
        Log.d("GymnasticsApp", "Reset result: element=$element, score=$score, state=$state")
    }
}