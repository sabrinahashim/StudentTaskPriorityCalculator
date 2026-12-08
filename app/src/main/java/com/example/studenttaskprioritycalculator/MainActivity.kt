package com.example.studenttaskprioritycalculator

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class MainActivity : AppCompatActivity() {

    private lateinit var etTaskName: EditText
    private lateinit var spinnerTaskType: Spinner
    private lateinit var btnStartDate: Button
    private lateinit var btnDueDate: Button
    private lateinit var btnCalculate: Button
    private lateinit var resultCard: LinearLayout
    private lateinit var tvResult: TextView

    private var startDate: Calendar? = null
    private var dueDate: Calendar? = null

    private val dateFormat =
        SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    private val taskTypes = arrayOf(
        "Select task type",
        "Assignment",
        "Quiz Preparation",
        "Revision",
        "Project",
        "Presentation",
        "Tutorial / Homework"
    )

    // Initial estimated hours for each task type.
    // These are planning assumptions, not measured durations.
    private val estimatedHours = intArrayOf(
        0, 4, 2, 3, 10, 5, 2
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etTaskName = findViewById(R.id.etTaskName)
        spinnerTaskType = findViewById(R.id.spinnerTaskType)
        btnStartDate = findViewById(R.id.btnStartDate)
        btnDueDate = findViewById(R.id.btnDueDate)
        btnCalculate = findViewById(R.id.btnCalculate)
        resultCard = findViewById(R.id.resultCard)
        tvResult = findViewById(R.id.tvResult)

        dateFormat.isLenient = false

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            taskTypes
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerTaskType.adapter = adapter

        btnStartDate.setOnClickListener {
            showDatePicker(true)
        }

        btnDueDate.setOnClickListener {
            showDatePicker(false)
        }

        btnCalculate.setOnClickListener {
            generateTaskPlan()
        }
    }

    private fun showDatePicker(isStartDate: Boolean) {

        val today = Calendar.getInstance()
        val selected = if (isStartDate) startDate else dueDate
        val initial = selected ?: today

        val picker = DatePickerDialog(
            this,
            { _, year, month, day ->

                val date = Calendar.getInstance().apply {
                    set(year, month, day, 0, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                if (isStartDate) {
                    startDate = date
                    btnStartDate.text = dateFormat.format(date.time)
                } else {
                    dueDate = date
                    btnDueDate.text = dateFormat.format(date.time)
                }

                resultCard.visibility = LinearLayout.GONE
            },
            initial.get(Calendar.YEAR),
            initial.get(Calendar.MONTH),
            initial.get(Calendar.DAY_OF_MONTH)
        )

        val minimumDate = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        picker.datePicker.minDate = minimumDate.timeInMillis
        picker.show()
    }

    private fun generateTaskPlan() {

        val taskName = etTaskName.text.toString().trim()
        val taskTypeIndex = spinnerTaskType.selectedItemPosition

        if (taskName.isEmpty()) {
            etTaskName.error = "Please enter a task name"
            etTaskName.requestFocus()
            return
        }

        if (taskTypeIndex == 0) {
            Toast.makeText(
                this,
                "Please select a task type",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val start = startDate
        val due = dueDate

        if (start == null) {
            Toast.makeText(
                this,
                "Please select a start date",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (due == null) {
            Toast.makeText(
                this,
                "Please select a due date",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (due.before(start)) {
            Toast.makeText(
                this,
                "Due date cannot be before start date",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val hours = estimatedHours[taskTypeIndex]

        // Inclusive calendar days in the planning period.
        val daysAvailable = TimeUnit.MILLISECONDS.toDays(
            due.timeInMillis - start.timeInMillis
        ).toInt() + 1

        val dailyHours = hours.toDouble() / daysAvailable

        val recommendation = when {
            daysAvailable <= 2 ->
                "Start immediately. Your deadline is very close."

            dailyHours > 3.0 ->
                "Heavy workload. Divide the task into smaller sessions."

            daysAvailable <= 5 ->
                "Start early and follow a consistent study schedule."

            else ->
                "You have time to plan. Avoid leaving it until the last day."
        }

        val result = """
            Task: $taskName

            Type: ${taskTypes[taskTypeIndex]}

            Start: ${dateFormat.format(start.time)}

            Due: ${dateFormat.format(due.time)}

            Estimated Workload: $hours hours

            Available Days: $daysAvailable

            Suggested Daily Study:
            ${String.format(Locale.ENGLISH, "%.1f", dailyHours)} hours/day

            Recommendation:
            $recommendation
        """.trimIndent()

        tvResult.text = result
        resultCard.visibility = LinearLayout.VISIBLE
    }
}
