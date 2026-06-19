package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class Student(
    @PrimaryKey val studentId: String, // Roll number (treated as unique ID)
    val name: String,
    val cgpa: Double,
    val role: String,
    val projects: List<String>,
    val skills: Set<String>
) {
    // Check placement eligibility: cgpa >= 7.0 and "Python" in skills
    val isEligible: Boolean
        get() = cgpa >= 7.0 && skills.any { it.trim().equals("Python", ignoreCase = true) }

    // Explanation why not eligible
    val eligibilityExplanation: String
        get() {
            if (isEligible) return "Eligible"
            val hasCgpa = cgpa >= 7.0
            val hasPython = skills.any { it.trim().equals("Python", ignoreCase = true) }
            return when {
                !hasCgpa && !hasPython -> "CGPA is below 7.0 and missing required skill 'Python'"
                !hasCgpa -> "CGPA is below 7.0 (Current: $cgpa)"
                else -> "Missing required skill 'Python'"
            }
        }
}
