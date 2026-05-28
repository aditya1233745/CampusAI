package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.AiOpState
import com.example.ui.viewmodel.MainViewModel

@Composable
fun ProjectBuilderScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val projectPlan by viewModel.projectPlan.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    var projectPrompt by remember { mutableStateOf("") }
    val presetPrompts = listOf(
        "Final year AI diagnostic assistant for skin-lesion classification in rural clinics.",
        "Generative voice translator classroom model for dialect barriers.",
        "Interactive LLM system for parsing and classifying dynamic student resumes.",
        "Edge-AI traffic optimizer for emergency ambulance path prediction."
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surface,
                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.05f)
                    )
                )
            )
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // --- FEATURE SHIELD BANNER ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column {
                    Text(
                        text = "AI Graduation Project Blueprint Builder",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Synthesize ideas, tech stacks, repositories, timelines, presentation slides, and dissertation chapter outlines instantly.",
                        fontSize = 11.sp,
                        color = Color.DarkGray,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // --- INPUT PROMPT BOX ---
        Text(
            text = "What is your project interest or objective?",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = projectPrompt,
            onValueChange = { projectPrompt = it },
            placeholder = { Text("e.g., 'I want a final-year AI project for predicting student performance' or enter visual object class interest...", fontSize = 13.sp) },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("ai_project_builder_input"),
            shape = RoundedCornerShape(16.dp),
            maxLines = 4,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (projectPrompt.isNotBlank()) {
                    viewModel.generateProjectPlan(projectPrompt)
                }
            }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // --- PRESET BADGES GRID PANEL ---
        if (projectPlan == null && aiState is AiOpState.Idle) {
            Text(
                text = "Don't know where to start? Tap a quick campus preset idea:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetPrompts.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                projectPrompt = item
                                viewModel.generateProjectPlan(item)
                            },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                            Text(
                                text = item,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // --- BUILD TRIGGERS ACTION ROW ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (projectPlan != null || aiState !is AiOpState.Idle) {
                OutlinedButton(
                    onClick = {
                        viewModel.clearProjectPlan()
                        projectPrompt = ""
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear Plan", fontSize = 13.sp)
                }
            }

            Button(
                onClick = {
                    if (projectPrompt.isNotBlank()) {
                        viewModel.generateProjectPlan(projectPrompt)
                    } else {
                        Toast.makeText(context, "Please enter an AI project idea or prompt first.", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .weight(2f)
                    .testTag("ai_project_generate_btn"),
                shape = RoundedCornerShape(12.dp),
                enabled = aiState is AiOpState.Idle && projectPrompt.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Generate AI Plan", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // --- LOADING STATE BAR ---
        AnimatedVisibility(
            visible = aiState is AiOpState.Loading,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            val msg = (aiState as? AiOpState.Loading)?.message ?: "Synthesizing final-year project structure..."
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary, strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = msg,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Drafting Idea • Assembling Python API Modules • Assembling LaTeX Papers",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // --- ERROR STATE BLOCK ---
        AnimatedVisibility(
            visible = aiState is AiOpState.Error,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val errMessage = (aiState as? AiOpState.Error)?.error ?: "Network error building your project plan."
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFEE2E2))
                    .border(1.dp, Color(0xFFFECACA), RoundedCornerShape(14.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFEF4444))
                    Text(errMessage, fontSize = 12.sp, color = Color(0xFFB91C1C), fontWeight = FontWeight.Medium)
                }
            }
        }

        // --- BLUEPRINT VISUALIZER DISPLAY PANEL ---
        if (projectPlan != null && aiState is AiOpState.Idle) {
            val plan = projectPlan!!

            Text(
                text = "YOUR CAPSTONE PROJECT BLUEPRINT",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 10.dp, bottom = 10.dp)
            )

            // Section 1: Core Research Idea
            ExpandedBlueprintSection(
                title = "1. Main Scientific Idea",
                content = plan.idea,
                icon = Icons.Default.Lightbulb,
                colorToken = MaterialTheme.colorScheme.primary,
                onCopy = {
                    clipboardManager.setText(AnnotatedString(plan.idea))
                    Toast.makeText(context, "Idea copied to clipboard!", Toast.LENGTH_SHORT).show()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Section 2: Technical Stack Layout
            ExpandedBlueprintSection(
                title = "2. Production Tech Stack",
                content = plan.techStack,
                icon = Icons.Default.Code,
                colorToken = MaterialTheme.colorScheme.secondary,
                onCopy = {
                    clipboardManager.setText(AnnotatedString(plan.techStack))
                    Toast.makeText(context, "Tech Stack details copied!", Toast.LENGTH_SHORT).show()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Section 3: 12-Week Gantt Timeline
            ExpandedBlueprintSection(
                title = "3. Capstone Timeline Goals (12 Weeks)",
                content = plan.timeline,
                icon = Icons.Default.DateRange,
                colorToken = Color(0xFFD97706),
                onCopy = {
                    clipboardManager.setText(AnnotatedString(plan.timeline))
                    Toast.makeText(context, "Timeline goals copied!", Toast.LENGTH_SHORT).show()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Section 4: Recommended GitHub directory Tree
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Terminal, contentDescription = null, tint = Color(0xFF10B981))
                            Text("4. Target GitHub Repository Setup", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        IconButton(onClick = {
                            clipboardManager.setText(AnnotatedString(plan.githubStructure))
                            Toast.makeText(context, "ASCII directory tree copied!", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy text", modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF111827))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = plan.githubStructure,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = Color(0xFF10B981),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Section 5: Defense Slide Outline
            ExpandedBlueprintSection(
                title = "5. Presentation (PPT) Outlines",
                content = plan.pptOutline,
                icon = Icons.Default.Slideshow,
                colorToken = Color(0xFF3B82F6),
                onCopy = {
                    clipboardManager.setText(AnnotatedString(plan.pptOutline))
                    Toast.makeText(context, "Presentation outline copied!", Toast.LENGTH_SHORT).show()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Section 6: Graduation Dissertation Report Structure
            ExpandedBlueprintSection(
                title = "6. Thesis/Report Template Structure",
                content = plan.reportTemplate,
                icon = Icons.Default.Description,
                colorToken = Color(0xFF8B5CF6),
                onCopy = {
                    clipboardManager.setText(AnnotatedString(plan.reportTemplate))
                    Toast.makeText(context, "Thesis chapter outline copied!", Toast.LENGTH_SHORT).show()
                }
            )
            
            Spacer(modifier = Modifier.height(60.dp))
        }
    }
}

@Composable
fun ExpandedBlueprintSection(
    title: String,
    content: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    colorToken: Color,
    onCopy: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(icon, contentDescription = null, tint = colorToken, modifier = Modifier.size(18.dp))
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy text", modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = content,
                fontSize = 13.sp,
                color = Color.DarkGray,
                lineHeight = 18.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}


