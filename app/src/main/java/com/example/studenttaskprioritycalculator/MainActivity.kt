package com.example.studenttaskprioritycalculator

import android.os.Bundle
import android.graphics.Color
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etTaskName: EditText
    private lateinit var etDeadline: EditText
    private lateinit var spinnerImportance: Spinner
    private lateinit var etHours: EditText
    private lateinit var btnCalculate: Button
    private lateinit var tvResult: TextView

    private val importanceOptions = arrayOf(
        "Select importance level",
        "Very Low - Optional activity",
        "Low - Minor academic task",
        "Medium - Regular homework or quiz",
        "High - Important graded assignment",
        "Very High - Final exam or major project"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etTaskName = findViewById(R.id.etTaskName)
        etDeadline = findViewById(R.id.etDeadline)
        spinnerImportance = findViewById(R.id.spinnerImportance)
        etHours = findViewById(R.id.etHours)
        btnCalculate = findViewById(R.id.btnCalculate)
        tvResult = findViewById(R.id.tvResult)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            importanceOptions
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerImportance.adapter = adapter

        btnCalculate.setOnClickListener {
            calculatePriority()
        }
    }

    private fun calculatePriority() {

        val taskName = etTaskName.text.toString().trim()
        val deadline = etDeadline.text.toString().toIntOrNull()
        val importance = spinnerImportance.selectedItemPosition
        val hours = etHours.text.toString().toDoubleOrNull()

        if (taskName.isEmpty()) {
            etTaskName.error = "Please enter a task name"
            etTaskName.requestFocus()
            return
        }

        if (deadline == null || deadline < 0) {
            etDeadline.error = "Enter a valid number of days (0 or more)"
            etDeadline.requestFocus()
            return
        }

        if (importance == 0) {
            showResult(
                "Please select an importance level.",
                "#D97706"
            )
            return
        }

        if (hours == null || !hours.isFinite() || hours <= 0) {
            etHours.error = "Enter valid hours greater than 0"
            etHours.requestFocus()
            return
        }

        val priority: String
        val explanation: String
        val color: String

        when {
            deadline <= 2 -> {
                priority = "HIGH PRIORITY"
                explanation = "The deadline is very close."
                color = "#DC2626"
            }

            importance >= 4 && deadline <= 5 -> {
                priority = "HIGH PRIORITY"
                explanation =
                    "This is an important task with an approaching deadline."
                color = "#DC2626"
            }

            deadline <= 7 -> {
                priority = "MEDIUM PRIORITY"
                explanation = "The deadline is within one week."
                color = "#D97706"
            }

            importance >= 3 -> {
                priority = "MEDIUM PRIORITY"
                explanation = "The task has moderate or high importance."
                color = "#D97706"
            }

            hours >= 8 -> {
                priority = "MEDIUM PRIORITY"
                explanation = "The task requires substantial working time."
                color = "#D97706"
            }

            else -> {
                priority = "LOW PRIORITY"
                explanation =
                    "The task is less urgent under the current rules."
                color = "#15803D"
            }
        }

        val result = """
            $priority

            Task: $taskName
            Deadline: $deadline day(s)
            Importance: ${importanceOptions[importance]}
            Estimated Hours: $hours hour(s)

            Reason: $explanation
        """.trimIndent()

        showResult(result, color)
    }

    private fun showResult(message: String, color: String) {
        tvResult.text = message
        tvResult.setTextColor(Color.parseColor(color))
        tvResult.visibility = View.VISIBLE
    }
}
