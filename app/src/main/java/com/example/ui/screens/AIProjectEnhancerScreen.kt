package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.MainViewModel

data class ProjectSeed(
    val title: String,
    val description: String,
    val techStack: String,
    val targetScale: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AIProjectEnhancerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentResult by viewModel.enhancedProjectResult.collectAsStateWithLifecycle()
    val isEnhancing by viewModel.isEnhancingProject.collectAsStateWithLifecycle()
    val activeTitle by viewModel.enhancedProjectTitle.collectAsStateWithLifecycle()
    val userPoints by viewModel.userPoints.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // seed examples of average projects to help students start instantly
    val seedProjects = remember {
        listOf(
            ProjectSeed(
                title = "Expense Tracker App",
                description = "A basic calendar tracker where users log daily spendings locally into SQLite and view total monthly stats.",
                techStack = "Java, Android XML, SQLite",
                targetScale = "10,000"
            ),
            ProjectSeed(
                title = "Student Attendance Log",
                description = "Teachers check off checkboxes on a list of student names. Preserves record to a local text log file.",
                techStack = "React, HTML, LocalStorage",
                targetScale = "5,000"
            ),
            ProjectSeed(
                title = "College Note Sharing Web",
                description = "PDF list upload where peers can browse links and download documents for exams. Simple static listings.",
                techStack = "Node.js, Express, basic MongoDB",
                targetScale = "25,000"
            )
        )
    }

    // Input States
    var customTitle by remember { mutableStateOf("") }
    var customDescription by remember { mutableStateOf("") }
    var customTechStack by remember { mutableStateOf("") }
    var customTargetScale by remember { mutableStateOf("10,000") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("ai_project_enhancer_screen")
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp)
    ) {
        // --- LOGO BANNER DECORATOR ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("project_enhancer_intro_banner"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.tertiary,
                                        MaterialTheme.colorScheme.primary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Upgrade,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AI Project Enhancer",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.tertiary)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "V2 ARCHITECT",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Transform basic academic projects into high-fidelity, production-ready systems. Feed in a core project concept to design advanced interactive features, extreme backend scalability, smart monetization models, and robust DevOps blueprints!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // --- QUICK SEED TEMPLATES GRID ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "🌟 Instant Upgrade Templates",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    seedProjects.forEach { seed ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    customTitle = seed.title
                                    customDescription = seed.description
                                    customTechStack = seed.techStack
                                    customTargetScale = seed.targetScale
                                    Toast.makeText(context, "Loaded template: ${seed.title}!", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Launch,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = seed.title,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- SPECIFICATION FORM CARD ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_enhancer_form_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "🛠️ Project Specifications",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Project Title (e.g. E-Commerce Cart)", fontSize = 11.5.sp) },
                        placeholder = { Text("My Amateur App", fontSize = 11.sp, color = Color.Gray) },
                        modifier = Modifier.fillMaxWidth().testTag("enhancer_title_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = customDescription,
                        onValueChange = { customDescription = it },
                        label = { Text("Short Description / Core Use-Case", fontSize = 11.5.sp) },
                        placeholder = { Text("Describe what the project does in simple terms...", fontSize = 11.sp, color = Color.Gray) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                            .testTag("enhancer_desc_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customTechStack,
                            onValueChange = { customTechStack = it },
                            label = { Text("Tech Stack", fontSize = 11.sp) },
                            placeholder = { Text("e.g. React, Node", fontSize = 11.sp, color = Color.Gray) },
                            modifier = Modifier.weight(1f).testTag("enhancer_tech_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = customTargetScale,
                            onValueChange = { customTargetScale = it },
                            label = { Text("Target Scale Users", fontSize = 11.sp) },
                            placeholder = { Text("e.g. 50,000", fontSize = 11.sp, color = Color.Gray) },
                            modifier = Modifier.weight(1f).testTag("enhancer_scale_input"),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            if (customTitle.isBlank() || customDescription.isBlank()) {
                                Toast.makeText(context, "Please write a title and description first!", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.enhanceProject(
                                    title = customTitle,
                                    description = customDescription,
                                    techStack = if (customTechStack.isBlank()) "Vanilla Stack" else customTechStack,
                                    targetScale = customTargetScale
                                )
                                Toast.makeText(context, "🚀 Sparking Silicon Valley AI System Elevators!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("enhance_project_submit_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        ),
                        enabled = !isEnhancing
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Elevate Draft & Formulate Architecture",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // --- PROCESSING AND LOADING CARD ---
        if (isEnhancing) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("enhancer_loading_card"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(42.dp),
                            strokeWidth = 3.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Formulating V2 Enterprise Model...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Spinning up cloud data charts, designing container schemas, establishing Prometheus metrics bounds, and structuring SaaS billing endpoints...",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- COMPILED ARCHITECTURE OUTPUT CARDS ---
        val result = currentResult
        if (!isEnhancing && result != null) {
            val projectTitle = activeTitle ?: "Elevated Portfolio Concept"

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "🏆 Elevated Portfolio System",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = projectTitle,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+30 ARCH EXP",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            }

            // Parse sections
            val betterFeatures = parseEnhanceSection(result, "🎯 BETTER FEATURES:")
            val scalabilityIdeas = parseEnhanceSection(result, "📈 SCALABILITY IDEAS:")
            val monetizationModel = parseEnhanceSection(result, "💰 MONETIZATION:")
                .ifEmpty { parseEnhanceSection(result, "💰 MONETIZATION MODEL:") }
            val architecturePattern = parseEnhanceSection(result, "🏗️ ARCHITECTURE:")
                .ifEmpty { parseEnhanceSection(result, "🏗️ ARCHITECTURE PATTERN:") }
            val deploymentBlueprint = parseEnhanceSection(result, "🚀 DEPLOYMENT:")
                .ifEmpty { parseEnhanceSection(result, "🚀 DEPLOYMENT BLUEPRINT:") }

            val parsedList = listOf(
                UpgradeCategory(
                    title = "Better Features",
                    desc = "Modern intelligence & interactive UI updates proposed",
                    icon = Icons.Outlined.Lightbulb,
                    content = betterFeatures,
                    brandColorType = "primary",
                    testTag = "enhance_section_features"
                ),
                UpgradeCategory(
                    title = "Scalability Ideas",
                    desc = "Techniques to seamlessly serve 50K+ concurrent requests",
                    icon = Icons.Outlined.TrendingUp,
                    content = scalabilityIdeas,
                    brandColorType = "success",
                    testTag = "enhance_section_scalability"
                ),
                UpgradeCategory(
                    title = "Monetization Model",
                    desc = "SaaS, license hooks, or B2B billing flows recommended",
                    icon = Icons.Outlined.MonetizationOn,
                    content = monetizationModel,
                    brandColorType = "warning",
                    testTag = "enhance_section_monetization"
                ),
                UpgradeCategory(
                    title = "Architecture Pattern",
                    desc = "Hexagonal design and reliable modular event pathways",
                    icon = Icons.Outlined.Layers,
                    content = architecturePattern,
                    brandColorType = "tertiary",
                    testTag = "enhance_section_architecture"
                ),
                UpgradeCategory(
                    title = "Deployment Blueprint",
                    desc = "Infrastructure charts: Docker, K8s, Terraform, Metrics",
                    icon = Icons.Outlined.CloudQueue,
                    content = deploymentBlueprint,
                    brandColorType = "info",
                    testTag = "enhance_section_deployment"
                )
            )

            // Let's render parsed parts
            val isParsed = parsedList.any { it.content.isNotEmpty() }

            if (isParsed) {
                parsedList.forEach { cat ->
                    if (cat.content.isNotEmpty()) {
                        item {
                            val resolvedColor = when (cat.brandColorType) {
                                "primary" -> MaterialTheme.colorScheme.primary
                                "success" -> Color(0xFF2E7D32)
                                "warning" -> Color(0xFFF57C00)
                                "tertiary" -> MaterialTheme.colorScheme.tertiary
                                "info" -> Color(0xFF0288D1)
                                else -> MaterialTheme.colorScheme.primary
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth().testTag(cat.testTag),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(resolvedColor.copy(alpha = 0.08f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = cat.icon,
                                                contentDescription = null,
                                                tint = resolvedColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = cat.title,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = cat.desc,
                                                fontSize = 10.5.sp,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)
                                    )

                                    Text(
                                        text = cat.content,
                                        fontSize = 12.sp,
                                        lineHeight = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Return fallback raw block
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("raw_fallback_enhancer"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Default.Notes, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Text("Complete Upgrade Master Book", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = result,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Reset Affordance
            item {
                Button(
                    onClick = { viewModel.clearProjectEnhancement() },
                    modifier = Modifier.fillMaxWidth().testTag("btn_clear_enhancement").height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Register Another Mock Draft Design", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

data class UpgradeCategory(
    val title: String,
    val desc: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val content: String,
    val brandColorType: String,
    val testTag: String
)

private fun parseEnhanceSection(text: String, prefix: String): String {
    val startIndex = text.indexOf(prefix)
    if (startIndex == -1) return ""

    val prefixes = listOf(
        "🎯 BETTER FEATURES:",
        "📈 SCALABILITY IDEAS:",
        "💰 MONETIZATION:",
        "💰 MONETIZATION MODEL:",
        "🏗️ ARCHITECTURE:",
        "🏗️ ARCHITECTURE PATTERN:",
        "🚀 DEPLOYMENT:",
        "🚀 DEPLOYMENT BLUEPRINT:"
    )

    val afterPrefix = text.substring(startIndex + prefix.length)
    var nearestNextIndex = afterPrefix.length
    for (p in prefixes) {
        if (p == prefix) continue
        val idx = afterPrefix.indexOf(p)
        if (idx != -1 && idx < nearestNextIndex) {
            nearestNextIndex = idx
        }
    }
    return afterPrefix.substring(0, nearestNextIndex).trim()
}
