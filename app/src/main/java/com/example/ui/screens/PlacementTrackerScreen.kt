package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.PlacementDrive
import com.example.ui.viewmodel.MainViewModel

@Composable
fun PlacementTrackerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val placementDrives by viewModel.placementDrives.collectAsStateWithLifecycle()
    val resumeProfile by viewModel.resumeProfile.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showAddDriveDialog by remember { mutableStateOf(false) }
    var selectedDriveForDetails by remember { mutableStateOf<PlacementDrive?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    // Parse the student's profile CGPA and Major for auto matching
    val studentCGPA = remember(resumeProfile) {
        val gpaText = resumeProfile?.gpa ?: ""
        gpaText.toDoubleOrNull() ?: -1.0
    }
    val studentMajor = remember(resumeProfile) {
        resumeProfile?.major ?: ""
    }

    val filteredDrives = remember(placementDrives, searchQuery) {
        if (searchQuery.isBlank()) {
            placementDrives
        } else {
            placementDrives.filter {
                it.companyName.contains(searchQuery, ignoreCase = true) ||
                        it.roleName.contains(searchQuery, ignoreCase = true) ||
                        it.eligibilityStreams.any { stm -> stm.contains(searchQuery, ignoreCase = true) }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.05f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // --- TOP HEADER INFO SHIELD ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto Eligibility Checker",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        if (studentCGPA >= 0.0 && studentMajor.isNotBlank()) {
                            Text(
                                text = "Evaluating as: $studentMajor Major • CGPA $studentCGPA",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = "Add your major & GPA in the 'AI Resume' tab to test placement qualification status automatically!",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }

            // --- FILTERS & SEARCH ROW ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search company or technology...", fontSize = 13.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("placement_drive_search"),
                    shape = RoundedCornerShape(14.dp),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Add Custom Drive Button
                Button(
                    onClick = { showAddDriveDialog = true },
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("add_custom_drive_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Drive", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Upcoming Campus Drives (${filteredDrives.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            // --- DRIVES LIST ---
            if (filteredDrives.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.WorkOff,
                            contentDescription = null,
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "No campus placement drives found matches.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filteredDrives, key = { it.id }) { drive ->
                        // Evaluate auto eligibility logic
                        val matchesMajor = remember(studentMajor, drive.eligibilityStreams) {
                            studentMajor.isBlank() || drive.eligibilityStreams.any { stm ->
                                stm.contains(studentMajor, ignoreCase = true) || studentMajor.contains(stm, ignoreCase = true)
                            }
                        }
                        val passesCGPA = remember(studentCGPA, drive.cgpaCutoff) {
                            studentCGPA < 0.0 || studentCGPA >= drive.cgpaCutoff
                        }
                        val isEligible = matchesMajor && passesCGPA

                        PlacementDriveRowCard(
                            drive = drive,
                            isStudentEligible = isEligible,
                            studentMajor = studentMajor,
                            studentCgpa = studentCGPA,
                            onStatusChange = { newStatus ->
                                viewModel.updateDriveRegistration(drive.id, newStatus)
                                Toast.makeText(context, "Status set to $newStatus for ${drive.companyName}!", Toast.LENGTH_SHORT).show()
                            },
                            onExploreDetails = {
                                selectedDriveForDetails = drive
                            }
                        )
                    }
                }
            }
        }
    }

    // Expand details modal dialog
    if (selectedDriveForDetails != null) {
        val drive = selectedDriveForDetails!!
        AlertDialog(
            onDismissRequest = { selectedDriveForDetails = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(drive.logoResource, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column {
                        Text(drive.companyName, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text(drive.roleName, fontSize = 12.sp, color = Color.Gray)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // CGPA & Stream Block
                    Column {
                        Text("Core Eligibility Criteria", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• CGPA Cutoff: ${drive.cgpaCutoff}", fontSize = 13.sp)
                        Text("• Eligible Majors: ${drive.eligibilityStreams.joinToString(", ")}", fontSize = 13.sp, lineHeight = 16.sp)
                        Text("• Drive Target Date: ${drive.drivesDate}", fontSize = 13.sp)
                    }

                    Divider()

                    // Interview Rounds Outline
                    Column {
                        Text("Selection Interview Rounds", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        drive.interviewRounds.forEachIndexed { index, round ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("${index + 1}.", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(round, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 16.sp)
                            }
                        }
                    }

                    Divider()

                    // Student Experiences Outline
                    Column {
                        Text("Previous Interview Experiences (Tips)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10B981))
                        Spacer(modifier = Modifier.height(4.dp))
                        drive.previousExperiences.forEach { exp ->
                            Row(
                                modifier = Modifier.padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.TipsAndUpdates, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                Text(exp, fontSize = 13.sp, color = Color.DarkGray, lineHeight = 17.sp)
                            }
                        }
                    }

                    if (drive.registrationLink.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(10.dp)
                        ) {
                            Text(
                                "Official Registration Portal:\n${drive.registrationLink}",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedDriveForDetails = null }) {
                    Text("Close Details")
                }
            }
        )
    }

    // Add custom drive dialogue
    if (showAddDriveDialog) {
        var newCompany by remember { mutableStateOf("") }
        var newRole by remember { mutableStateOf("") }
        var newCutoffStr by remember { mutableStateOf("") }
        var newStreamsStr by remember { mutableStateOf("") }
        var newRoundsStr by remember { mutableStateOf("") }
        var newDateStr by remember { mutableStateOf("") }
        var newTipsStr by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDriveDialog = false },
            title = { Text("Log Campus Placement Drive", fontWeight = FontWeight.ExtraBold) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newCompany,
                        onValueChange = { newCompany = it },
                        label = { Text("Company Name") },
                        placeholder = { Text("e.g. Amazon") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("add_drive_company")
                    )

                    OutlinedTextField(
                        value = newRole,
                        onValueChange = { newRole = it },
                        label = { Text("Role Name") },
                        placeholder = { Text("e.g. Graduate Tech Intern") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newCutoffStr,
                            onValueChange = { newCutoffStr = it },
                            label = { Text("CGPA Cutoff") },
                            placeholder = { Text("e.g. 7.5") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = newDateStr,
                            onValueChange = { newDateStr = it },
                            label = { Text("Drive Date") },
                            placeholder = { Text("e.g. Nov 14") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = newStreamsStr,
                        onValueChange = { newStreamsStr = it },
                        label = { Text("Eligible Streams (comma separated)") },
                        placeholder = { Text("CS, IT, ECE") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newRoundsStr,
                        onValueChange = { newRoundsStr = it },
                        label = { Text("Interview Rounds Details (newline or comma)") },
                        placeholder = { Text("Coding Round, Tech Round, HR Round") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newTipsStr,
                        onValueChange = { newTipsStr = it },
                        label = { Text("Previous Student Experiences & Tips") },
                        placeholder = { Text("Prepare tree algorithms and review DBMS joins.") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cutoffDouble = newCutoffStr.toDoubleOrNull() ?: 0.0
                        if (newCompany.isBlank() || newRole.isBlank()) {
                            Toast.makeText(context, "Company and Role are mandatory.", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        
                        val streamsList = newStreamsStr.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                        val roundsList = newRoundsStr.split(Regex("[\n,]")).map { it.trim() }.filter { it.isNotEmpty() }
                        val tipsList = newTipsStr.split(Regex("[\n;]")).map { it.trim() }.filter { it.isNotEmpty() }
                        
                        viewModel.addCustomDrive(
                            companyName = newCompany,
                            roleName = newRole,
                            cutoff = cutoffDouble,
                            streams = streamsList.ifEmpty { listOf("All Engineering Streams") },
                            rounds = roundsList.ifEmpty { listOf("Online Coding", "Technical Panel Interview", "HR Manager Match") },
                            date = newDateStr.ifBlank { "TBD" },
                            previousExps = tipsList.ifEmpty { listOf("Revise core fundamentals of OOPs and resume projects.") }
                        )
                        showAddDriveDialog = false
                        Toast.makeText(context, "Successfully tracked your custom placement drive!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Add placement drive")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDriveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun PlacementDriveRowCard(
    drive: PlacementDrive,
    isStudentEligible: Boolean,
    studentMajor: String,
    studentCgpa: Double,
    onStatusChange: (String) -> Unit,
    onExploreDetails: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onExploreDetails() }
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Title & Status block
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = drive.logoResource,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Column {
                        Text(
                            text = drive.companyName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = drive.roleName,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Eligibility Shield Tag
                EligibilityBadge(isEligible = isStudentEligible)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Criteria metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("CGPA CUTOFF", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(
                        text = drive.cgpaCutoff.toString(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (studentCgpa in 0.0..<drive.cgpaCutoff) Color(0xFFEF4444) else Color.DarkGray
                    )
                }

                Column {
                    Text("DRIVE DATE", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(
                        text = drive.drivesDate,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }

                Column {
                    Text("ROUNDS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Text(
                        text = "${drive.interviewRounds.size} Stages",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.DarkGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Actions panel: status changer with a direct Register link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                var expandedStatusMenu by remember { mutableStateOf(false) }

                Box {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { expandedStatusMenu = true }
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        color = when (drive.status) {
                            "Registered" -> MaterialTheme.colorScheme.primaryContainer
                            "Preparing" -> Color(0xFFFEF3C7) // Golden container
                            "Selected" -> Color(0xFFD1FAE5) // Green container
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val icon = when (drive.status) {
                                "Registered" -> Icons.Default.CheckCircle
                                "Preparing" -> Icons.Default.PlayCircleOutline
                                "Selected" -> Icons.Default.EmojiEvents
                                else -> Icons.Default.RadioButtonUnchecked
                            }
                            val color = when (drive.status) {
                                "Registered" -> MaterialTheme.colorScheme.primary
                                "Preparing" -> Color(0xFFD97706)
                                "Selected" -> Color(0xFF059669)
                                else -> Color.DarkGray
                            }
                            Icon(icon, contentDescription = null, size = 12.dp, tint = color)
                            Text(drive.status, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = color)
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, modifier = Modifier.size(10.dp), tint = color)
                        }
                    }

                    DropdownMenu(
                        expanded = expandedStatusMenu,
                        onDismissRequest = { expandedStatusMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Eligible / Unregistered") },
                            onClick = {
                                onStatusChange("Eligible")
                                expandedStatusMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Registered & Enrolled") },
                            onClick = {
                                onStatusChange("Registered")
                                expandedStatusMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Preparing Coding") },
                            onClick = {
                                onStatusChange("Preparing")
                                expandedStatusMenu = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Selected • Earned Offer 🎉") },
                            onClick = {
                                onStatusChange("Selected")
                                expandedStatusMenu = false
                            }
                        )
                    }
                }

                TextButton(
                    onClick = onExploreDetails,
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text("Read Experiences", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
fun EligibilityBadge(isEligible: Boolean) {
    val containerColor = if (isEligible) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
    val contentColor = if (isEligible) Color(0xFF2E7D32) else Color(0xFFC62828)
    val label = if (isEligible) "Eligible" else "Under Cutoff"

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isEligible) Icons.Default.Check else Icons.Default.Info,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

@Composable
private fun Icon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    size: androidx.compose.ui.unit.Dp,
    tint: androidx.compose.ui.graphics.Color
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(size)
    )
}
