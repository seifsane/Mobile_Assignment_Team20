package com.example.assignment1

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TotalSpendActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_total_spend)
        val date = intent.getStringExtra("SELECTED_DATE") ?: return
        val totalTextView = findViewById<TextView>(R.id.totalTextView)


        val db = ExpenseDatabase.getInstance(this)
        val dao = db.ExpensesOperations()

        lifecycleScope.launch(Dispatchers.IO) {
            val total = dao.GetTotalSpendsForDate(date) ?: 0.0
            withContext(Dispatchers.Main) {
                totalTextView.text = "Total spend for $date: $total"
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}