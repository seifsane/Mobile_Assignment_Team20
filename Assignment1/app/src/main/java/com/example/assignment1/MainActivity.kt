package com.example.assignment1

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.collection.emptyLongSet
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isEmpty
import androidx.core.view.isNotEmpty
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.jar.Attributes

class MainActivity : AppCompatActivity() {
    private var SelectedDate =""
    private lateinit var dao: ExpensesDao
    private lateinit var DB : ExpenseDatabase
    private lateinit var ReturnedList : MutableList<Expenses>
    private lateinit var adapter: ArrayAdapter<String>
    private var selectedDate = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val ExpenName = findViewById<EditText>(R.id.EName)
        val ExpenAmount = findViewById<EditText>(R.id.EAmount)
        val SelectedDate = findViewById<CalendarView>(R.id.EDate)
        val AddBtn = findViewById<Button>(R.id.EAdd)
        val FilterBtn = findViewById<Button>(R.id.Efilter)
        val ShowAllBtn = findViewById<Button>(R.id.EShowAll)
        val ListView1 = findViewById<ListView>(R.id.Seif)



        DB = ExpenseDatabase.getInstance(this)
        dao = DB.ExpensesOperations()




        AddBtn.setOnClickListener {
            addExpense()
        }
        FilterBtn.setOnClickListener {
            FilterExpense()
        }
        ShowAllBtn.setOnClickListener {
            ShowAllExpense()
        }

        ReturnedList = mutableListOf()
        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            ReturnedList.map { expense ->
                "${expense.Name} - ${expense.amount}  - ${expense.Date}" }
        )
        ListView1.adapter = adapter

        ListView1.setOnItemClickListener { _, _, position, _ ->
            val expense = ReturnedList[position]
            val intent = Intent(this, TotalSpendActivity::class.java)
            intent.putExtra("SELECTED_DATE", expense.Date)
            startActivity(intent)
        }
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

    }
    private fun addExpense(){
        val ExpenName = findViewById<EditText>(R.id.EName)
        val ExpenAmount = findViewById<EditText>(R.id.EAmount)
        val calendarView = findViewById<CalendarView>(R.id.EDate)

        calendarView.setOnDateChangeListener { _, year, month, day ->
            selectedDate = "$day/${month + 1}/$year"
        }

        val name = ExpenName.text.toString().trim()
        val amountText = ExpenAmount.text.toString().trim()


        if (name.isEmpty() || amountText.isEmpty() || selectedDate.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountText.toDouble()

            lifecycleScope.launch (Dispatchers.IO)
            {
                val expense = Expenses(Name = name, amount = amount,  Date = selectedDate)

                dao.insert(expense)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@MainActivity, "Expenses Added ", Toast.LENGTH_SHORT).show()
                    ExpenName.text.clear()
                    ExpenAmount.text.clear()
                    ReturnedList.add(expense)
                    adapter.add("${expense.Name} - ${expense.amount} - ${expense.Date}")

                }

            }


    }
    private fun FilterExpense()
    {
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
            return
        }
        lifecycleScope.launch(Dispatchers.IO) {
            val res = dao.GetExpensesByDate(selectedDate)
            withContext(Dispatchers.Main) {
                ReturnedList.clear()
                adapter.clear()
                ReturnedList.addAll(res)
                adapter.addAll(res.map { "${it.Name} - ${it.amount} - ${it.Date}" })
                Toast.makeText(
                    this@MainActivity,
                    "Filtered by date: $selectedDate",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }



    }

    private fun ShowAllExpense()
    {
        lifecycleScope.launch(Dispatchers.IO) {
            val res = dao.GetAllExpenses()
            withContext(Dispatchers.Main) {
                ReturnedList.addAll(res)
                adapter.addAll(res.map { "${it.Name} - ${it.amount} - ${it.Date}" })
                Toast.makeText(
                    this@MainActivity,
                    "all expenses showed",
                    Toast.LENGTH_SHORT
                ).show()

            }
        }
    }

}