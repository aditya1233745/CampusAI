package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun JobScamDetectorScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val scamReport by viewModel.scamReport.collectAsStateWithLifecycle()
    val scamVerdict by viewModel.scamVerdict.collectAsStateWithLifecycle()
    val scamScore by viewModel.scamScore.collectAsStateWithLifecycle()
    val scamPrimaryFlag by viewModel.scamPrimaryFlag.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    // Input States
    var jobTitle by remember { mutableStateOf("") }
    var companyName by remember { mutableStateOf("") }
    var hrEmail by remember { mutableStateOf("") }
    var jobDescription by remember { mutableStateOf("") }

    // Tab for dual analysis: AI Scanner vs Risk Blueprint Check
    var activeSubMode by remember { mutableStateOf(0) } // 0: AI Threat Analyzer, 1: Self-Audit Checklist

    // Preset scam profiles for easy student interactions
    val scamPresets = listOf(
        ScamPreset(
            title = "Fake MNC Recruitment Alert",
            jobTitle = "Software Trainee Intern",
            company = "Tata Consultancy Services (TCS Ltd)",
            email = "placement-hr-tcs@gmail.com",
            desc = "Congratulations! You have been selected. To complete your identity security verification and dispatch your company laptop, please pay a registration deposit fee of Rs. 3,500 via UPI link. It is 100% refundable after 1 month.",
            badge = "Domain Scam & Fee Demand"
        ),
        ScamPreset(
            title = "Paid Security Training Trap",
            jobTitle = "Frontend Developer Intern",
            company = "Infolabs Solutions Private Limited",
            email = "hr-team@infolab-careers-india.in",
            desc = "We offer a 3-month stipend-less internship. However, to guarantee real-time project hosting and certification database costs, you must pay Rs. 4,500 upfront for the security boot-camp training material. No technical interview required.",
            badge = "Training Payment Trap"
        ),
        ScamPreset(
            title = "Data Entry WhatsApp Offer",
            jobTitle = "Casual Remote Data typist",
            company = "Apex Outsourcing Labs",
            email = "none_provided@whatsapp_only",
            desc = "WANTED Candidates for Virtual Data Captcha Typist! Earn Rs. 15,000 per week. Works on Android Mobile or PC. Just copy-paste text files. Direct daily payouts. Send Rs. 500 for typing program manual activation.",
            badge = "WhatsApp Cash Grab"
        )
    )

    // Manual risk checker checklist state
    var hasUpiRequest by remember { mutableStateOf(false) }
    var isFreeEmailDomain by remember { mutableStateOf(false) }
    var noFormalInterview by remember { mutableStateOf(false) }
    var demandsIdentityProofBeforeInterview by remember { mutableStateOf(false) }
    var isWhatsAppOnlyHR by remember { mutableStateOf(false) }

    val calculatedManualScore = remember(hasUpiRequest, isFreeEmailDomain, noFormalInterview, demandsIdentityProofBeforeInterview, isWhatsAppOnlyHR) {
        var score = 0
        if (hasUpiRequest) score += 35
        if (isFreeEmailDomain) score += 20
        if (noFormalInterview) score += 20
        if (demandsIdentityProofBeforeInterview) score += 10
        if (isWhatsAppOnlyHR) score += 15
        score
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Intro banner card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Shield Guard",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ScamShield AI Engine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "Indian graduates are prime targets of fake MNC placements and paid training traps. Use AI to inspect emails and secure your careers.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.DarkGray
                    )
                }
            }
        }

        // --- Dual Screen Navigation Segment ---
        TabRow(
            selectedTabIndex = activeSubMode,
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Tab(
                selected = activeSubMode == 0,
                onClick = { activeSubMode = 0 },
                text = { Text("AI Threat Scan", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
            Tab(
                selected = activeSubMode == 1,
                onClick = { activeSubMode = 1 },
                text = { Text("Anti-Scam Checklist", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Gavel, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }

        if (activeSubMode == 0) {
            // --- AI SCANNER MODE ---
            
            // Preset Pills section
            Text(
                text = "Load Suspicious Placements to Test:",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray,
                fontWeight = FontWeight.Bold
            )
            
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                scamPresets.forEach { preset ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                jobTitle = preset.jobTitle
                                companyName = preset.company
                                hrEmail = preset.email
                                jobDescription = preset.desc
                                Toast
                                    .makeText(context, "Scam template loaded!", Toast.LENGTH_SHORT)
                                    .show()
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = preset.badge,
                                    fontSize = 9.sp,
                                    color = Color.Gray
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Input Fields Form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Job Parameters for Assessment",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )

                    OutlinedTextField(
                        value = jobTitle,
                        onValueChange = { jobTitle = it },
                        label = { Text("Internship / Job Title") },
                        placeholder = { Text("e.g. Associate Trainee Coding Intern") },
                        modifier = Modifier.fillMaxWidth().testTag("scan_job_title"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.WorkOutline, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = companyName,
                        onValueChange = { companyName = it },
                        label = { Text("Company or Recruitment Agency Name") },
                        placeholder = { Text("e.g. Tata Consultancy / Zenith Hires") },
                        modifier = Modifier.fillMaxWidth().testTag("scan_company"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = hrEmail,
                        onValueChange = { hrEmail = it },
                        label = { Text("HR Sender Email Address") },
                        placeholder = { Text("e.g. info-tcs@gmail.com") },
                        modifier = Modifier.fillMaxWidth().testTag("scan_email"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) }
                    )

                    OutlinedTextField(
                        value = jobDescription,
                        onValueChange = { jobDescription = it },
                        label = { Text("Job Description, Offer Text or SMS Received") },
                        placeholder = { Text("Paste candidate selection email, security fee requests, or WhatsApp job offer description here...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .testTag("scan_description"),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Description, contentDescription = null) }
                    )

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                jobTitle = ""
                                companyName = ""
                                hrEmail = ""
                                jobDescription = ""
                                viewModel.clearScamReport()
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Clear")
                        }

                        Button(
                            onClick = {
                                if (jobTitle.isBlank() || companyName.isBlank()) {
                                    Toast.makeText(context, "Please provide the Job Title and Company Name to perform AI analysis.", Toast.LENGTH_LONG).show()
                                } else {
                                    viewModel.detectJobScam(
                                        jobTitle = jobTitle,
                                        companyName = companyName,
                                        contactEmail = hrEmail.ifBlank { "Unspecified contact" },
                                        jobDescription = jobDescription.ifBlank { "No detailed description provided." }
                                    )
                                }
                            },
                            modifier = Modifier.weight(1.8f).testTag("trigger_scam_scan_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            enabled = aiState !is AiOpState.Loading
                        ) {
                            if (aiState is AiOpState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analyzing...", fontSize = 13.sp)
                            } else {
                                Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Scan with Shield AI", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            // Results UI showing the scam report
            AnimatedVisibility(
                visible = scamReport != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        when (scamVerdict.uppercase().trim()) {
                            "SAFE" -> Color(0xFF10B981).copy(alpha = 0.5f)
                            "SUSPICIOUS" -> Color(0xFFFBBF24).copy(alpha = 0.5f)
                            else -> Color(0xFFEF4444).copy(alpha = 0.5f)
                        }
                    )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        // Verdict Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (scamVerdict.uppercase().trim()) {
                                                "SAFE" -> Color(0xFF10B981)
                                                "SUSPICIOUS" -> Color(0xFFFBBF24)
                                                else -> Color(0xFFEF4444)
                                            }
                                        )
                                )
                                Text(
                                    text = "Verdict: ${scamVerdict.uppercase()}",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = when (scamVerdict.uppercase().trim()) {
                                        "SAFE" -> Color(0xFF047857)
                                        "SUSPICIOUS" -> Color(0xFFB45309)
                                        else -> Color(0xFFB91C1C)
                                    }
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            scamScore >= 75 -> Color(0xFFFEE2E2)
                                            scamScore >= 40 -> Color(0xFFFEF3C7)
                                            else -> Color(0xFFD1FAE5)
                                        }
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Risk Level: $scamScore%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        scamScore >= 75 -> Color(0xFFB91C1C)
                                        scamScore >= 40 -> Color(0xFFB45309)
                                        else -> Color(0xFF047857)
                                    }
                                )
                            }
                        }

                        // Primary Flag alert card
                        if (scamPrimaryFlag.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        scamScore >= 75 -> Color(0xFFFFF1F2)
                                        scamScore >= 40 -> Color(0xFFFFFBEB)
                                        else -> Color(0xFFF0FDF4)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Threat Warning",
                                        tint = when {
                                            scamScore >= 75 -> Color(0xFFEF4444)
                                            scamScore >= 40 -> Color(0xFFF59E0B)
                                            else -> Color(0xFF10B981)
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Primary Flag: $scamPrimaryFlag",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            scamScore >= 75 -> Color(0xFF9F1239)
                                            scamScore >= 40 -> Color(0xFF92400E)
                                            else -> Color(0xFF166534)
                                        }
                                    )
                                }
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 14.dp))

                        // Full Analysis Report
                        Text(
                            text = "AI Forensic Report Breakdown",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Text(
                            text = scamReport ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(scamReport ?: ""))
                                    Toast.makeText(context, "Scam analysis copied!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy Audit Text", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

        } else {
            // --- SELF AUDIT CHECKS TAB ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Interactive Local Audit Checklist",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Manually check off attributes below to get an instant risk verdict based on Indian recruitment fraud templates:",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )

                    Divider()

                    // Checkbox 1
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { hasUpiRequest = !hasUpiRequest }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(checked = hasUpiRequest, onCheckedChange = { hasUpiRequest = it })
                        Column(modifier = Modifier.weight(1f)) {
                            Text("UPI or Bank Cash Demand", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Demands money upfront for certification, laptop security charge, courier fee, or onboarding training.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    // Checkbox 2
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isFreeEmailDomain = !isFreeEmailDomain }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(checked = isFreeEmailDomain, onCheckedChange = { isFreeEmailDomain = it })
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sender uses free or clone domain", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Email sent from @gmail.com, @yahoo.com, @hotmail.co.in or mimicking domains like hr-tata-india.com.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    // Checkbox 3
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { noFormalInterview = !noFormalInterview }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(checked = noFormalInterview, onCheckedChange = { noFormalInterview = it })
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Immediate selection / Direct Off-Campus Letter", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Offer letter generated immediately without going through structured video/coding rounds.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    // Checkbox 4
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isWhatsAppOnlyHR = !isWhatsAppOnlyHR }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(checked = isWhatsAppOnlyHR, onCheckedChange = { isWhatsAppOnlyHR = it })
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Recruitment happens entirely over WhatsApp or Telegram", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("No formal meetings, phone calls or official Webex/Teams video coordination.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    // Checkbox 5
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { demandsIdentityProofBeforeInterview = !demandsIdentityProofBeforeInterview }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Checkbox(checked = demandsIdentityProofBeforeInterview, onCheckedChange = { demandsIdentityProofBeforeInterview = it })
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Upfront Aadhar/Pan card scan copy demand", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("Asks for direct uploads of physical identity card scans before any introductory interview.", fontSize = 11.sp, color = Color.Gray)
                        }
                    }

                    Divider()

                    // Manual Verdict Display Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    calculatedManualScore >= 55 -> Color(0xFFFEE2E2)
                                    calculatedManualScore > 10 -> Color(0xFFFEF3C7)
                                    else -> Color(0xFFD1FAE5)
                                }
                            )
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = when {
                                        calculatedManualScore >= 55 -> "VERDICT: CRITICAL SCAM THREAT!"
                                        calculatedManualScore > 10 -> "VERDICT: HIGHLY SUSPICIOUS"
                                        else -> "VERDICT: LOW RISK / UNVERIFIED"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = when {
                                        calculatedManualScore >= 55 -> Color(0xFF9F1239)
                                        calculatedManualScore > 10 -> Color(0xFF92400E)
                                        else -> Color(0xFF166534)
                                    }
                                )
                                Text(
                                    text = "$calculatedManualScore% Threat Index",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when {
                                    calculatedManualScore >= 55 -> "WARNING: Multiple high-impact fraud flags active. It is almost certain this is an active recruitment scam. Do NOT pay any money, do not send copies of official documents, and terminate communications."
                                    calculatedManualScore > 10 -> "ALERT: Some parameters are questionable (such as free domains or hasty offers). Check the company's verified website, search LinkedIn for real employees, and never make UPI payments."
                                    else -> "Proceed with standard awareness. Real companies have structured evaluation processes. Verify the HR manager's profile on LinkedIn to ensure legitimacy."
                                },
                                fontSize = 11.sp,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }

        // --- Educational guidance card ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Placement Safety Check Rule Book\uD83D\uDCDD",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "1. Indian Legitimate companies NEVER demand money for recruitment. Any placement asking for money is a scam.\n" +
                            "2. Free emails (@gmail) claiming to represent large conglomerates are 100% scam operators.\n" +
                            "3. Cross-check potential job posts with the official Ministry of Corporate Affairs (MCA) registries if unsure about the company's registration.",
                    fontSize = 10.sp,
                    lineHeight = 15.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}

data class ScamPreset(
    val title: String,
    val jobTitle: String,
    val company: String,
    val email: String,
    val desc: String,
    val badge: String
)
