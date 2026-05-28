package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.ProjectExperience
import com.example.data.entities.ResumeProfile
import com.example.data.entities.WorkExperience
import com.example.ui.viewmodel.AiOpState
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResumeScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val resume by viewModel.resumeProfile.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val auditReport by viewModel.resumeAudit.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var activeTab by remember { mutableStateOf(0) } // 0: Editor, 1: Live Preview
    var showAddWorkDialog by remember { mutableStateOf(false) }
    var showAddProjectDialog by remember { mutableStateOf(false) }
    var showRoleDialogForSummary by remember { mutableStateOf(false) }
    var targetRoleForSummary by remember { mutableStateOf("") }

    // Temporary values for dialog insertions
    var tempTitle by remember { mutableStateOf("") }
    var tempCompany by remember { mutableStateOf("") }
    var tempLocation by remember { mutableStateOf("") }
    var tempDuration by remember { mutableStateOf("") }
    var tempDescription by remember { mutableStateOf("") }

    val safeResume = resume ?: ResumeProfile()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Mode Selector: Editor / Preview
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text("Profile Editor", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Outlined.Edit, contentDescription = "Edit Profile") },
                modifier = Modifier.testTag("tab_editor")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text("Resume Preview", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Outlined.Description, contentDescription = "Resume Preview") },
                modifier = Modifier.testTag("tab_preview")
            )
        }

        // AI System Banner Status
        AnimatedVisibility(
            visible = aiState is AiOpState.Loading || aiState is AiOpState.Error,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                color = when (aiState) {
                    is AiOpState.Error -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.primaryContainer
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (aiState is AiOpState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = (aiState as AiOpState.Loading).message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else if (aiState is AiOpState.Error) {
                        Icon(
                            Icons.Filled.Error,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = (aiState as AiOpState.Error).error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.clearAiState() }) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss")
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            // EDITOR FORM
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Featured AI Bento Action Banner
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "AI POWERED PROFILE",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.5.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Smart Resume Architect",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (safeResume.fullName.isNotBlank()) {
                                        "Portfolio of ${safeResume.fullName} • STAR bullets optimized"
                                    } else {
                                        "Drafting active • Use AI STAR Polish below"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                )
                                
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = { activeTab = 1 },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(20.dp),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                    ) {
                                        Text("Preview Sheet", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp))
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.saveResume(
                                                com.example.data.entities.ResumeProfile(
                                                    id = 1,
                                                    fullName = "Alex Student",
                                                    email = "alex.student@university.edu",
                                                    phone = "+1 (555) 019-2834",
                                                    website = "https://alexdev.io",
                                                    github = "https://github.com/alex-dev",
                                                    linkedin = "https://linkedin.com/in/alex-student",
                                                    collegeName = "Grand Tech University",
                                                    major = "Computer Science & Engineering",
                                                    degree = "B.S. Computer Science",
                                                    gpa = "3.85",
                                                    graduationDate = "May 2027",
                                                    summary = "Highly motivated Computer Science student with strong foundations in software engineering, mobile development, and automated testing architectures. Proven experience building responsive layouts and scalable local database systems using Jetpack Compose and Room. Eager to bring passion and solid academic projects to a dynamic software engineering internship.",
                                                    skills = "Kotlin, Jetpack Compose, Android SDK, Java, Python, Room DB, SQLite, Git, REST APIs, Retrofit, Coroutines",
                                                    workExperiences = listOf(
                                                        com.example.data.entities.WorkExperience(
                                                            title = "Software Engineer Intern",
                                                            company = "Alpha App Studio",
                                                            location = "San Francisco, CA (Remote)",
                                                            duration = "June 2025 - August 2025",
                                                            description = "• Developed dynamic Compose components and integrated localized state flows with 98% crash-free sessions.\n• Designed modular background sync pipelines leveraging WorkManager and Retrofit REST services."
                                                        ),
                                                        com.example.data.entities.WorkExperience(
                                                            title = "Research Assistant",
                                                            company = "GT Mobile Lab",
                                                            location = "Atlanta, GA",
                                                            duration = "September 2024 - Present",
                                                            description = "• Audited Android codebase architectures for performance bottlenecks during database read/write loops.\n• Created comprehensive automation scripts reducing testing build times by 15% overall."
                                                        )
                                                    ),
                                                    projects = listOf(
                                                        com.example.data.entities.ProjectExperience(
                                                            title = "Yeono Career Command Hub",
                                                            role = "Lead Mobile Architect",
                                                            technologies = "Kotlin, Room, Jetpack Compose, M3",
                                                            description = "Successfully engineered a smart career helper app, automating resume building, bento-styled tracking, and placement challenge arenas.",
                                                            link = "https://github.com/alex-dev/yeono-hub"
                                                        ),
                                                        com.example.data.entities.ProjectExperience(
                                                            title = "Safe Scam Shield",
                                                            role = "Full-stack Android Developer",
                                                            technologies = "Python, Kotlin, Retrofit",
                                                            description = "Built an anti-fraud security analyzer screen with visual threat meter scores and smart predictive alert warnings.",
                                                            link = "https://github.com/alex-dev/scam-shield"
                                                        )
                                                    )
                                                )
                                            )
                                            Toast.makeText(context, "Completed! Resume profile prefilled with standard student details.", Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        ),
                                        shape = RoundedCornerShape(20.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("prefill_profile_button")
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Pre-Fill Details", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Bento Strength Audit & AI Checklist Card
                item {
                    val completenessScore = remember(safeResume) {
                        var score = 0
                        if (safeResume.fullName.isNotBlank()) score += 15
                        if (safeResume.email.isNotBlank() || safeResume.phone.isNotBlank()) score += 15
                        if (safeResume.collegeName.isNotBlank() && safeResume.major.isNotBlank()) score += 20
                        if (safeResume.summary.isNotBlank()) score += 15
                        if (safeResume.skills.isNotBlank()) score += 15
                        if (safeResume.workExperiences.isNotEmpty()) score += 10
                        if (safeResume.projects.isNotEmpty()) score += 10
                        score
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Analytics,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "Bento Strength Audit",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Completeness and recruiter score",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                // Interactive Score Badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            when {
                                                completenessScore < 50 -> Color(0xFFFEE2E2)
                                                completenessScore < 80 -> Color(0xFFFEF3C7)
                                                else -> Color(0xFFD1FAE5)
                                            }
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "$completenessScore/100",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = when {
                                            completenessScore < 50 -> Color(0xFFB91C1C)
                                            completenessScore < 80 -> Color(0xFFD97706)
                                            else -> Color(0xFF047857)
                                        }
                                    )
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            LinearProgressIndicator(
                                progress = { completenessScore / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = when {
                                    completenessScore < 50 -> Color(0xFFEF4444)
                                    completenessScore < 80 -> Color(0xFFF59E0B)
                                    else -> Color(0xFF10B981)
                                },
                                trackColor = MaterialTheme.colorScheme.outline
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))

                            if (auditReport == null) {
                                Text(
                                    text = "Have AI evaluate your inputs, spot weaker statements, and recommend key action points to boost interview calls.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.DarkGray
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { viewModel.auditResume(safeResume) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Analyze with AI Audit", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(14.dp)
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "RECRUITER AUDIT REPORT",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            IconButton(
                                                onClick = { viewModel.clearResumeAudit() },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(Icons.Filled.Close, contentDescription = "Clear report", modifier = Modifier.size(14.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = auditReport ?: "",
                                            style = MaterialTheme.typography.bodyMedium,
                                            lineHeight = 18.sp,
                                            color = Color.DarkGray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Personal Info Card
                item {
                    EditorSectionCard(
                        title = "Personal Information",
                        icon = Icons.Outlined.Person
                    ) {
                        OutlinedTextField(
                            value = safeResume.fullName,
                            onValueChange = { viewModel.saveResume(safeResume.copy(fullName = it)) },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("resume_fullname_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = safeResume.email,
                                onValueChange = { viewModel.saveResume(safeResume.copy(email = it)) },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 4.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                            )
                            OutlinedTextField(
                                value = safeResume.phone,
                                onValueChange = { viewModel.saveResume(safeResume.copy(phone = it)) },
                                label = { Text("Phone") },
                                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 4.dp),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = safeResume.linkedin,
                                onValueChange = { viewModel.saveResume(safeResume.copy(linkedin = it)) },
                                label = { Text("LinkedIn") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = safeResume.github,
                                onValueChange = { viewModel.saveResume(safeResume.copy(github = it)) },
                                label = { Text("GitHub") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 4.dp)
                            )
                        }
                    }
                }

                // Education Card
                item {
                    EditorSectionCard(
                        title = "Education & Academics",
                        icon = Icons.Outlined.School
                    ) {
                        OutlinedTextField(
                            value = safeResume.collegeName,
                            onValueChange = { viewModel.saveResume(safeResume.copy(collegeName = it)) },
                            label = { Text("University / College Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = safeResume.major,
                                onValueChange = { viewModel.saveResume(safeResume.copy(major = it)) },
                                label = { Text("Major / Focus Areas") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .padding(end = 4.dp)
                                    .testTag("resume_major_input")
                            )
                            OutlinedTextField(
                                value = safeResume.gpa,
                                onValueChange = { viewModel.saveResume(safeResume.copy(gpa = it)) },
                                label = { Text("GPA (e.g. 3.8)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(0.7f)
                                    .padding(start = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = safeResume.degree,
                                onValueChange = { viewModel.saveResume(safeResume.copy(degree = it)) },
                                label = { Text("Degree (e.g., BS, BBA)") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 4.dp)
                            )
                            OutlinedTextField(
                                value = safeResume.graduationDate,
                                onValueChange = { viewModel.saveResume(safeResume.copy(graduationDate = it)) },
                                label = { Text("Expected Grad Date") },
                                singleLine = true,
                                placeholder = { Text("e.g., May 2027") },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 4.dp)
                            )
                        }
                    }
                }

                // Professional Summary Section + AI Draft Generator
                item {
                    EditorSectionCard(
                        title = "Objective / Summary",
                        icon = Icons.Outlined.RateReview
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "AI Summary Drafter",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { showRoleDialogForSummary = true },
                                modifier = Modifier.testTag("ai_draft_summary_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Draft objective", fontSize = 12.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = safeResume.summary,
                            onValueChange = { viewModel.saveResume(safeResume.copy(summary = it)) },
                            label = { Text("Professional Statement") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            placeholder = { Text("Write a brief introduction or click generate to draft standard summary optimized by AI.") }
                        )
                    }
                }

                // Skills Card
                item {
                    EditorSectionCard(
                        title = "Skills Portfolio",
                        icon = Icons.Outlined.List
                    ) {
                        OutlinedTextField(
                            value = safeResume.skills,
                            onValueChange = { viewModel.saveResume(safeResume.copy(skills = it)) },
                            label = { Text("Skills List (comma-separated)") },
                            placeholder = { Text("Kotlin, Python, Figma, Git, React, Java") },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                Icon(Icons.Outlined.AddCircle, contentDescription = null)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Display chips
                        if (safeResume.skills.isNotBlank()) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                safeResume.skills.split(",").forEach { skill ->
                                    val trimmed = skill.trim()
                                    if (trimmed.isNotEmpty()) {
                                        AssistChip(
                                            onClick = { },
                                            label = { Text(trimmed) },
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Work Experience Card list
                item {
                    EditorSectionCard(
                        title = "Work & Internship Experience",
                        icon = Icons.Outlined.WorkOutline,
                        action = {
                            TextButton(onClick = { showAddWorkDialog = true }) {
                                Icon(Icons.Filled.Add, contentDescription = "Add Experience")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Work")
                            }
                        }
                    ) {
                        if (safeResume.workExperiences.isEmpty()) {
                            EmptySectionNotice("No experience added yet. College work, part-time jobs, and organization listings count!")
                        } else {
                            safeResume.workExperiences.forEachIndexed { index, exp ->
                                var detailsDraft by remember(exp.description) { mutableStateOf(exp.description) }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(exp.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                                Text("${exp.company} • ${exp.duration}", style = MaterialTheme.typography.bodyMedium)
                                            }
                                            IconButton(onClick = {
                                                val updatedList = safeResume.workExperiences.toMutableList().apply { removeAt(index) }
                                                viewModel.saveResume(safeResume.copy(workExperiences = updatedList))
                                            }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        // Edit/Polish Experience bullets
                                        OutlinedTextField(
                                            value = detailsDraft,
                                            onValueChange = {
                                                detailsDraft = it
                                                val updatedList = safeResume.workExperiences.toMutableList().apply {
                                                    this[index] = exp.copy(description = it)
                                                }
                                                viewModel.saveResume(safeResume.copy(workExperiences = updatedList))
                                            },
                                            label = { Text("Role bullet points description") },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(100.dp),
                                            placeholder = { Text("Describe what you accomplished in this role. Be simple or descriptive.") }
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = {
                                                viewModel.polishExperienceBullet(detailsDraft) { polished ->
                                                    detailsDraft = polished
                                                    val updatedList = safeResume.workExperiences.toMutableList().apply {
                                                        this[index] = exp.copy(description = polished)
                                                    }
                                                    viewModel.saveResume(safeResume.copy(workExperiences = updatedList))
                                                    Toast.makeText(context, "Polished experience with STAR methods!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier
                                                .align(Alignment.End)
                                                .testTag("ai_bullet_polish_work_button"),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("AI STAR Polish", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Projects Card list
                item {
                    EditorSectionCard(
                        title = "Academic & Personal Projects",
                        icon = Icons.Outlined.Architecture,
                        action = {
                            TextButton(onClick = { showAddProjectDialog = true }) {
                                Icon(Icons.Filled.Add, contentDescription = "Add Project")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Project")
                            }
                        }
                    ) {
                        if (safeResume.projects.isEmpty()) {
                            EmptySectionNotice("No projects listed. Classroom team engineering, hackathon projects, and coding portfolios are high items!")
                        } else {
                            safeResume.projects.forEachIndexed { index, proj ->
                                var projectDraft by remember(proj.description) { mutableStateOf(proj.description) }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(proj.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                                                Text("Role: ${proj.role} • Tech: ${proj.technologies}", style = MaterialTheme.typography.bodyMedium)
                                            }
                                            IconButton(onClick = {
                                                val updatedList = safeResume.projects.toMutableList().apply { removeAt(index) }
                                                viewModel.saveResume(safeResume.copy(projects = updatedList))
                                            }) {
                                                Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        // Edit/Polish Project descriptions
                                        OutlinedTextField(
                                            value = projectDraft,
                                            onValueChange = {
                                                projectDraft = it
                                                val updatedList = safeResume.projects.toMutableList().apply {
                                                    this[index] = proj.copy(description = it)
                                                }
                                                viewModel.saveResume(safeResume.copy(projects = updatedList))
                                            },
                                            label = { Text("What did you build?") },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(100.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = {
                                                viewModel.polishExperienceBullet(projectDraft) { polished ->
                                                    projectDraft = polished
                                                    val updatedList = safeResume.projects.toMutableList().apply {
                                                        this[index] = proj.copy(description = polished)
                                                    }
                                                    viewModel.saveResume(safeResume.copy(projects = updatedList))
                                                    Toast.makeText(context, "Polished project bullets with AI STAR!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            modifier = Modifier
                                                .align(Alignment.End)
                                                .testTag("ai_bullet_polish_project_button"),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("AI STAR Polish", fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // LIVE PREVIEW PORTFOLIO SHEET
            val finalResumeText = buildString {
                append("**${safeResume.fullName.ifBlank { "YOUR NAME" }}**\n")
                append("${safeResume.email} | ${safeResume.phone}\n")
                if (safeResume.linkedin.isNotEmpty()) append("LinkedIn: ${safeResume.linkedin} ")
                if (safeResume.github.isNotEmpty()) append("| GitHub: ${safeResume.github}")
                append("\n\n---\n\n")
                
                append("### EDUCATION\n")
                append("**${safeResume.collegeName.ifBlank { "University / College" }}**\n")
                append("${safeResume.degree.ifBlank { "Degree" }} in ${safeResume.major.ifBlank { "Major" }} ")
                if (safeResume.gpa.isNotEmpty()) append("(GPA: ${safeResume.gpa}) ")
                append("| Grad: ${safeResume.graduationDate.ifBlank { "Date" }}\n\n")

                if (safeResume.summary.isNotEmpty()) {
                    append("### OBJECTIVE / PROFILE SUMMARY\n")
                    append("${safeResume.summary}\n\n")
                }

                if (safeResume.skills.isNotEmpty()) {
                    append("### TECHNICAL SKILLS LIST\n")
                    append("${safeResume.skills}\n\n")
                }

                if (safeResume.workExperiences.isNotEmpty()) {
                    append("### WORK EXPERIENCE & INTERNSHIPS\n")
                    safeResume.workExperiences.forEach { exp ->
                        append("**${exp.title}** - ${exp.company} (${exp.duration})\n")
                        append("${exp.description}\n\n")
                    }
                }

                if (safeResume.projects.isNotEmpty()) {
                    append("### ACADEMIC & PERSONAL PROJECTS\n")
                    safeResume.projects.forEach { proj ->
                        append("**${proj.title}** - ${proj.role} (${proj.technologies})\n")
                        append("${proj.description}\n\n")
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        .padding(24.dp)
                ) {
                    // Title Header formatted resume
                    Text(
                        text = safeResume.fullName.ifBlank { "YOUR NAME" },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1E3A8A)
                        ),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Text(
                        text = "${safeResume.email.ifBlank { "your.email@college.edu" }}  |  ${safeResume.phone.ifBlank { "Phone" }}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.DarkGray),
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Row(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        if (safeResume.linkedin.isNotBlank()) Text(safeResume.linkedin, fontSize = 12.sp, color = Color(0xFF1D4ED8))
                        if (safeResume.linkedin.isNotBlank() && safeResume.github.isNotBlank()) Text("  |  ", fontSize = 12.sp, color = Color.Gray)
                        if (safeResume.github.isNotBlank()) Text(safeResume.github, fontSize = 12.sp, color = Color(0xFF1D4ED8))
                    }
                    
                    Divider(color = Color.DarkGray, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

                    // Education Part
                    Text("EDUCATION", fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A), style = MaterialTheme.typography.labelLarge)
                    Text(
                        safeResume.collegeName.ifBlank { "Enter College / University details" },
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${safeResume.degree.ifBlank { "Degree" }} in ${safeResume.major.ifBlank { "Major Focus" }} ${if (safeResume.gpa.isNotEmpty()) ", GPA ${safeResume.gpa}" else ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Black
                        )
                        Text(safeResume.graduationDate, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Objective Part
                    if (safeResume.summary.isNotBlank()) {
                        Text("OBJECTIVE & PROFILE SUMMARY", fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A), style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(safeResume.summary, style = MaterialTheme.typography.bodyMedium, color = Color.Black)
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Skills Part
                    if (safeResume.skills.isNotBlank()) {
                        Text("TECHNICAL SKILLS", fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A), style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(safeResume.skills, style = MaterialTheme.typography.bodyMedium, color = Color.Black)
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Work Experience Part
                    if (safeResume.workExperiences.isNotEmpty()) {
                        Text("WORK EXPERIENCE & COLLABORATIONS", fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A), style = MaterialTheme.typography.labelLarge)
                        safeResume.workExperiences.forEach { exp ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${exp.title}, ${exp.company}", fontWeight = FontWeight.Bold, color = Color.Black)
                                Text(exp.duration, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)
                            }
                            if(exp.location.isNotBlank()) {
                                Text(exp.location, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Text(exp.description, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray, modifier = Modifier.padding(top = 2.dp))
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Projects Part
                    if (safeResume.projects.isNotEmpty()) {
                        Text("ACADEMIC & TECHNICAL PROJECTS", fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A), style = MaterialTheme.typography.labelLarge)
                        safeResume.projects.forEach { proj ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("${proj.title} [Role: ${proj.role}]", fontWeight = FontWeight.Bold, color = Color.Black)
                                Text(proj.technologies, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1E3A8A))
                            }
                            Text(proj.description, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(60.dp)) // Padding at bottom of preview sheet
                }

                // Copy Action floating at bottom
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(finalResumeText))
                        Toast.makeText(context, "Copied formatted resume Markdown text to clipboard!", Toast.LENGTH_LONG).show()
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                        .testTag("apply_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Copy Markdown Resume")
                }
            }
        }
    }

    // --- Dialog for Adding Work Experience ---
    if (showAddWorkDialog) {
        Dialog(onDismissRequest = { showAddWorkDialog = false }) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Add Experience Entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    
                    OutlinedTextField(
                        value = tempTitle,
                        onValueChange = { tempTitle = it },
                        label = { Text("Job Title (e.g., Tutor, Tech Intern)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempCompany,
                        onValueChange = { tempCompany = it },
                        label = { Text("Company / Organization") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempLocation,
                        onValueChange = { tempLocation = it },
                        label = { Text("Location (e.g. San Jose, CA)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempDuration,
                        onValueChange = { tempDuration = it },
                        label = { Text("Duration dates") },
                        placeholder = { Text("e.g. June 2025 - Aug 2025") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempDescription,
                        onValueChange = { tempDescription = it },
                        label = { Text("Role Description accomplishments") },
                        placeholder = { Text("Explain basic activities, then polish with STAR after insertion!") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {
                            // Reset and dismiss
                            tempTitle = ""; tempCompany = ""; tempLocation = ""; tempDuration = ""; tempDescription = ""
                            showAddWorkDialog = false
                        }) {
                            Text("Cancel")
                        }
                        Button(onClick = {
                            if (tempTitle.isNotBlank()) {
                                val updated = safeResume.workExperiences.toMutableList().apply {
                                    add(
                                        WorkExperience(
                                            title = tempTitle,
                                            company = tempCompany,
                                            location = tempLocation,
                                            duration = tempDuration,
                                            description = tempDescription
                                        )
                                    )
                                }
                                viewModel.saveResume(safeResume.copy(workExperiences = updated))
                                tempTitle = ""; tempCompany = ""; tempLocation = ""; tempDuration = ""; tempDescription = ""
                                showAddWorkDialog = false
                            }
                        }) {
                            Text("Add Entry")
                        }
                    }
                }
            }
        }
    }

    // --- Dialog for Adding Project Experience ---
    if (showAddProjectDialog) {
        Dialog(onDismissRequest = { showAddProjectDialog = false }) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Add Project Entry", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    OutlinedTextField(
                        value = tempTitle,
                        onValueChange = { tempTitle = it },
                        label = { Text("Project Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempLocation, // Used as tech stack entry for projects
                        onValueChange = { tempLocation = it },
                        label = { Text("Tech stack used") },
                        placeholder = { Text("e.g. Kotlin, Compose, Firebase") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempCompany, // Used as Role inside project
                        onValueChange = { tempCompany = it },
                        label = { Text("Your role in project (e.g. Lead Builder)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tempDescription,
                        onValueChange = { tempDescription = it },
                        label = { Text("Project achievements") },
                        placeholder = { Text("Explain accomplishments to polish later!") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {
                            tempTitle = ""; tempLocation = ""; tempCompany = ""; tempDescription = ""
                            showAddProjectDialog = false
                        }) {
                            Text("Cancel")
                        }
                        Button(onClick = {
                            if (tempTitle.isNotBlank()) {
                                val updated = safeResume.projects.toMutableList().apply {
                                    add(
                                        ProjectExperience(
                                            title = tempTitle,
                                            role = tempCompany,
                                            technologies = tempLocation,
                                            description = tempDescription
                                        )
                                    )
                                }
                                viewModel.saveResume(safeResume.copy(projects = updated))
                                tempTitle = ""; tempLocation = ""; tempCompany = ""; tempDescription = ""
                                showAddProjectDialog = false
                            }
                        }) {
                            Text("Add entry")
                        }
                    }
                }
            }
        }
    }

    // --- Dialog to Input Target Roles for Summary Drafting ---
    if (showRoleDialogForSummary) {
        Dialog(onDismissRequest = { showRoleDialogForSummary = false }) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("AI Objective Customization", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("What jobs/internships are you aiming to apply for? Tell AI to optimize keywords.", fontSize = 13.sp, color = Color.Gray)
                    
                    OutlinedTextField(
                        value = targetRoleForSummary,
                        onValueChange = { targetRoleForSummary = it },
                        label = { Text("Desired Role Title") },
                        placeholder = { Text("e.g. Mobile Developer, Financial Analyst") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showRoleDialogForSummary = false }) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                showRoleDialogForSummary = false
                                viewModel.generateResumeSummary(safeResume, targetRoleForSummary) { drafted ->
                                    viewModel.saveResume(safeResume.copy(summary = drafted))
                                }
                            }
                        ) {
                            Text("Generate")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditorSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                action?.invoke()
            }
            Spacer(modifier = Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
fun EmptySectionNotice(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
