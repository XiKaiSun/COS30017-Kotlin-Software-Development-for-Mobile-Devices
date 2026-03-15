package com.example.assignment02

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener

class CarDetailActivity : AppCompatActivity() {

    private val carDetailViewModel: CarDetailViewModel by viewModels()
    private lateinit var tvCreditBalance: TextView
    private lateinit var ivCarImage: ImageView
    private lateinit var tvCarName: TextView
    private lateinit var tvCarDetails: TextView
    private lateinit var tvDailyCost: TextView
    private lateinit var tvTotalCost: TextView
    private lateinit var btnCancel: Button
    private lateinit var btnSave: Button
    private lateinit var btnReturn: Button
    private lateinit var btnIncrease: Button
    private lateinit var btnDecrease: Button
    private lateinit var tvDays: TextView

    // Car data received from previous activity

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_car_detail)

        // Get car data from Intent (Parcelable)
        this.carDetailViewModel.getCurrentCar(intent.getParcelableExtra("CAR_DATA"))

        // Validate car data , return to main page if null
        if (this.carDetailViewModel.currentCar == null) {
            Toast.makeText(this, getString(R.string.error_no_car_data), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Initialize UI elements
        tvCreditBalance = findViewById(R.id.tvCreditBalance)
        ivCarImage = findViewById(R.id.ivCarImage)
        tvCarName = findViewById(R.id.tvCarName)
        tvCarDetails = findViewById(R.id.tvCarDetails)
        tvDailyCost = findViewById(R.id.tvDailyCost)
        tvDays = findViewById(R.id.tvDays)
        btnIncrease = findViewById(R.id.btnIncrease)
        btnDecrease = findViewById(R.id.btnDecrease)
        tvTotalCost = findViewById(R.id.tvTotalCost)
        btnCancel = findViewById(R.id.btnCancel)
        btnSave = findViewById(R.id.btnSave)
        btnReturn = findViewById(R.id.btnReturn)

        updateDisplay();//Refresh UI


        this.btnIncrease.setOnClickListener {
            this.carDetailViewModel.increaseDay()
            this.updateDisplay()
        }
        this.btnDecrease.setOnClickListener {
            this.carDetailViewModel.decreaseDay()
            this.updateDisplay()
        }

        // Set an OnClickListener for the 'Save' button to handle the car rental process.
        this.btnSave.setOnClickListener {
            // Validate the number of rental days.
            if (!this.carDetailViewModel.rentDayCheck(this.carDetailViewModel.inputDays)) {
                Toast.makeText(
                    this, "Error: Invalid number of day",
                    Toast.LENGTH_SHORT
                ).show();
                return@setOnClickListener
            }
            // Verify if the user has sufficient credits.
            if (!this.carDetailViewModel.hasSufficientCreditsForCurrentCar()) {
                Toast.makeText(
                    this, "Error: Insufficient credits for this rental",
                    Toast.LENGTH_SHORT
                ).show();
                return@setOnClickListener
            }
            // Check if the car is available.
            if (!this.carDetailViewModel.isCarAvailable()) {
                Toast.makeText(
                    this, "Error: Current car is already rented",
                    Toast.LENGTH_SHORT
                ).show();
                return@setOnClickListener
            }
            if (!this.carDetailViewModel.maxSingleRentCheck()){
                Toast.makeText(
                    this, "Error: Rental exceeds maximum allowed credits",
                    Toast.LENGTH_SHORT
                ).show();
                return@setOnClickListener
            }

            // If all checks pass, rent the car and update the UI.
            this.carDetailViewModel.rentCar()
            Toast.makeText(
                this, "Rental successful!", Toast.LENGTH_SHORT
            ).show()
            updateDisplay()
        }

        // Set an OnClickListener for the 'Cancel' button to handle rental cancellation.
        this.btnCancel.setOnClickListener {
            if (this.carDetailViewModel.currentCar?.isRented?:false) {
                this.carDetailViewModel.cancelRent()
                Toast.makeText(
                    this, "Cancel successful!", Toast.LENGTH_SHORT
                ).show()
                this.updateDisplay()
            }
        }


        // Set an OnClickListener for the 'Return' button to go back to main activity.
        this.btnReturn.setOnClickListener {
            finish()
        }
    }

    //update UI elements with current car and rental data
    private fun updateDisplay() {
        val car = this.carDetailViewModel.currentCar ?: return
        tvCreditBalance.text = " ${CarRepository.creditBalance}"
        tvCarName.text = "${car.name} ${car.model} (${car.year})"
        tvCarDetails.text = getString(R.string.car_details_format, car.model, car.year, car.kilometers)
        tvDailyCost.text = getString(R.string.daily_cost_credits, this.carDetailViewModel.currentCar?.dailyCost)
        tvTotalCost.text = getString(R.string.total_cost_format, this.carDetailViewModel.getTotalCost())
        tvDays.text = this.carDetailViewModel.inputDays.toString()
        ivCarImage.setImageResource(car.imageResId)

        if (this.carDetailViewModel.currentCar!!.isRented) {
            this.btnIncrease.isEnabled = false
            this.btnDecrease.isEnabled = false
        } else {
            this.btnIncrease.isEnabled = true
            this.btnDecrease.isEnabled = true
        }
    }



}