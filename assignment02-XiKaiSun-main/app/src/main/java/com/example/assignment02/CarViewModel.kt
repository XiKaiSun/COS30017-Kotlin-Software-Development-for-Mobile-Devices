package com.example.assignment02

import android.widget.Toast
import androidx.lifecycle.ViewModel


enum class SortOption {
    RATING_HIGH_TO_LOW,
    YEAR_NEW_TO_OLD,
    COST_LOW_TO_HIGH,
    KM_LOW_TO_HIGH,
    DEFAULT
}
class CarViewModel : ViewModel() {

    var currentCarIndex = 0
    var sortedAvailableCars: List<Car>? = null
    var sortedOption: SortOption? = null
    var searchedCars: List<Car>? = null

    var searchInput: String? = null
    fun resetIndex() {
        this.currentCarIndex = 0;
    }

    fun resetList() {
        //reset sortedAvailableCars list after rent
        if (sortedOption != null) {
            this.sortedAvailableCars = this.sortCars(
                sortedOption!!
            )
        }
        //reset search car list after rent
        this.setSearchedCarsList(this.searchInput)
    }

    //Get current car being displayed
    fun getCurrentCar(): Car? {
        val availableCars = searchedCars ?: sortedAvailableCars ?: CarRepository.getAvailableCars()
        val index = this.currentCarIndex
        return if (index < availableCars.size) availableCars[index] else null
    }
    // fun getCurrentCar(): Car? {
    //val availableCars = CarRepository.getAvailableCars()
    //return availableCars[currentCarIndex]  // Crash if list is empty!
    //}


    //Move to next car in the list
    fun nextCar() {
        val availableCars = searchedCars ?: CarRepository.getAvailableCars()
        val currentIndex = this.currentCarIndex
        if (currentIndex < availableCars.size - 1) {
            this.currentCarIndex = currentIndex + 1
            // Log.d("Next","${this.currentCarIndex}")
        } else {
            // Loop back to first car
            currentCarIndex = 0
        }
        //Log.d("Debug", "${this.currentCarIndex}")
    }

    //Toggle favorite status of a car
    fun toggleFavorite() {
        this.getCurrentCar()?.isFavorite = !(this.getCurrentCar()?.isFavorite ?: false)
    }

    fun setSearchedCarsList(newText: String?) {
        this.searchInput = newText
        if (newText.isNullOrEmpty()) {
            // Search box is empty, show all available cars
            this.searchedCars = null
            this.resetIndex()
        } else {
            // User typed something
            val availableCars = CarRepository.getAvailableCars()
            // Filter cars by name or model
            val searchResults = availableCars.filter { car ->
                car.name.contains(newText, ignoreCase = true) ||
                        car.model.contains(newText, ignoreCase = true)
            }
            // Save search results and reset to first car
            this.searchedCars = searchResults
            this.resetIndex()
        }
    }

    //sort car list
    fun sortCars(sortBy: SortOption): List<Car> {
        this.sortedOption = sortBy
        return when (sortBy) {
            SortOption.DEFAULT -> CarRepository.getAvailableCars()
            SortOption.RATING_HIGH_TO_LOW -> CarRepository.getAvailableCars()
                .sortedByDescending { it.rating }

            SortOption.YEAR_NEW_TO_OLD -> CarRepository.getAvailableCars()
                .sortedByDescending { it.year }

            SortOption.COST_LOW_TO_HIGH -> CarRepository.getAvailableCars()
                .sortedBy { it.dailyCost }

            SortOption.KM_LOW_TO_HIGH -> CarRepository.getAvailableCars().sortedBy { it.kilometers }
        }
    }
}
