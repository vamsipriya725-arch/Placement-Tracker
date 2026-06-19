package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Student
import com.example.data.StudentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StudentRepository
    val searchQuery = MutableStateFlow("")

    val students: StateFlow<List<Student>>
    
    // A reactive state that filters students dynamically based on search query
    val filteredStudents: StateFlow<List<Student>>

    init {
        val studentDao = AppDatabase.getDatabase(application).studentDao()
        repository = StudentRepository(studentDao)
        students = repository.allStudents.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        filteredStudents = combine(students, searchQuery) { list, query ->
            if (query.isBlank()) {
                list
            } else {
                list.filter {
                    it.name.contains(query, ignoreCase = true) ||
                    it.studentId.contains(query, ignoreCase = true) ||
                    it.skills.any { skill -> skill.contains(query, ignoreCase = true) }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun addStudent(
        studentId: String,
        name: String,
        cgpa: Double,
        role: String,
        projects: List<String>,
        skillsString: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val cleanId = studentId.trim()
        val cleanName = name.trim()
        val cleanRole = role.trim()

        if (cleanId.isEmpty()) {
            onError("Student ID (Roll Number) cannot be empty")
            return
        }
        if (cleanName.isEmpty()) {
            onError("Student Name cannot be empty")
            return
        }
        if (cleanRole.isEmpty()) {
            onError("Role specification cannot be empty")
            return
        }
        if (cgpa < 0.0 || cgpa > 10.0) {
            onError("CGPA must be between 0.0 and 10.0")
            return
        }

        // Parse skills: space separated or comma separated or both
        val delimiter = if (skillsString.contains(",")) "," else " "
        val skillsSet = skillsString
            .split(delimiter)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        if (skillsSet.isEmpty()) {
            onError("Please enter at least one skill")
            return
        }

        viewModelScope.launch {
            try {
                val student = Student(
                    studentId = cleanId,
                    name = cleanName,
                    cgpa = cgpa,
                    role = cleanRole,
                    projects = projects.map { it.trim() }.filter { it.isNotEmpty() },
                    skills = skillsSet
                )
                repository.insert(student)
                onSuccess()
            } catch (e: Exception) {
                onError("Database error: ${e.message}")
            }
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.delete(student)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }

    fun preseedSampleCandidates() {
        viewModelScope.launch {
            val samples = listOf(
                Student(
                    studentId = "CS2026-01",
                    name = "Alice Vance",
                    cgpa = 9.2,
                    role = "Frontend Lead",
                    projects = listOf("Interactive CSS Grid Designer", "Custom Weather Widget"),
                    skills = setOf("Kotlin", "HTML", "Compose", "TypeScript")
                ),
                Student(
                    studentId = "CS2026-02",
                    name = "Bob Sharma",
                    cgpa = 8.5,
                    role = "Data Scientist",
                    projects = listOf("Neural Sales Predictor", "Customer Sentiment Pipeline"),
                    skills = setOf("Python", "SQL", "Pandas", "Scikit-Learn")
                ), // Python and CGPA 8.5 -> Eligible!
                Student(
                    studentId = "CS2026-03",
                    name = "Charlie Rose",
                    cgpa = 6.8,
                    role = "Backend Developer",
                    projects = listOf("Secure e-Commerce Backend", "Auth Service API"),
                    skills = setOf("Python", "Django", "PostgreSQL", "Docker")
                ), // Has Python but CGPA < 7.0 -> Not Eligible (low CGPA)
                Student(
                    studentId = "CS2026-04",
                    name = "Diana Prince",
                    cgpa = 7.9,
                    role = "Android Engineer",
                    projects = listOf("Decentralized Chat Application", "Smart Workout Tracker"),
                    skills = setOf("Kotlin", "Java", "Jetpack Compose", "Coroutines")
                ) // CGPA >= 7.0 but missing Python -> Not Eligible (missing Python)
            )

            samples.forEach { repository.insert(it) }
        }
    }
}
