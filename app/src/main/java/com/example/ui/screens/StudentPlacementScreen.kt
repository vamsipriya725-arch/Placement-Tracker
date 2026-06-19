package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Student
import com.example.viewmodel.StudentViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun StudentPlacementScreen(
    viewModel: StudentViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val students by viewModel.students.collectAsStateWithLifecycle()
    val filteredStudents by viewModel.filteredStudents.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedStudentForJson by remember { mutableStateOf<Student?>(null) }
    var selectedTab by remember { mutableStateOf("Registry") } // Registry, Eligible, Search
    var showUniqueSkillsPanel by remember { mutableStateOf(false) }

    // Aggregate statistics
    val totalStudents = students.size
    val topper = remember(students) {
        if (students.isEmpty()) null else students.maxByOrNull { it.cgpa }
    }
    val allUniqueSkills = remember(students) {
        students.flatMap { it.skills }.map { it.trim() }.filter { it.isNotEmpty() }.toSortedSet()
    }

    // Filter students depending on the active tab state
    val displayedStudents = remember(filteredStudents, selectedTab) {
        when (selectedTab) {
            "Eligible" -> filteredStudents.filter { it.isEligible }
            else -> filteredStudents
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            // Elegant bottom navigation styled matching Professional Polish
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                color = Color(0xFFF0F4FA),
                border = BorderStroke(1.dp, Color(0xFFDDE2EA))
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Registry Tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedTab = "Registry" }
                            .padding(8.dp)
                            .testTag("nav_registry_tab"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selectedTab == "Registry") Color(0xFFD3E4FF) else Color.Transparent)
                                .padding(horizontal = 20.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = "Registry",
                                tint = if (selectedTab == "Registry") Color(0xFF001C38) else Color(0xFF44474E),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "Registry",
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == "Registry") FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == "Registry") Color(0xFF001C38) else Color(0xFF44474E)
                        )
                    }

                    // Eligible Tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedTab = "Eligible" }
                            .padding(8.dp)
                            .testTag("nav_eligible_tab"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selectedTab == "Eligible") Color(0xFFD3E4FF) else Color.Transparent)
                                .padding(horizontal = 20.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Eligible",
                                tint = if (selectedTab == "Eligible") Color(0xFF001C38) else Color(0xFF44474E),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "Eligible",
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == "Eligible") FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == "Eligible") Color(0xFF001C38) else Color(0xFF44474E)
                        )
                    }

                    // Search Tab
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { selectedTab = "Search" }
                            .padding(8.dp)
                            .testTag("nav_search_tab"),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selectedTab == "Search") Color(0xFFD3E4FF) else Color.Transparent)
                                .padding(horizontal = 20.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = if (selectedTab == "Search") Color(0xFF001C38) else Color(0xFF44474E),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "Search",
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == "Search") FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == "Search") Color(0xFF001C38) else Color(0xFF44474E)
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            // High Polish FAB matching overall scheme
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFFD3E4FF),
                contentColor = Color(0xFF001C38),
                modifier = Modifier.testTag("add_student_fab"),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Candidate")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFFDFBFF))
        ) {
            // Professional Polish Header Block
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Campus Portal",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = (-0.5).sp,
                                color = Color(0xFF1A1C1E)
                            )
                        )
                        Text(
                            text = "PLACEMENT TRACKER",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF74777F),
                                letterSpacing = 1.sp
                            )
                        )
                    }

                    // JD user profile block
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = Color(0xFFD3E4FF)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = "JD",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF001C38)
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scrollable capsules stats tracker
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 6.dp)
                ) {
                    // Total Candidate Badge
                    item {
                        Surface(
                            modifier = Modifier
                                .border(1.dp, Color(0xFFC4C6D0), RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp)),
                            color = Color(0xFFE0E2EC)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Total:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF44474E)
                                )
                                Text(
                                    text = "$totalStudents",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1A1C1E)
                                )
                            }
                        }
                    }

                    // Topper Badge
                    item {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp)),
                            color = Color(0xFFD3E4FF)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clickable {
                                        topper?.let {
                                            viewModel.searchQuery.value = it.name
                                            Toast.makeText(context, "Filtered to topper: ${it.name}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Topper:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF001C38)
                                )
                                Text(
                                    text = topper?.let { String.format("%.2f", it.cgpa) } ?: "0.0",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF001C38)
                                )
                            }
                        }
                    }

                    // Skills pool badge
                    item {
                        Surface(
                            modifier = Modifier
                                .clickable { showUniqueSkillsPanel = !showUniqueSkillsPanel }
                                .clip(RoundedCornerShape(16.dp)),
                            color = Color(0xFFE8DEF8)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Skills Pool:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF1D192B)
                                )
                                Text(
                                    text = "${allUniqueSkills.size}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D192B)
                                )
                                Icon(
                                    imageVector = if (showUniqueSkillsPanel) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Expand skills",
                                    tint = Color(0xFF1D192B),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Expandable Skills Pool
            AnimatedVisibility(
                visible = showUniqueSkillsPanel,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    color = Color(0xFFF0F4FA),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                        .border(1.dp, Color(0xFFDDE2EA), RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "UNIQUE SKILLS IN RESOURCE POOL:",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF44474E),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        if (allUniqueSkills.isEmpty()) {
                            Text(
                                text = "Register candidates to populate available skills pool.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF74777F)
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                allUniqueSkills.forEach { skill ->
                                    val isPython = skill.equals("Python", ignoreCase = true)
                                    val isSelected = searchQuery.equals(skill, ignoreCase = true)
                                    val chipBg = if (isSelected) Color(0xFFD3E4FF) else (if (isPython) Color(0xFFC2F0C2) else Color(0xFFF1F0F4))
                                    val chipText = if (isSelected) Color(0xFF001C38) else (if (isPython) Color(0xFF002106) else Color(0xFF44474E))

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(chipBg)
                                            .clickable {
                                                viewModel.searchQuery.value = if (isSelected) "" else skill
                                            }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (isPython) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Benchmark skill",
                                                    tint = Color(0xFF002106),
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                            Text(
                                                text = skill,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = chipText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Search and Tab Controls Box (Whenever the Search Tab is selected, or if user is searching)
            AnimatedVisibility(
                visible = selectedTab == "Search" || searchQuery.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.searchQuery.value = it },
                        placeholder = { Text("Search by candidate name, roll ID, or skill focus...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_candidates_input"),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF005FAF),
                            unfocusedBorderColor = Color(0xFFDDE2EA)
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }

            // Main Listing Title with counts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (selectedTab) {
                        "Eligible" -> "Eligible Candidates"
                        else -> "Student Registry"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1E)
                    )
                )

                Text(
                    text = "Showing ${displayedStudents.size} of $totalStudents",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF74777F)
                )
            }

            // Student Portfolios scroll list
            if (displayedStudents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Empty database",
                            tint = Color(0xFFC4C6D0),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (students.isEmpty()) "Portal Registry is Empty" else "No Matching Candidates",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1C1E)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (students.isEmpty()) {
                                "Tap the floating action button to register candidates, or seed some system demo data."
                            } else {
                                "Adjust your filters or active searches to browse candidate history."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF74777F),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        if (students.isEmpty()) {
                            Button(
                                onClick = {
                                    viewModel.preseedSampleCandidates()
                                    Toast.makeText(context, "Completed loading student archives!", Toast.LENGTH_SHORT).show()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005FAF)),
                                modifier = Modifier.testTag("preseed_demo_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Populate System Demo Data")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = displayedStudents,
                        key = { it.studentId }
                    ) { student ->
                        StudentCardItem(
                            student = student,
                            onJsonInspectClick = { selectedStudentForJson = it },
                            onDeleteClick = { viewModel.deleteStudent(it) }
                        )
                    }

                    // Dashed visual clickable card replica from Professional Polish mock-up at bottom of list
                    item {
                        DashedAddStudentCard(onClick = { showAddDialog = true })
                    }

                    // Quick controls footer
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.clearAll()
                                    Toast.makeText(context, "Cleared archives successfully", Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFBA1A1A))
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Clear All Database Records", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // JSON Dictionary object viewer modal representation matching Professional Polish slate layout
    if (selectedStudentForJson != null) {
        val student = selectedStudentForJson!!
        val jsonFormatted = remember(student) { formatStudentToJsonString(student) }

        Dialog(onDismissRequest = { selectedStudentForJson = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .padding(vertical = 16.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF1E293B),
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "JSON Portfolio Export",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                        IconButton(onClick = { selectedStudentForJson = null }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Viewer",
                                tint = Color.LightGray
                            )
                        }
                    }

                    Text(
                        text = "Represented directly as a standard JSON dictionary serialization:",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp)),
                        color = Color(0xFF0F172A),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = jsonFormatted,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF34D399) // Terminal light green
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { selectedStudentForJson = null },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155), contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Dismiss")
                        }
                    }
                }
            }
        }
    }

    // Add dialog
    if (showAddDialog) {
        AddStudentDialog(
            onDismiss = { showAddDialog = false },
            onSave = { id, name, cgpaStr, role, p1, p2, skills ->
                val cgpaValue = cgpaStr.toDoubleOrNull() ?: -1.0
                if (cgpaValue < 0.0 || cgpaValue > 10.0) {
                    Toast.makeText(context, "CGPA must be a decimal between 0.0 and 10.0", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.addStudent(
                        studentId = id,
                        name = name,
                        cgpa = cgpaValue,
                        role = role,
                        projects = listOf(p1, p2),
                        skillsString = skills,
                        onSuccess = {
                            showAddDialog = false
                            Toast.makeText(context, "Successfully saved student portfolio!", Toast.LENGTH_SHORT).show()
                        },
                        onError = { error ->
                            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            }
        )
    }
}

// Student Card Item with Rounded corners [28.dp], White background, bordered outline and subtle shadow
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentCardItem(
    student: Student,
    onJsonInspectClick: (Student) -> Unit,
    onDeleteClick: (Student) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEligible = student.isEligible

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFDDE2EA), RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Profile top header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = student.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1C1E)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ID: ${student.studentId}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF74777F),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                // Eligibility rounded-full badge status pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isEligible) Color(0xFFC2F0C2) else Color(0xFFFFDAD6))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isEligible) "Eligible" else "Ineligible",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp,
                        color = if (isEligible) Color(0xFF002106) else Color(0xFF410002),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grid specifications
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // CGPA column
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CURRENT CGPA",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF74777F),
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format("%.2f", student.cgpa),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (student.cgpa >= 7.0) Color(0xFF1A1C1E) else Color(0xFFBA1A1A)
                    )
                }

                // Role column
                Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                        text = "ROLE FOCUS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF74777F),
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = student.role,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1A1C1E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Acquired skills pool chips
            if (student.skills.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    student.skills.forEach { skill ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF1F0F4))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = skill,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF44474E)
                            )
                        }
                    }
                }
            }

            // Projects finished sub-details
            if (student.projects.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                student.projects.forEachIndexed { idx, proj ->
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("•", fontSize = 12.sp, color = Color(0xFF005FAF), modifier = Modifier.padding(end = 6.dp))
                        Text(
                            text = "Proj ${idx + 1}: $proj",
                            fontSize = 11.sp,
                            color = Color(0xFF44474E),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // If ineligible - show error description cleanly inside
            if (!isEligible) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFFFDAD6).copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "benchmark cgpa is >= 7.0 and carries matching parameter skill: Python.",
                        fontSize = 11.sp,
                        color = Color(0xFFBA1A1A),
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            // Bottom horizontal line and inspectors
            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Color(0xFFF0F4FA))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Delete portfolio icon
                IconButton(
                    onClick = { onDeleteClick(student) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Student Profile Data",
                        tint = Color(0xFFBA1A1A).copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // View JSON button
                Button(
                    onClick = { onJsonInspectClick(student) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF0F4FA),
                        contentColor = Color(0xFF005FAF)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.List,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text("View JSON", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Professional Polish Dashed add button widget at the list's bottom
@Composable
fun DashedAddStudentCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
            .drawBehind {
                val stroke = Stroke(
                    width = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                )
                val radiusPx = 28.dp.toPx()
                drawRoundRect(
                    color = Color(0xFFC4C6D0),
                    style = stroke,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(radiusPx, radiusPx)
                )
            }
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFFF3F4F9))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = Color.White,
                tonalElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001C38))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Add Student Detail",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF44474E)
            )
        }
    }
}

// Dialog entry card
@Composable
fun AddStudentDialog(
    onDismiss: () -> Unit,
    onSave: (id: String, name: String, cgpa: String, role: String, p1: String, p2: String, skills: String) -> Unit
) {
    var rollNo by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var cgpaStr by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("") }
    var p1 by remember { mutableStateOf("") }
    var p2 by remember { mutableStateOf("") }
    var skills by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Register New Candidate",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, color = Color(0xFF1A1C1E))
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = rollNo,
                    onValueChange = { rollNo = it },
                    label = { Text("Roll Number / Student ID") },
                    placeholder = { Text("e.g. CS2026-05") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    placeholder = { Text("e.g. Sarah Connor") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = cgpaStr,
                        onValueChange = { cgpaStr = it },
                        label = { Text("CGPA (0 - 10)") },
                        placeholder = { Text("e.g. 8.4") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = role,
                        onValueChange = { role = it },
                        label = { Text("Specification Role") },
                        placeholder = { Text("e.g. Backend Dev") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "PROJECTS COMPLETED:",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF74777F)
                )

                OutlinedTextField(
                    value = p1,
                    onValueChange = { p1 = it },
                    label = { Text("Project 1 (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = p2,
                    onValueChange = { p2 = it },
                    label = { Text("Project 2 (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "ACQUIRED SKILLS COLLECTION:",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF74777F)
                )

                OutlinedTextField(
                    value = skills,
                    onValueChange = { skills = it },
                    label = { Text("Acquired Skills (space separated)") },
                    placeholder = { Text("e.g. Python SQL AWS React") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Note: Include 'Python' to satisfy the default benchmark eligibility.",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF005FAF)),
                    lineHeight = 14.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(rollNo, name, cgpaStr, role, p1, p2, skills)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005FAF))
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF74777F))) {
                Text("Cancel")
            }
        }
    )
}

// Custom manual fast JSON serializer
private fun formatStudentToJsonString(student: Student): String {
    val skillsOutput = student.skills.joinToString(
        separator = "\", \"",
        prefix = "[\"",
        postfix = "\"]"
    ) { it.replace("\"", "\\\"") }
    
    val projectsOutput = student.projects.joinToString(
        separator = "\", \"",
        prefix = "[\"",
        postfix = "\"]"
    ) { it.replace("\"", "\\\"") }

    return """{
  "name": "${student.name.replace("\"", "\\\"")}",
  "cgpa": ${student.cgpa},
  "role": "${student.role.replace("\"", "\\\"")}",
  "student_id": "${student.studentId.replace("\"", "\\\"")}",
  "projects": $projectsOutput,
  "skills": $skillsOutput
}"""
}
