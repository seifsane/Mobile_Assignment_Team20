package com.example.assignment1

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ExpensesDao {
    @Insert
    suspend fun insert(expenses : Expenses)

    @Query("SELECT * FROM Expenses ORDER BY Date DESC")
    suspend fun GetAllExpenses(): List<Expenses>

    @Query("Select * From Expenses Where Date = :SelectedDate ")
    suspend fun GetExpensesByDate(SelectedDate: String): List<Expenses>

    @Query("Select SUM(amount) From expenses Where Date = :SelectedDate")
    suspend fun GetTotalSpendsForDate(SelectedDate: String): Double?
}