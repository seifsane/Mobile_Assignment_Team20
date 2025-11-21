package com.example.assignment1

import android.content.Context
import androidx.annotation.UiContext
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Expenses::class], version = 1)


abstract class  ExpenseDatabase : RoomDatabase(){
    abstract fun ExpensesOperations(): ExpensesDao

    companion object{
        @Volatile
        private var Inst : ExpenseDatabase? =null
        fun getInstance(context: Context) : ExpenseDatabase{
            if (Inst == null) {
                synchronized(ExpenseDatabase::class) {
                    Inst = Room.databaseBuilder(
                        context.applicationContext,
                        ExpenseDatabase::class.java,
                        "ExpensesDB"
                    ).build()
                }
            }
            return Inst!!

        }
    }
}