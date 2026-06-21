package com.example.codemath

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.codemath.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val priorityMap = mapOf("High" to 3, "Medium" to 2, "Low" to 1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.calculateButton.setOnClickListener {
            val totalHours = binding.totalstudyhours.text.toString().toDoubleOrNull()
            if (totalHours == null || totalHours <= 0) {
                Toast.makeText(this, "Please enter a valid number of study hours", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val subjects = listOf(
                binding.subject1name.text.toString(),
                binding.subject2name.text.toString(),
                binding.subject3name.text.toString()
            )

            val priorities = listOf(
                binding.subject1Priority.selectedItem.toString(),
                binding.subject2Priority.selectedItem.toString(),
                binding.subject3Priority.selectedItem.toString()
            )

            val validSubjects = subjects.withIndex()
                .filter { it.value.isNotEmpty() }
                .map { it.index to it.value.trim() }

            if (validSubjects.isEmpty()) {
                Toast.makeText(this, "Enter at least one subject", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val totalWeight = validSubjects.sumOf { priorityMap[priorities[it.first]] ?: 1 }

            val plan = StringBuilder("Study Plan for $totalHours Hours:\n")
            for ((index, subjectName) in validSubjects) {
                val weight = priorityMap[priorities[index]] ?: 1
                val hoursForSubject = totalHours * weight / totalWeight
                plan.append("- $subjectName (${priorities[index]}): ${"%.1f".format(hoursForSubject)} hours\n")
            }

            binding.outputText.text = plan.toString()
        }
    }
}
