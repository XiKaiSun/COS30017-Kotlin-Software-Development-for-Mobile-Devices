package com.example.assignment02

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.SearchView
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.getValue
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {
    // ViewModel to manage data
    private val carViewModel: CarViewModel by viewModels()
    // Declare UI elements
    private lateinit var tvCreditBalance: TextView
    private lateinit var ivCarImage: ImageView
    private lateinit var tvCarName: TextView
    private lateinit var ratingBar: RatingBar
    private lateinit var tvRatingValue: TextView
    private lateinit var tvCarModel: TextView
    private lateinit var tvCarYear: TextView
    private lateinit var tvCarKilometers: TextView
    private lateinit var tvCarCost: TextView
    private lateinit var btnRent: Button
    private lateinit var btnNext: Button
    private lateinit var spinnerSort: Spinner
    private lateinit var searchView: SearchView
    private lateinit var btnFavorite: Button
    private lateinit var tvFavoritesTitle: TextView
    private lateinit var tvFavoritesList: TextView
    private lateinit var switchDarkMode: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Initialize all UI elements
        this.tvCreditBalance = findViewById(R.id.tvCreditBalance)
        this.ivCarImage = findViewById(R.id.ivCarImage)
        this.tvCarName = findViewById(R.id.tvCarName)
        this.ratingBar = findViewById(R.id.ratingBar)
        this.tvRatingValue = findViewById(R.id.tvRatingValue)
        this.tvCarModel = findViewById(R.id.tvCarModel)
        this.tvCarYear = findViewById(R.id.tvCarYear)
        this.tvCarKilometers = findViewById(R.id.tvCarKilometers)
        this.tvCarCost = findViewById(R.id.tvCarCost)
        this.btnRent = findViewById(R.id.btnRent)
        this.btnNext = findViewById(R.id.btnNext)
        this.spinnerSort = findViewById(R.id.spinnerSort)
        this.searchView = findViewById(R.id.searchView)
        this.btnFavorite = findViewById(R.id.btnFavorite)
        this.tvFavoritesTitle = findViewById(R.id.tvFavoritesTitle)
        this.tvFavoritesList = findViewById(R.id.tvFavoritesList)
        this.switchDarkMode = findViewById(R.id.switchDarkMode)

        // Dark mode toggle
        switchDarkMode.isChecked = false

        switchDarkMode.setOnCheckedChangeListener { _, isChecked ->

            // Apply theme
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }

            this.updateDisplay()
        }

        //Display initial car
        this.updateDisplay()

        // set a listener for rent button
        this.btnRent.setOnClickListener {
            //val currentIndex = this.carViewModel.currentCarIndex
            if (this.carViewModel.getCurrentCar() == null) {
                Toast.makeText(this, getString(R.string.no_cars_available),
                    Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val car = this.carViewModel.getCurrentCar()
            val intent = Intent(this, CarDetailActivity::class.java)
            intent.putExtra("CAR_DATA", car)
            startActivity(intent)
        }

        this.btnNext.setOnClickListener {
           // Toast.makeText(this, "Available cars: ${CarRepository.getAvailableCars().size}", Toast.LENGTH_SHORT).show()
            this.carViewModel.nextCar();
            this.updateDisplay();

        }

        // Sort spinner, Reorder cars by selected criteria
        this.spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                val availableCars = CarRepository.getAvailableCars()
                val sortedList = when (position) {
                    1 -> this@MainActivity.carViewModel.sortCars(
                        SortOption.RATING_HIGH_TO_LOW
                    )
                    2 -> this@MainActivity.carViewModel.sortCars(
                        SortOption.YEAR_NEW_TO_OLD
                    )
                    3 -> this@MainActivity.carViewModel.sortCars(
                        SortOption.COST_LOW_TO_HIGH
                    )

                    4 -> this@MainActivity.carViewModel.sortCars(
                        SortOption.KM_LOW_TO_HIGH
                    )

                    else -> {this@MainActivity.carViewModel.sortCars(

                        SortOption.DEFAULT)}
                }
                this@MainActivity.carViewModel.resetIndex()
                this@MainActivity.carViewModel.sortedAvailableCars = sortedList
                //update display
                this@MainActivity.updateDisplay()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }


        this.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            // Called when user presses the search button on keyboard
            override fun onQueryTextSubmit(query: String?): Boolean {
                return false  // No need to handle submit action
            }

            // Called every time the text in search box changes
            override fun onQueryTextChange(newText: String?): Boolean {
                this@MainActivity.carViewModel.setSearchedCarsList(newText)
                this@MainActivity.updateDisplay()
                return true  // Query has been handled
            }
        })
        this.btnFavorite.setOnClickListener {
            this.carViewModel.toggleFavorite()
            this.updateDisplay()
        }
    }

    //refresh data especially Credit.
    override fun onResume() {
        super.onResume()
        this.carViewModel.resetIndex()
        this.carViewModel.resetList()
        this.updateDisplay()
    }

    /**
     * Update UI with current car data
     * Handles both normal display and empty list cases
     */
    fun updateDisplay() {
        val currentCar: Car? = carViewModel.getCurrentCar()
        //Log.d("Car state", "${currentCar?.name} ${currentCar?.isRented}")
        if (currentCar != null) {
            this.ivCarImage.setImageResource(currentCar.imageResId)
            this.tvCreditBalance.text = " ${CarRepository.creditBalance}"
            this.tvCarName.text = currentCar.getDisplayName()
            this.ratingBar.rating = currentCar.rating
            this.tvRatingValue.text = currentCar.rating.toString()
            this.tvCarModel.text = getString(R.string.model_prefix) + currentCar.model
            this.tvCarYear.text = getString(R.string.year_prefix) + currentCar.year
            this.tvCarKilometers.text = getString(R.string.current_km_prefix) + currentCar.kilometers
            this.tvCarCost.text = getString(R.string.daily_cost_format, currentCar.dailyCost)
            this.btnFavorite.text = if (currentCar.isFavorite) "♥" else "♡"
            updateFavoritesList()
        } else {
            this.tvCreditBalance.text = CarRepository.creditBalance.toString()
            this.tvCarName.text = "No cars available"
            this.tvCarModel.text = ""
            this.tvCarYear.text = ""
            this.tvCarKilometers.text = ""
            this.tvCarCost.text = ""
            this.btnFavorite.text = "♡"
            this.ivCarImage.setImageResource(R.drawable.ic_launcher_foreground)
            updateFavoritesList()
        }
        if(CarRepository.getAvailableCars().isEmpty()){
            this.btnRent.isEnabled = false
            this.btnNext.isEnabled = false
        }
    }


    private fun updateFavoritesList() {
        // Get all favorite cars directly from repository
        val favoriteCars = CarRepository.getFavoriteCars()
        val cardFavorites = findViewById<MaterialCardView>(R.id.cardFavorites)
        if (favoriteCars.isEmpty()) {
            // No favorites - hide the section
            cardFavorites.visibility = View.GONE
        } else {
            // Show favorites section
            cardFavorites.visibility = View.VISIBLE

            // Build favorites list text
            val favoritesText = favoriteCars.joinToString("\n") { car ->
                "• ${car.name} ${car.model} (${car.year})"
            }
            tvFavoritesList.text = favoritesText
        }
    }

}