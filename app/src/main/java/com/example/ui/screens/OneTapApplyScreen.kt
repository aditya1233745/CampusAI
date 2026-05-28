package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.window.Dialog
import com.example.data.entities.JobPost
import com.example.data.entities.ResumeProfile
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun OneTapApplyScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val jobs by viewModel.allJobs.collectAsStateWithLifecycle()
    val applications by viewModel.allApplications.collectAsStateWithLifecycle()
    val resumeProfileState by viewModel.resumeProfile.collectAsStateWithLifecycle()
    val isApplyingEverywhere by viewModel.isApplyingEverywhere.collectAsStateWithLifecycle()
    val progressText by viewModel.oneTapProgressText.collectAsStateWithLifecycle()
    val appliedCount by viewModel.oneTapAppliedCount.collectAsStateWithLifecycle()
    val totalCount by viewModel.oneTapTotalCount.collectAsStateWithLifecycle()
    val logs by viewModel.oneTapLogs.collectAsStateWithLifecycle()
    val userPoints by viewModel.userPoints.collectAsStateWithLifecycle()
    val yeonoBlueprint by viewModel.yeonoBlueprint.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val resume = resumeProfileState ?: ResumeProfile(
        fullName = "Alex Student",
        email = "alex.student@university.edu",
        phone = "+1 (555) 019-2834",
        collegeName = "Grand Tech University",
        major = "Computer Science & Engineering",
        degree = "B.S. Computer Science",
        gpa = "3.85",
        graduationDate = "May 2027",
        skills = "Kotlin, Jetpack Compose, Android SDK, Java, Python, SQL, REST APIs"
    )

    // Unapplied listings
    val unappliedJobs = remember(jobs, applications) {
        jobs.filter { job -> applications.none { it.jobId == job.id } }
    }

    // Detail modal for viewing completed/tailored dossier
    var selectedViewDossierJobId by remember { mutableStateOf<Int?>(null) }
    val dossierJob = remember(selectedViewDossierJobId, jobs) {
        jobs.find { it.id == selectedViewDossierJobId }
    }
    val dossierApplication = remember(selectedViewDossierJobId, applications) {
        applications.find { it.jobId == selectedViewDossierJobId }
    }

    val alreadyApplied = remember(jobs, applications) {
        applications.filter { app -> jobs.any { it.id == app.jobId } }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("one_tap_apply_screen")
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
    ) {
        // --- 1. Yeono Agent Intro Character Banner ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("one_tap_intro_banner"),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🤖",
                                    fontSize = 24.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Yeono AI Agent",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "AUTONOMOUS",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                Text(
                                    text = "Your Hands-free Recruitment Automator",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        
                        // Badge points
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "🏆 $userPoints pts",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Hello! I am Yeono, your digital recruitment operative. Dictate my core mission target coordinates in the directive box below. I will search the placement boards, inspect job descriptions, craft bespoke tailored dossier forms, draft ideal responses to screener questions, and submit applications fully autonomously on your behalf!",
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // --- 2. Mission Target Directive Controller Card ---
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.GpsFixed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Set Yeono's Job Directive 좌표",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isApplyingEverywhere) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFEAB308).copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (isApplyingEverywhere) "HUNTING" else "READY",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isApplyingEverywhere) Color(0xFF047857) else Color(0xFFB45309)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mission prompt instructions
                    OutlinedTextField(
                        value = yeonoBlueprint,
                        onValueChange = { viewModel.updateYeonoBlueprint(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("yeono_directive_input"),
                        label = { Text("What positions should Yeono hunt for?") },
                        placeholder = { Text("e.g. Software, React, Remote, Graduate Intern...") },
                        maxLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isApplyingEverywhere,
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions.Default,
                        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Refine Directives (Optional Directives):",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "Software Graduate",
                            "Remote Android Intern",
                            "React Developer",
                            "Python AI Systems",
                            "SQL Data Analyst"
                        ).forEach { directive ->
                            val isSelected = yeonoBlueprint == directive
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    if (!isApplyingEverywhere) {
                                        viewModel.updateYeonoBlueprint(directive)
                                    }
                                },
                                label = { Text(directive, fontSize = 10.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Launch switch buttons
                    Button(
                        onClick = {
                            viewModel.executeYeonoAutonomousAgent(yeonoBlueprint, resume)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("yeono_launch_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isApplyingEverywhere) Color.Gray else Color(0xFF6366F1)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        enabled = !isApplyingEverywhere
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartButton,
                            contentDescription = "Launch Agent"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isApplyingEverywhere) "Yeono Is Autonomously Operating..." else "Authorize Yeono Autonomous Hunt",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // --- 3. Yeono Real-time Console Logs & Live Status ---
        if (isApplyingEverywhere || logs.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF090D16)), // dark space cyber theme
                    border = BorderStroke(1.2.dp, Color(0xFF1E293B)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (isApplyingEverywhere) Color(0xFF10B981) else Color.Gray)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isApplyingEverywhere) "Yeono Operative Console: ONLINE" else "Yeono Mission Standby",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            
                            if (isApplyingEverywhere) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = Color(0xFF8B5CF6)
                                )
                            } else {
                                IconButton(
                                    onClick = { viewModel.clearOneTapProgress() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear logs",
                                        tint = Color.LightGray,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Text progress bar
                        if (totalCount > 0) {
                            val ratio = appliedCount.toFloat() / totalCount
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color(0xFF8B5CF6),
                                trackColor = Color(0xFF1E293B)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = progressText,
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                                Text(
                                    text = "$appliedCount / $totalCount matched",
                                    fontSize = 11.sp,
                                    color = Color(0xFF8B5CF6),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Terminal diagnostics log
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .background(Color(0xFF03060B), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFF121B2E), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(logs.reversed()) { log ->
                                    Text(
                                        text = "> $log",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.5.sp,
                                        color = if (log.contains("✅") || log.contains("✨") || log.contains("Match found")) Color(0xFF34D399)
                                                else if (log.contains("Aborted") || log.contains("❌")) Color(0xFFF87171)
                                                else if (log.contains("Locked") || log.contains("Activated")) Color(0xFF818CF8)
                                                else Color(0xFF94A3B8),
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 4. Yeono's Scouted Targets Header Section ---
        item {
            Column {
                Text(
                    text = "Yeono's Scouted Placement Boards",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "${unappliedJobs.size} prospective vacancies detected on the global radar",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
        }

        // Empty state if no positions found
        if (unappliedJobs.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.OfflinePin,
                            contentDescription = "Inbox zero",
                            tint = Color.Gray,
                            modifier = Modifier.size(42.dp)
                        )
                        Text(
                            text = "Absolute Radar Zero!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Yeono has processed every active vacancy on the placement board. Monitor progress statuses inside the Applications tab.",
                            fontSize = 11.sp,
                            color = Color.DarkGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // Unapplied matching prospective list
            items(unappliedJobs) { job ->
                val keywords = yeonoBlueprint.lowercase().split(",", " ", ";").map { it.trim() }.filter { it.length > 2 }
                val titleDesc = "${job.title} ${job.company} ${job.description} ${job.requirements} ${job.category}".lowercase()
                val isDirectiveMatched = keywords.isEmpty() || keywords.any { titleDesc.contains(it) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            BorderStroke(
                                1.dp,
                                if (isDirectiveMatched) Color(0xFF818CF8).copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.12f)
                            ),
                            RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDirectiveMatched) Color(0xFF818CF8).copy(alpha = 0.04f)
                                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isDirectiveMatched) Color(0xFFE0E7FF) else Color(0xFFF1F5F9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDirectiveMatched) Icons.Default.GpsFixed else Icons.Default.Timeline,
                                    contentDescription = null,
                                    tint = if (isDirectiveMatched) Color(0xFF4F46E5) else Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = job.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E3A8A)
                                    )
                                    if (isDirectiveMatched && yeonoBlueprint.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF34D399).copy(alpha = 0.15f))
                                                .padding(horizontal = 5.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "MATCH",
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF065F46)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${job.company} • ${job.location}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Badge(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                                        Text(job.jobType, fontSize = 9.sp)
                                    }
                                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                        Text(job.salaryRange, fontSize = 9.sp, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Yeono Ready",
                            tint = if (isDirectiveMatched) Color(0xFF8B5CF6) else Color.Gray.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // --- 5. Yeono's Completed Missions Archive ---
        if (alreadyApplied.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Yeono's Archive Registry",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Historical review transcripts compiled and automatically submitted",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }

            items(alreadyApplied) { app ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedViewDossierJobId = app.jobId }
                        .border(
                            BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.25f)),
                            RoundedCornerShape(16.dp)
                        ),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TaskAlt,
                                    contentDescription = "Applied",
                                    tint = Color(0xFF047857),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column {
                                Text(
                                    text = app.jobTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${app.companyName} • Status: ${app.status}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Button(
                            onClick = { selectedViewDossierJobId = app.jobId },
                            modifier = Modifier.height(30.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Text("Review Details", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // --- 6. Dialog for reviewing AI customized application dossier ---
    if (selectedViewDossierJobId != null && dossierApplication != null && dossierJob != null) {
        Dialog(onDismissRequest = { selectedViewDossierJobId = null }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "AI Applied Dossier Transcript",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${dossierJob.title} at ${dossierJob.company}",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                        IconButton(onClick = { selectedViewDossierJobId = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close detailed view")
                        }
                    }

                    HorizontalDivider()

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                "Below is the tailored info, adapted resume, and questions answers compiled and submitted autonomously by Yeono:",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        // Prefilled details preview
                        item {
                            DossierItemBlock(
                                title = "📋 Processed Application Fields",
                                content = """
                                    FullName: ${resume.fullName}
                                    Contact: ${resume.email} | ${resume.phone}
                                    College: ${resume.collegeName}
                                    Education: ${resume.major} (${resume.degree} | GPA: ${resume.gpa})
                                    Website Profiles: Github: ${resume.github} / Linkedin: ${resume.linkedin}
                                    Custom inputs: Auto-synchronized with core applicant details.
                                """.trimIndent(),
                                isCode = true
                            )
                        }

                        // Tailored Resume summary block
                        item {
                            val resumeText = if (dossierApplication.tailoredResume.isNotBlank()) {
                                dossierApplication.tailoredResume
                            } else {
                                "Preparing customized bullet alignment..."
                            }

                            DossierItemBlock(
                                title = "🎯 AI Adapted Resume & Screening Answers (Gemini)",
                                content = resumeText,
                                isCode = false
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { selectedViewDossierJobId = null },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Done Reviewing")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.Gray,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = value,
            fontSize = 11.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(max = 200.dp)
        )
    }
}

@Composable
fun DossierItemBlock(title: String, content: String, isCode: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = content,
                fontSize = 11.sp,
                fontFamily = if (isCode) FontFamily.Monospace else FontFamily.Default,
                lineHeight = 16.sp,
                color = Color.DarkGray
            )
        }
    }
}
