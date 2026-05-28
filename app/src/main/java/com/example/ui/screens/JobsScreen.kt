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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.JobPost
import com.example.data.entities.ResumeProfile
import com.example.ui.viewmodel.AiOpState
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val filteredJobs by viewModel.filteredJobs.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedJobType by viewModel.selectedJobType.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedJob by viewModel.selectedJob.collectAsStateWithLifecycle()
    val resumeProfile by viewModel.resumeProfile.collectAsStateWithLifecycle()
    val applications by viewModel.allApplications.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val outreachText by viewModel.recruiterOutreach.collectAsStateWithLifecycle()

    val context = LocalContext.current

    var showTailorReportDialog by remember { mutableStateOf(false) }
    var tailoredReportText by remember { mutableStateOf("") }

    val jobTypes = listOf("All", "Internship", "Co-op", "On-Campus", "Full-time")
    val categories = listOf("All", "Software Engineering", "Research", "Design", "Marketing")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Search and Filters Header
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            shape = RoundedCornerShape(0.dp, 0.dp, 28.dp, 28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    placeholder = { Text("Search title, skills, keywords...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_job_input"),
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Job Type tabs
                Text("Job Type", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(jobTypes) { type ->
                        val isSelected = selectedJobType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setJobTypeFilter(type) },
                            label = { Text(type) },
                            modifier = Modifier.testTag("filter_${type.lowercase()}_tab"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                // Category tabs
                Text("Field Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setCategoryFilter(cat) },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        )
                    }
                }
            }
        }

        // Active AI Processing Banner inside the column
        AnimatedVisibility(
            visible = aiState is AiOpState.Loading,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = (aiState as? AiOpState.Loading)?.message ?: "Searching matches...",
                        fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // Listings & Selection Detail Split Screen / Modal
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (filteredJobs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.WorkOutline, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No matching job posts found.", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                        Text("Try adjusting your keywords/filters.", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(4.dp)) }
                    items(filteredJobs) { job ->
                        val hasApplied = applications.any { it.jobId == job.id }

                        JobPostCard(
                            job = job,
                            hasApplied = hasApplied,
                            onClick = { viewModel.selectJob(job) },
                            onBookmarkToggle = { viewModel.toggleBookmark(job) }
                        )
                    }
                    item { Modifier.height(20.dp) }
                }
            }

            // Job Detail Sheets Modal if selected
            selectedJob?.let { job ->
                val hasApplied = applications.any { it.jobId == job.id }

                ModalDetailDrawer(
                    job = job,
                    hasApplied = hasApplied,
                    viewModel = viewModel,
                    resumeProfile = resumeProfile,
                    outreachText = outreachText,
                    onDismiss = { 
                        viewModel.selectJob(null)
                        viewModel.clearRecruiterOutreach()
                    },
                    onBookmarkToggle = { viewModel.toggleBookmark(job) },
                    onApplyBasic = {
                        viewModel.submitJobApplication(job, "Applied standard resume profile.")
                        Toast.makeText(context, "Applied successfully to ${job.title}!", Toast.LENGTH_SHORT).show()
                    },
                    onApplyTailor = {
                        val currentResume = resumeProfile ?: ResumeProfile()
                        viewModel.tailorResumeForSelectedJob(job, currentResume) { report ->
                            tailoredReportText = report
                            showTailorReportDialog = true
                        }
                    }
                )
            }
        }
    }

    // --- AI Tailor Matching Dialog ---
    if (showTailorReportDialog) {
        Dialog(onDismissRequest = { showTailorReportDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF10B981))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Resume Custom Match", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        IconButton(onClick = { showTailorReportDialog = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close")
                        }
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 10.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text("Optimized Pitch & Recommendations:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Text(
                            text = tailoredReportText,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showTailorReportDialog = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        
                        Button(
                            onClick = {
                                selectedJob?.let { job ->
                                    viewModel.applyWithTailoredResume(job, tailoredReportText)
                                    showTailorReportDialog = false
                                    viewModel.selectJob(null) // Close drawer
                                    Toast.makeText(context, "Applied with specialized custom resume highlights!", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("apply_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Submit Tailor Pitch", fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun JobPostCard(
    job: JobPost,
    hasApplied: Boolean,
    onClick: () -> Unit,
    onBookmarkToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // First Row: Title, Company, Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = job.company,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row {
                    if (hasApplied) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFE0F2FE))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text("Applied", color = Color(0xFF0369A1), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    
                    IconButton(
                        onClick = onBookmarkToggle,
                        modifier = Modifier.size(24.dp).testTag("bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (job.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (job.isBookmarked) Color(0xFFEAB308) else Color.Gray
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Details labels: Location, Salary, job type
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                Text(job.location, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.weight(1f))
                
                Icon(Icons.Outlined.MonetizationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                Text(job.salaryRange, fontSize = 12.sp, color = Color.Gray)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tags pills row
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Job Type Pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            when (job.jobType.lowercase()) {
                                "internship" -> Color(0xFFEFF6FF)
                                "co-op" -> Color(0xFFFAF5FF)
                                "on-campus" -> Color(0xFFF0FDF4)
                                else -> Color(0xFFFFF7ED)
                            }
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = job.jobType,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (job.jobType.lowercase()) {
                            "internship" -> Color(0xFF1D4ED8)
                            "co-op" -> Color(0xFF7E22CE)
                            "on-campus" -> Color(0xFF15803D)
                            else -> Color(0xFFC2410C)
                        }
                    )
                }

                // Category Pill
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = job.category,
                        fontSize = 11.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}

@Composable
fun ModalDetailDrawer(
    job: JobPost,
    hasApplied: Boolean,
    viewModel: MainViewModel,
    resumeProfile: ResumeProfile?,
    outreachText: String?,
    onDismiss: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onApplyBasic: () -> Unit,
    onApplyTailor: () -> Unit
) {
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Header details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Job details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onBookmarkToggle) {
                        Icon(
                            imageVector = if (job.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (job.isBookmarked) Color(0xFFEAB308) else Color.Gray
                        )
                    }
                }
                
                Divider()

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    // Job title & company
                    Text(job.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFF1E3A8A))
                    Text(job.company, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 2.dp))
                    
                    Spacer(modifier = Modifier.height(16.dp))

                    // Fact cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FactMiniCard(Icons.Outlined.Room, "Location", job.location, Modifier.weight(1f))
                        FactMiniCard(Icons.Outlined.Payments, "Stipend / Salary", job.salaryRange, Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FactMiniCard(Icons.Outlined.Badge, "Position", job.jobType, Modifier.weight(1f))
                        FactMiniCard(Icons.Outlined.BusinessCenter, "Department", job.category, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Job Description
                    Text("Role Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        job.description,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Requirements
                    Text("Who You Are & Candidate Requirements", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        job.requirements,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 20.sp,
                        color = Color.DarkGray
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // AI Recruiter Connection card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Chat, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text("Recruiter Outreach Strategist", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Generate a customized LinkedIn introductory message to send to ${job.company}'s hiring coordinators based on your resume.",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            if (outreachText == null) {
                                Button(
                                    onClick = { 
                                        viewModel.generateRecruiterOutreach(job, resumeProfile ?: ResumeProfile()) 
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Draft Connection Message", fontSize = 12.sp)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(12.dp)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                ) {
                                    Column {
                                        Text(
                                            outreachText ?: "",
                                            fontSize = 12.sp,
                                            lineHeight = 18.sp,
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                            color = Color.DarkGray
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
                                            val context = androidx.compose.ui.platform.LocalContext.current
                                            
                                            Button(
                                                onClick = {
                                                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(outreachText ?: ""))
                                                    Toast.makeText(context, "Copied outreach message!", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.weight(1f).height(32.dp),
                                                contentPadding = PaddingValues(0.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(12.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Copy message", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            
                                            OutlinedButton(
                                                onClick = { viewModel.clearRecruiterOutreach() },
                                                modifier = Modifier.weight(1f).height(32.dp),
                                                contentPadding = PaddingValues(0.dp),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Text("Reset text", fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.08f)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Text("ScamShield Security Scan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Analyze this vacancy's parameters (e.g. sender address: ${job.contactEmail}) for clone domains, payment demands, or offline security fee traps.",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            var showJobScanResult by remember { mutableStateOf(false) }
                            val scanVerdict by viewModel.scamVerdict.collectAsStateWithLifecycle()
                            val scanScore by viewModel.scamScore.collectAsStateWithLifecycle()
                            val scanReport by viewModel.scamReport.collectAsStateWithLifecycle()
                            val scanPrimaryFlag by viewModel.scamPrimaryFlag.collectAsStateWithLifecycle()

                            if (!showJobScanResult) {
                                Button(
                                    onClick = {
                                        viewModel.detectJobScam(
                                            jobTitle = job.title,
                                            companyName = job.company,
                                            contactEmail = job.contactEmail,
                                            jobDescription = "${job.description}\n${job.requirements}"
                                        )
                                        showJobScanResult = true
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Run Threat Analysis", fontSize = 12.sp)
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .padding(12.dp)
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "VERDICT: ${scanVerdict.uppercase()}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = when (scanVerdict.uppercase().trim()) {
                                                    "SAFE" -> Color(0xFF047857)
                                                    "SUSPICIOUS" -> Color(0xFFB45309)
                                                    else -> Color(0xFFB91C1C)
                                                }
                                            )
                                            Text(
                                                text = "Risk: $scanScore%",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color.DarkGray
                                            )
                                        }
                                        
                                        if (scanPrimaryFlag.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "Primary Flag: $scanPrimaryFlag",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Red
                                            )
                                        }
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        if (scanReport != null) {
                                            Text(
                                                text = scanReport ?: "",
                                                fontSize = 11.sp,
                                                lineHeight = 16.sp,
                                                color = Color.DarkGray
                                            )
                                        } else if (aiState is AiOpState.Loading) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                CircularProgressIndicator(modifier = Modifier.size(10.dp), strokeWidth = 1.5.dp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("AI evaluating posting details...", fontSize = 11.sp, color = Color.Gray)
                                            }
                                        }
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                showJobScanResult = false
                                                viewModel.clearScamReport()
                                            },
                                            modifier = Modifier.height(30.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Close Report", fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text("Contact recruiter: ${job.contactEmail}", fontSize = 11.sp, color = Color.Gray)
                }

                Divider()

                // Actions panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (hasApplied) {
                        Button(
                            onClick = { },
                            enabled = false,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Application Submitted already")
                        }
                    } else {
                        // Tailor match option
                        Button(
                            onClick = onApplyTailor,
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("tailor_resume_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tailor with AI", fontSize = 12.sp)
                        }

                        // Basic apply option
                        OutlinedButton(
                            onClick = {
                                onApplyBasic()
                                onDismiss()
                            },
                            modifier = Modifier.weight(0.8f)
                        ) {
                            Text("Easy Apply", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FactMiniCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
            Text(value, fontSize = 12.sp, color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}
