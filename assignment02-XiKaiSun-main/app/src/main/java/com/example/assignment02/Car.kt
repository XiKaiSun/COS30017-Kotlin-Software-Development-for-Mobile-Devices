package com.example.assignment02;

import android.os.Parcelable
import kotlinx.parcelize.Parcelize;

@Parcelize
class Car(
    val id: Int,//Identifier for the car
    val name: String,//Car brand
    val model: String,//Specific model name
    val year: Int, //Year
    val rating: Float,
    val kilometers: Int,//Total kilometers driven
    val dailyCost: Int,//Daily rental cost
    val imageResId: Int, // Resource ID
    var isRented: Boolean = false, // Whether the car is currently rented
    var isFavorite: Boolean = false//Whether the car is marked as favorite
) : Parcelable {

    //get display full name
    fun getDisplayName(): String {
        return this.toString();
    }
    override fun toString(): String {
        return "${this.name} ${this.model} (${this.year})"
    }
}
