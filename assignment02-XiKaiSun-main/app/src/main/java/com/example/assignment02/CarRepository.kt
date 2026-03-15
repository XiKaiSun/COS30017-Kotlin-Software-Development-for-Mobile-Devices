package com.example.assignment02

object CarRepository {
    var creditBalance: Int = 500 //User's default credit balance
    val MAX_SINGLE_RENTAL = 400 // Maximum credits per rental
    val MAX_DAY = 7  // Maximum rental days
    val MIN_DAY = 1 // Minimum rental days
    val allCars: MutableList<Car> by lazy {
        mutableListOf(
            Car(1, "Toyota", "Camry", 2022, 4.5f, 25000, 45, R.drawable.car_toyota),
            Car(2, "Honda", "Civic", 2023, 4.7f, 15000, 50, R.drawable.car_honda),
            Car(3, "Ford", "Mustang", 2021, 4.3f, 35000, 75, R.drawable.car_ford),
            Car(4, "Tesla", "Model 3", 2024, 4.9f, 5000, 95, R.drawable.car_tesla),
            Car(5, "BMW", "3 Series", 2022, 4.6f, 20000, 85, R.drawable.car_bmw)
        )
    }

    //Get available cars
    fun getAvailableCars(): List<Car> = allCars.filter { !it.isRented
    }


    //Get  user's favorite cars
    fun getFavoriteCars(): List<Car> = allCars.filter { it.isFavorite }
}