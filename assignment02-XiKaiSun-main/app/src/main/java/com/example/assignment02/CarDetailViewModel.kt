package com.example.assignment02

import android.util.Log
import androidx.lifecycle.ViewModel


class CarDetailViewModel: ViewModel() {
    public  var currentCar : Car? = null
    public var originalCar : Car? = null
    var inputDays: Int = 1;
    //check if input valid

    fun getCurrentCar(car: Car?){
        this.currentCar = car;
        this.originalCar =  CarRepository.allCars.find { it.id == this.currentCar?.id }
    }

    //fun getInputDays(days: Int){
    // this.inputDays = days
   // }
    fun rentDayCheck(days: Int): Boolean {
        return 1 <= days && days <= 7
    }
    // check if credits sufficient to rent car
    fun hasSufficientCreditsForCurrentCar(): Boolean {
        return CarRepository.creditBalance >= (this.getTotalCost() ?: return false)
    }
    //check if current car available
    fun isCarAvailable() : Boolean{
        return this.currentCar?.isRented != true;
    }

    // Calculate total rental cost (daily cost × number of days)
    fun getTotalCost(): Int? {
        return this.currentCar?.dailyCost?.times(this.inputDays)
    }

    // Check if rental doesn't exceed 400 credit limit
    fun maxSingleRentCheck() : Boolean{
        return CarRepository.MAX_SINGLE_RENTAL >= (this.getTotalCost()
            ?: return false)
    }

    //Increase rental days (max 7)
    fun increaseDay(){
        if(this.inputDays < CarRepository.MAX_DAY){
            this.inputDays++
        }
        Log.d("Debug","Current input day is ${this.inputDays}")
    }

    // Decrease rental days (min 1)
    fun decreaseDay(){
        if(CarRepository.MIN_DAY < this.inputDays){
            this.inputDays--
        }
        Log.d("Debug","Current input day is ${this.inputDays}")
    }

    /**
     * Process car rental
     * Validates all conditions, then updates both copy and original car
     * Deducts credits from user balance
     */
    fun rentCar(){
        if (this.rentDayCheck(this.inputDays) && this.hasSufficientCreditsForCurrentCar()
            && this.isCarAvailable() && this.maxSingleRentCheck() ){
            CarRepository.creditBalance -= this.getTotalCost()?:return
            //Log.d("CarDetail", "Before: isRented = ${currentCar?.isRented}")
            this.currentCar?.isRented = true
            //Log.d("CarDetail", "After: isRented = ${currentCar?.isRented}")
            this.originalCar?.isRented = true

            //// CarDetailViewModel.kt
            //fun rentCar() {
            //    currentCar?.isRented = true  // Modify the copy
            //}
            //```
        }
    }

    /**
     * Cancel car rental
     * Marks car as available and refunds credits
     */
    fun cancelRent(){
        if(this.currentCar?.isRented?:false){
            this.currentCar?.isRented = false
            this.originalCar?.isRented = false
            CarRepository.creditBalance += this.getTotalCost()?:return
        }
    }
}