package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.AiOpState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val resumeProfile by viewModel.resumeProfile.collectAsStateWithLifecycle()
    val applications by viewModel.allApplications.collectAsStateWithLifecycle()
    val filteredJobs by viewModel.filteredJobs.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val homeAiAnswer by viewModel.homeAiAnswer.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    // 1. Calculate Resume completeness score
    val completenessScore = remember(resumeProfile) {
        val resume = resumeProfile ?: return@remember 0
        var score = 0
        if (resume.fullName.isNotBlank()) score += 15
        if (resume.email.isNotBlank() || resume.phone.isNotBlank()) score += 15
        if (resume.collegeName.isNotBlank() && resume.major.isNotBlank()) score += 20
        if (resume.summary.isNotBlank()) score += 15
        if (resume.skills.isNotBlank()) score += 15
        if (resume.workExperiences.isNotEmpty()) score += 10
        if (resume.projects.isNotEmpty()) score += 10
        score
    }

    // 2. Mock or real tips collection
    val careerTips = remember {
        listOf(
            "Use the STAR method (Situation, Task, Action, Result) when writing action bullet points.",
            "Tailor your resume skills keywords specifically matching each internship listing you apply for.",
            "Always direct-message recruiters or coordinators on LinkedIn after submitting your application.",
            "Quantify your accomplishments—use specific metrics, dollar figures, or percentages.",
            "Academic homework and group projects are 100% valid work experiences for modern resumes!"
        )
    }
    var currentTipIdx by remember { mutableStateOf(0) }
    var activeSubTab by remember { mutableStateOf(0) } // 0: Command Hub, 1: Placement Tracker, 2: AI Project Builder, 3: AI Scam Detector

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Personalized Header Card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hello, ${currentUser?.fullName ?: "Future Leader"}!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Your portfolio, college placements & projects are active.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        val headerIcon = when (activeSubTab) {
                            1 -> Icons.Default.Campaign
                            2 -> Icons.Default.AutoAwesome
                            3 -> Icons.Default.Shield
                            4 -> Icons.Default.Celebration
                            5 -> Icons.Default.Compare
                            6 -> Icons.Default.FlashOn
                            7 -> Icons.Default.RocketLaunch
                            8 -> Icons.Default.Upgrade
                            9 -> Icons.Default.Public
                            10 -> Icons.Default.Android
                            else -> Icons.Default.RocketLaunch
                        }
                        Icon(
                            imageVector = headerIcon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // --- Sliding ScrollableTabRow ---
        ScrollableTabRow(
            selectedTabIndex = activeSubTab,
            containerColor = Color.Transparent,
            edgePadding = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_segmented_tabs")
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Hub Dashboard", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Dashboard, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("Placements", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { activeSubTab = 2 },
                text = { Text("AI Projects", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 3,
                onClick = { activeSubTab = 3 },
                text = { Text("AI Scam Shield", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 4,
                onClick = { activeSubTab = 4 },
                text = { Text("Challenges", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Celebration, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 5,
                onClick = { activeSubTab = 5 },
                text = { Text("AI Reality Check", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Compare, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 6,
                onClick = { activeSubTab = 6 },
                text = { Text("Resume Battle", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.FlashOn, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 7,
                onClick = { activeSubTab = 7 },
                text = { Text("Dream Company", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.RocketLaunch, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 8,
                onClick = { activeSubTab = 8 },
                text = { Text("AI Enhancer", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Upgrade, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 9,
                onClick = { activeSubTab = 9 },
                text = { Text("AI Brand", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Public, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
            Tab(
                selected = activeSubTab == 10,
                onClick = { activeSubTab = 10 },
                text = { Text("Yeono Agent", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Android, contentDescription = null, modifier = Modifier.size(15.dp)) }
            )
        }

        // --- SUB CONTENT ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeSubTab) {
                0 -> {
                    // Original Bento & Coach Dashboard
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

        // --- Interactive Bento Grid Analytics Summary ---
        Text(
            text = "Your Career Command Hub",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 1: Resume Completeness
            HomeDashboardBentoCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.Analytics,
                title = "Resume Score",
                valueText = "$completenessScore%",
                subtext = "Audits & stats",
                actionLabel = "Build Resume",
                onClick = { onNavigateToTab(1) }, // switches to Tab 1 (AI Resume)
                iconTint = when {
                    completenessScore < 50 -> Color(0xFFEF4444)
                    completenessScore < 80 -> Color(0xFFF59E0B)
                    else -> Color(0xFF10B981)
                }
            )

            // Card 2: Target Matching Jobs
            val matchingJobsCount = remember(filteredJobs, currentUser) {
                filteredJobs.size
            }
            HomeDashboardBentoCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.WorkOutline,
                title = "Matches For You",
                valueText = "$matchingJobsCount Active",
                subtext = "${currentUser?.major ?: "Your Major"}",
                actionLabel = "Explore Board",
                onClick = { onNavigateToTab(2) }, // switches to Tab 2 (Job Board)
                iconTint = MaterialTheme.colorScheme.primary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card 3: Tracking Applications count
            val totalApps = applications.size
            val interviewAppsCount = applications.count { it.status.equals("Interview Info", ignoreCase = true) || it.status.equals("Interviewing", ignoreCase = true) }
            
            HomeDashboardBentoCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.AssignmentTurnedIn,
                title = "Applications",
                valueText = "$totalApps total",
                subtext = "$interviewAppsCount Interviewing",
                actionLabel = "Track Status",
                onClick = { onNavigateToTab(3) }, // switches to Tab 3 (Applications)
                iconTint = MaterialTheme.colorScheme.secondary
            )

            // Card 4: Quick tips summary
            HomeDashboardBentoCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.TipsAndUpdates,
                title = "AI Career Wisdom",
                valueText = "Pro Tip",
                subtext = careerTips[currentTipIdx],
                actionLabel = "Next Tip",
                onClick = {
                    currentTipIdx = (currentTipIdx + 1) % careerTips.size
                },
                iconTint = Color(0xFFEAB308),
                denseSubtext = true
            )
        }

        // --- YEONO AUTONOMOUS AI AGENT BANNER ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { activeSubTab = 10 }
                .border(
                    androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF6366F1).copy(alpha = 0.35f)),
                    RoundedCornerShape(22.dp)
                ),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF6366F1).copy(alpha = 0.08f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🤖",
                        fontSize = 22.sp
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🤖 Meet Yeono: Your Autonomous Job Agent",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF4F46E5)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Delegate job hunting and applications to Yeono. Yeono will search, tailor dossiers, answer screening prompts, and submit files autonomously!",
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        lineHeight = 15.sp
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // --- COMPETE IN RESUME BATTLE SECTOR ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { activeSubTab = 6 }
                .border(
                    androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    RoundedCornerShape(22.dp)
                ),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🏆 Resume Battle Arena",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Compare anonymous student profiles to see who gets shortlisted. Vote on matchups, view consensus and consult industry recruiter AI panel justifications!",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // --- DREAM COMPANY PREPARATION HUB SECTOR ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { activeSubTab = 7 }
                .border(
                    androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                    RoundedCornerShape(22.dp)
                ),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.RocketLaunch,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🚀 Dream Company Prep Hub",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Personalize expert interview syllabus models! Optimize past technical questions, coding roadmaps, expected rounds guides, and custom HR filters for Google, Microsoft, Amazon, TCS and Infosys.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // --- AI PROJECT ENHANCER HUB SECTOR ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { activeSubTab = 8 }
                .border(
                    androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f)),
                    RoundedCornerShape(22.dp)
                ),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.tertiary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Upgrade,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🚀 AI Project Enhancer",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Elevate basic apps with advanced interactive concepts! Expand average projects with detailed scalability systems, Monetization designs, and production Docker/K8s Kubernetes DevOps configurations.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // --- AI BRAND BUILDER SECTOR ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { activeSubTab = 9 }
                .border(
                    androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    RoundedCornerShape(22.dp)
                ),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "📢 AI Brand Builder",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Accelerate your developer reach! Maximize digital footprint with customized high-reach LinkedIn articles, structured viral Twitter threads, technical blogs, and profile strategies.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 15.sp
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // --- AI Career Copilot Interactive Consultant ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "AI Career Consultant",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Consult the Copilot for rapid industry recommendations",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                var coachQuestion by remember { mutableStateOf("") }

                OutlinedTextField(
                    value = coachQuestion,
                    onValueChange = { coachQuestion = it },
                    placeholder = { Text("Ask: 'What makes a resume stand out?' or 'How do I negotiate interns pay?'", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_coach_input"),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    maxLines = 3,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Answer view
                if (homeAiAnswer != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(14.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "COPILOT RECIPE",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(homeAiAnswer ?: ""))
                                            Toast.makeText(context, "Copied coach guidance!", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Response", modifier = Modifier.size(13.dp))
                                    }
                                    IconButton(
                                        onClick = { viewModel.clearCareerCoachAnswer() },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear Response", modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                homeAiAnswer ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.DarkGray,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick Action Suggestions
                    Button(
                        onClick = {
                            if (coachQuestion.isBlank()) {
                                Toast.makeText(context, "Please write a question or click a suggestion below.", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            viewModel.askCareerCoach(coachQuestion)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_consult_submit_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        enabled = aiState == AiOpState.Idle
                    ) {
                        if (aiState is AiOpState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = MaterialTheme.colorScheme.onSecondary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Consult AI", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (homeAiAnswer != null || coachQuestion.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                coachQuestion = ""
                                viewModel.clearCareerCoachAnswer()
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset", fontSize = 13.sp)
                        }
                    }
                }

                if (homeAiAnswer == null && aiState == AiOpState.Idle) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Suggestions:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val suggestion1 = "What are SDE resume non-negotiables?"
                        val suggestion2 = "Cold outreach email structure guide"
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .clickable {
                                    coachQuestion = suggestion1
                                    viewModel.askCareerCoach(suggestion1)
                                }
                                .padding(8.dp)
                        ) {
                            Text(suggestion1, fontSize = 10.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium, maxLines = 2, textAlign = TextAlign.Center)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .clickable {
                                    coachQuestion = suggestion2
                                    viewModel.askCareerCoach(suggestion2)
                                }
                                .padding(8.dp)
                        ) {
                            Text(suggestion2, fontSize = 10.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium, maxLines = 2, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // --- Account & Profiles Operations ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Sync & Profile Details",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = currentUser?.fullName ?: "Guest User",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${currentUser?.email ?: "demouser@university.edu"} • ${currentUser?.college ?: "State Tech College"}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    Button(
                        onClick = { viewModel.logout() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Log Out", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
                    }
                }
                1 -> {
                    PlacementTrackerScreen(viewModel = viewModel)
                }
                2 -> {
                    ProjectBuilderScreen(viewModel = viewModel)
                }
                3 -> {
                    JobScamDetectorScreen(viewModel = viewModel)
                }
                4 -> {
                    DailyChallengesScreen(viewModel = viewModel)
                }
                5 -> {
                    PlacementRealityCheckerScreen(viewModel = viewModel)
                }
                6 -> {
                    ResumeBattleScreen(viewModel = viewModel)
                }
                7 -> {
                    DreamCompanyPrepScreen(viewModel = viewModel)
                }
                8 -> {
                    AIProjectEnhancerScreen(viewModel = viewModel)
                }
                9 -> {
                    AIBrandBuilderScreen(viewModel = viewModel)
                }
                10 -> {
                    OneTapApplyScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun HomeDashboardBentoCard(
    icon: ImageVector,
    title: String,
    valueText: String,
    subtext: String,
    actionLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    denseSubtext: Boolean = false
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(iconTint.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = valueText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtext,
                    fontSize = if (denseSubtext) 9.sp else 11.sp,
                    color = Color.DarkGray,
                    lineHeight = if (denseSubtext) 12.sp else 15.sp,
                    maxLines = 3,
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = actionLabel,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
