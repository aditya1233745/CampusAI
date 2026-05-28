package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.JobApplication
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApplicationsScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val applications by viewModel.allApplications.collectAsStateWithLifecycle()
    val interviewContent by viewModel.interviewPrep.collectAsStateWithLifecycle()
    val resumeProfile by viewModel.resumeProfile.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var selectedApplicationForPitch by remember { mutableStateOf<JobApplication?>(null) }
    var selectedApplicationForPrep by remember { mutableStateOf<JobApplication?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Simple banner
        Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            shape = RoundedCornerShape(0.dp, 0.dp, 28.dp, 28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.AssignmentTurnedIn, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Application Tracker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Track status and review interview custom pitches.", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }

        if (applications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Icon(
                        Icons.Outlined.SendAndArchive, contentDescription = null,
                        modifier = Modifier.size(56.dp), tint = Color.LightGray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No Applications Sent yet.", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    Text(
                        "Browse jobs and internships categories and try applying directly or using our AI resume tailorship features!",
                        fontSize = 13.sp, color = Color.Gray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
            ) {
                items(applications) { app ->
                    var isStatusMenuExpanded by remember { mutableStateOf(false) }
                    val df = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    val formattedDate = df.format(Date(app.appliedDate))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Header: title, company, delete
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(app.jobTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text(app.companyName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                    Text("Applied on: $formattedDate", fontSize = 11.sp, color = Color.Gray)
                                }
                                
                                IconButton(onClick = {
                                    viewModel.deleteApplication(app.id)
                                    Toast.makeText(context, "Removed tracking entry.", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove entry", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            // Interactive Status Dropdown row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("Status: ", fontSize = 13.sp, color = Color.Gray)
                                    
                                    Box {
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .clickable { isStatusMenuExpanded = true }
                                                .background(
                                                    when (app.status.lowercase()) {
                                                        "applied" -> Color(0xFFF1F5F9)
                                                        "under review" -> Color(0xFFFEF3C7)
                                                        "interviewing" -> Color(0xFFE0F2FE)
                                                        "offer" -> Color(0xFFD1FAE5)
                                                        else -> Color(0xFFFEE2E2)
                                                    }
                                                )
                                                .padding(horizontal = 10.dp, vertical = 4.dp),
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = app.status,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when (app.status.lowercase()) {
                                                        "applied" -> Color.DarkGray
                                                        "under review" -> Color(0xFFD97706)
                                                        "interviewing" -> Color(0xFF0369A1)
                                                        "offer" -> Color(0xFF047857)
                                                        else -> Color(0xFFB91C1C)
                                                    }
                                                )
                                                Icon(
                                                    Icons.Default.ArrowDropDown, contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                    tint = Color.DarkGray
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = isStatusMenuExpanded,
                                            onDismissRequest = { isStatusMenuExpanded = false }
                                        ) {
                                            listOf("Applied", "Under Review", "Interviewing", "Offer", "Rejected").forEach { status ->
                                                DropdownMenuItem(
                                                    text = { Text(status) },
                                                    onClick = {
                                                        viewModel.updateApplicationStatus(app, status)
                                                        isStatusMenuExpanded = false
                                                        Toast.makeText(context, "Status updated to $status!", Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }

                                // Action buttons row: AI Tailored Pitch Report + Mock Interview Prep Coach
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (app.tailoredResume.isNotBlank()) {
                                        Button(
                                            onClick = { selectedApplicationForPitch = app },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(28.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("AI Pitch", fontSize = 11.sp)
                                        }
                                    }
                                    
                                    Button(
                                        onClick = { selectedApplicationForPrep = app },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    ) {
                                        Icon(Icons.Default.QuestionAnswer, contentDescription = null, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Interview Prep", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- AI tailored resume and pitch dialog ---
    if (selectedApplicationForPitch != null) {
        Dialog(onDismissRequest = { selectedApplicationForPitch = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f)
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Interview Prep Pitch", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Job: ${selectedApplicationForPitch?.jobTitle} at ${selectedApplicationForPitch?.companyName}",
                                fontSize = 11.sp, color = Color.Gray
                            )
                        }
                        IconButton(onClick = { selectedApplicationForPitch = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 10.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = selectedApplicationForPitch?.tailoredResume ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { selectedApplicationForPitch = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close Report")
                    }
                }
            }
        }
    }

    // --- AI Interview Prep Coach Dialog ---
    if (selectedApplicationForPrep != null) {
        val app = selectedApplicationForPrep!!
        Dialog(onDismissRequest = { 
            selectedApplicationForPrep = null
            viewModel.clearInterviewPrep()
        }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Interview Prep Coach", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Position: ${app.jobTitle} at ${app.companyName}", fontSize = 11.sp, color = Color.Gray)
                        }
                        IconButton(onClick = { 
                            selectedApplicationForPrep = null 
                            viewModel.clearInterviewPrep()
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                    
                    Divider(modifier = Modifier.padding(vertical = 10.dp))
                    
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (interviewContent == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Ready to practice?", fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        "AI will formulate 3-4 target interview questions styled using your resume profile and the expected role, alongside helpful model tips.",
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = {
                                            viewModel.generateInterviewPrep(app, resumeProfile ?: com.example.data.entities.ResumeProfile())
                                        }
                                    ) {
                                        Text("Generate Interview Setup")
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = interviewContent ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 20.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                    
                    if (interviewContent != null) {
                        Divider(modifier = Modifier.padding(vertical = 10.dp))
                        Button(
                            onClick = {
                                viewModel.generateInterviewPrep(app, resumeProfile ?: com.example.data.entities.ResumeProfile())
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Regenerate Questions")
                        }
                    }
                }
            }
        }
    }
}
