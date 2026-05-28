package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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

data class CompanyBrand(
    val name: String,
    val initial: String,
    val brandColor: Color,
    val motto: String,
    val difficulty: String,
    val dsaWeight: String
)

@Composable
fun DreamCompanyPrepScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentCompany by viewModel.currentPrepCompany.collectAsStateWithLifecycle()
    val playbooks by viewModel.prepPlaybooks.collectAsStateWithLifecycle()
    val loadSates by viewModel.prepIsLoading.collectAsStateWithLifecycle()
    val userPoints by viewModel.userPoints.collectAsStateWithLifecycle()

    val context = LocalContext.current

    val companies = remember {
        listOf(
            CompanyBrand(
                name = "Google",
                initial = "G",
                brandColor = Color(0xFF4285F4),
                motto = "Focus on the user and all else will follow.",
                difficulty = "Expert (Tier-1)",
                dsaWeight = "Heavy (Graphs/Trees/DP/Algos)"
            ),
            CompanyBrand(
                name = "Microsoft",
                initial = "M",
                brandColor = Color(0xFFF25022),
                motto = "Empower every person and organization to achieve more.",
                difficulty = "Advanced (Tier-1)",
                dsaWeight = "Heavy (Arrays/Strings/Design)"
            ),
            CompanyBrand(
                name = "Amazon",
                initial = "A",
                brandColor = Color(0xFFFF9900),
                motto = "Earth's most customer-centric company & employer.",
                difficulty = "Advanced (Tier-1)",
                dsaWeight = "Heavy (Queues/System design/Leadership)"
            ),
            CompanyBrand(
                name = "TCS",
                initial = "T",
                brandColor = Color(0xFF007CC2),
                motto = "Building on Belief. High global delivery standards.",
                difficulty = "Medium",
                dsaWeight = "Balanced (Aptitude/Loops/SQL)"
            ),
            CompanyBrand(
                name = "Infosys",
                initial = "I",
                brandColor = Color(0xFF0074E4),
                motto = "Navigate your next. Transforming global services.",
                difficulty = "Medium",
                dsaWeight = "Balanced (Logical/Aptitude/Coding)"
            )
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dream_company_prep_screen")
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp)
    ) {
        // --- AREANA HEADER GRID ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dream_prep_banner"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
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
                                        MaterialTheme.colorScheme.secondary,
                                        MaterialTheme.colorScheme.tertiary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Dream Company Prep Hub",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "LIVE MENTOR",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Generate comprehensive, AI-tailored recruitment resources for top global employers including Google, Microsoft, Amazon, TCS and Infosys! Earn points with each playbook customized to your registered profile variables.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // --- COMPANY SELECTION DECK ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "💼 Select Target Enterprise",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    companies.forEach { company ->
                        val isSelected = currentCompany == company.name
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) company.brandColor.copy(alpha = 0.15f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) company.brandColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    viewModel.fetchCompanyPrep(company.name)
                                    Toast.makeText(context, "Assembling ${company.name} Interview Playbook (+20 Points)!", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(company.brandColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = company.initial,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                                Text(
                                    text = company.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (isSelected) company.brandColor else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- ACTIVE PREPARATION CARD ---
        val selectedCompany = companies.find { it.name == currentCompany }
        if (selectedCompany != null) {
            val isLoading = loadSates[selectedCompany.name] ?: false
            val textRaw = playbooks[selectedCompany.name]

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("active_company_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, selectedCompany.brandColor.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(selectedCompany.brandColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = selectedCompany.initial,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column {
                                    Text(
                                        text = "${selectedCompany.name} Action Hub",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "Difficulty: ${selectedCompany.difficulty} | Core Focus: ${selectedCompany.dsaWeight}",
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(selectedCompany.brandColor.copy(alpha = 0.1f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "+20 EXP CREDITED",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = selectedCompany.brandColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "“${selectedCompany.motto}”",
                                fontSize = 11.sp,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (!isLoading && textRaw != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { viewModel.clearPrepPlaybook(selectedCompany.name); viewModel.fetchCompanyPrep(selectedCompany.name) },
                                modifier = Modifier.fillMaxWidth().height(36.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Re-optimize to Updated Resume Details", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = selectedCompany.brandColor,
                                modifier = Modifier.size(42.dp),
                                strokeWidth = 3.dp
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Compiling personalized ${selectedCompany.name} Syllabus...",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "Analyzing your profile technical skills & custom project records to formulate strategic interview recommendations in real-time...",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }
            } else if (textRaw != null) {
                // --- PARSE RESOURCES ---
                val pastQuestions = parseSection(textRaw, "📝 PAST INTERVIEW QUESTIONS:")
                val expectedRounds = parseSection(textRaw, "🔄 EXPECTED ROUNDS DETAILED FLOW:")
                val aptitudePrep = parseSection(textRaw, "🔢 APTITUDE PREPARATION CHECKLIST:")
                val codingRoadmap = parseSection(textRaw, "🗺️ CODING ROADMAP & CHEATSHEET:")
                val hrQuestions = parseSection(textRaw, "👥 HR & BEHAVIORAL DEEP DIVE:")
                val resumeKeywords = parseSection(textRaw, "🏷️ RECOMMEND ATS RESUME KEYWORDS:")

                val isParsed = (pastQuestions.isNotEmpty() || expectedRounds.isNotEmpty() ||
                        aptitudePrep.isNotEmpty() || codingRoadmap.isNotEmpty() ||
                        hrQuestions.isNotEmpty() || resumeKeywords.isNotEmpty())

                if (isParsed) {
                    // --- DISPLAY DETAILED BLOCKS ---
                    val resourcesList = listOf(
                        PrepItem(
                            title = "Past Interview Questions",
                            desc = "Real questions asked during actual placement tests",
                            icon = Icons.Outlined.WorkOutline,
                            content = pastQuestions,
                            testTag = "prep_past_questions"
                        ),
                        PrepItem(
                            title = "Expected Rounds Sequence",
                            desc = "Journey map from Online Assessments to elite panels",
                            icon = Icons.Outlined.Timeline,
                            content = expectedRounds,
                            testTag = "prep_expected_rounds"
                        ),
                        PrepItem(
                            title = "Aptitude Preparation",
                            desc = "Quantitative models, reasoning filters & speed equations",
                            icon = Icons.Outlined.Calculate,
                            content = aptitudePrep,
                            testTag = "prep_aptitude"
                        ),
                        PrepItem(
                            title = "Coding Roadmap & Cheatsheet",
                            desc = "Must-solve DSA concepts and custom library challenges",
                            icon = Icons.Outlined.Code,
                            content = codingRoadmap,
                            testTag = "prep_coding_roadmap"
                        ),
                        PrepItem(
                            title = "HR & Cultural Deep Dive",
                            desc = "Behaviors and custom questions mapping corporate standards",
                            icon = Icons.Outlined.Groups,
                            content = hrQuestions,
                            testTag = "prep_hr_questions"
                        ),
                        PrepItem(
                            title = "Resume ATS Keywords",
                            desc = "Target terminology to maximize initial ranking scores",
                            icon = Icons.Outlined.Tag,
                            content = resumeKeywords,
                            testTag = "prep_keywords"
                        )
                    )

                    resourcesList.forEach { resource ->
                        if (resource.content.isNotEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth().testTag(resource.testTag),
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
                                                    .background(selectedCompany.brandColor.copy(alpha = 0.08f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = resource.icon,
                                                    contentDescription = null,
                                                    tint = selectedCompany.brandColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = resource.title,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = resource.desc,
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
                                            text = resource.content,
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
                    // Raw fallback display with custom style cards
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().testTag("raw_fallback_prep"),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = selectedCompany.brandColor)
                                    Text("Complete ${selectedCompany.name} Syllabus Booklet", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = textRaw,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // --- EMPTY CHOOSE STATE CARD ---
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RocketLaunch,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Unchain Your Prep Playbook",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Choose your targeted dream enterprise above (Google, Microsoft, Amazon, TCS, or Infosys) to generate customized recruiters syllabus sheets immediately!",
                            fontSize = 11.5.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

data class PrepItem(
    val title: String,
    val desc: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val content: String,
    val testTag: String
)

private fun parseSection(text: String, prefix: String): String {
    val startIndex = text.indexOf(prefix)
    if (startIndex == -1) return ""

    val prefixes = listOf(
        "📝 PAST INTERVIEW QUESTIONS:",
        "🔄 EXPECTED ROUNDS DETAILED FLOW:",
        "🔢 APTITUDE PREPARATION CHECKLIST:",
        "🗺️ CODING ROADMAP & CHEATSHEET:",
        "👥 HR & BEHAVIORAL DEEP DIVE:",
        "🏷️ RECOMMEND ATS RESUME KEYWORDS:"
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
