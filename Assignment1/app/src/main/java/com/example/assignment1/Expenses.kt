package com.example.assignment1

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Expenses")
data class Expenses(
    @PrimaryKey (autoGenerate = true) val Id : Int =0,
    val Name : String,
    val amount : Double,
    val Date : String
)
