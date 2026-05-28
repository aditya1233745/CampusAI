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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.MainViewModel

// Simple local model for seed battles
data class BattleCase(
    val id: String,
    val category: String,
    val systemRole: String,
    val candidateAName: String,
    val candidateADetails: String,
    val candidateAHighlight: String,
    val candidateBName: String,
    val candidateBDetails: String,
    val candidateBHighlight: String,
    val defaultAVotesPercent: Int, // Simulated community background stats
    val defaultBVotesPercent: Int
)

@Composable
fun ResumeBattleScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val votedBattles by viewModel.votedBattles.collectAsStateWithLifecycle()
    val battleExpertAnalysis by viewModel.battleExpertAnalysis.collectAsStateWithLifecycle()
    val battleIsLoadingAnalysis by viewModel.battleIsLoadingAnalysis.collectAsStateWithLifecycle()
    val battleWinningCandidate by viewModel.battleWinningCandidate.collectAsStateWithLifecycle()
    val battleWinningMargin by viewModel.battleWinningMargin.collectAsStateWithLifecycle()
    val userPoints by viewModel.userPoints.collectAsStateWithLifecycle()

    val context = LocalContext.current

    // seed battles
    val battles = remember {
        listOf(
            BattleCase(
                id = "battle_sde_intern",
                category = "Software Development SDE Intern",
                systemRole = "Software Engineering Intern (Summer 2026)",
                candidateAName = "Candidate A: The 'DSA Guru'",
                candidateAHighlight = "Highlight: Solved 950+ competitive programming questions, high CGPA.",
                candidateADetails = """
                    - College: Tier-1 IIT Institute (SDE Major, CGPA: 9.6 / 10.0)
                    - Skills: C++, Java, Advanced Algorithms, Graphs, Dynamic Programming
                    - Projects: Simple standard 'Academic Student Registry' and 'Weather Forecast Web' using local JSON files.
                    - Experience: No professional work. Conducted 1-month college lab research assistantship.
                """.trimIndent(),
                candidateBName = "Candidate B: The 'Product Builder'",
                candidateBHighlight = "Highlight: Solid real-time fullstack scaling, low CGPA.",
                candidateBDetails = """
                    - College: Tier-3 State Academy (Information Tech, CGPA: 7.4 / 10.0)
                    - Skills: TypeScript, React/Svelte, Node.js, PostgreSQL, Docker, AWS (S3, EC2)
                    - Projects: Built & launched 'QueryFlow' - a developer analytics tool tracking 12,000 active database request cycles with fully live telemetry visualizers.
                    - Experience: 3-month freelance contractor for a local cloud logistics startup, rewriting API middlewares.
                """.trimIndent(),
                defaultAVotesPercent = 42,
                defaultBVotesPercent = 58
            ),
            BattleCase(
                id = "battle_ml_engineer",
                category = "Machine Learning & AI DevOps",
                systemRole = "Junior ML Engineer (HuggingFace Integration)",
                candidateAName = "Candidate A: The 'Hacker/Deployer'",
                candidateAHighlight = "Highlight: Deployed real working apps with fine-tuned parameters.",
                candidateADetails = """
                    - College: City Technology Institute (Applied Science, CGPA: 8.1 / 10.0)
                    - Skills: Python, PyTorch, LangChain, FastAPI, Redis, HuggingFace Inference
                    - Projects: Formulated 'SmartScan PDF' - fine-tuned LLaMA-3-8B model on customized HR contracts, shrinking extraction times by 75%. Live demo running on HuggingFace Spaces.
                    - Experience: Open-source builder with 3 merged PRs inside LangChain ecosystem tools.
                """.trimIndent(),
                candidateBName = "Candidate B: The 'Researcher'",
                candidateBHighlight = "Highlight: Heavy theory, deep academic knowledge.",
                candidateBDetails = """
                    - College: State Research University (Mathematics & CS, CGPA: 9.8 / 10.0)
                    - Skills: Python, Scikit-learn, TensorFlow, R-Programming, Jupyter Notebooks
                    - Projects: High complexity academic thesis on 'Statistical Correlation matrix of traffic data optimization models in regional sectors.'
                    - Experience: 6-month formal academic research intern in AI department. Presented paper at college conference.
                """.trimIndent(),
                defaultAVotesPercent = 65,
                defaultBVotesPercent = 35
            ),
            BattleCase(
                id = "battle_cybersec",
                category = "Cybersecurity Analyst & Audit",
                systemRole = "Cybersecurity Incident Responder / SOC Analyst",
                candidateAName = "Candidate A: The 'Certified Hacker'",
                candidateAHighlight = "Highlight: Industry credentials, active testing logs.",
                candidateADetails = """
                    - College: Regional Community College (CompSci, CGPA: 7.2)
                    - Skills: Kali Linux, Wireshark, Metasploit, Bash Scripting, Nmap
                    - Certifications: CompTIA Security+, Certified Ethical Hacker (CEH)
                    - Projects: Audited open-source web application, logged 3 distinct cross-site scripting (XSS) logic flaws and reported responsibly to the author.
                    - Experience: Defended home systems, active CTF participant (Top 4% on TryHackMe).
                """.trimIndent(),
                candidateBName = "Candidate B: The 'Policy Planner'",
                candidateBHighlight = "Highlight: Strict compliance, high-level frameworks.",
                candidateBDetails = """
                    - College: Reputable Business & Tech University (IT Management, CGPA: 9.2)
                    - Skills: ISO 27001 compliance, GDPR Rules, Risk Assessments, Access Control
                    - Projects: Drafted mock security risk-migration policy for regional healthcare business containing ISO standard guidelines.
                    - Experience: Technical writing intern at a digital solutions advisory firm.
                """.trimIndent(),
                defaultAVotesPercent = 71,
                defaultBVotesPercent = 29
            )
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("resume_battle_screen")
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- ARENA GLADIATOR STYLE HEADER ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("resume_battle_intro_banner"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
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
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Resume Battle Arena",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.error)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "BATTLE MODE",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Which resume gets shortlisted by top recruiters? Cast your vote below to analyze the live consensus, then request AI Expert recruiter judgments to learn key formatting rules!",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // --- SUB SECTION DESCRIPTOR ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚔️ Dual Competitor Confrontations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "🏆 Arena Pts: $userPoints",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // --- RENDER SEED BATTLES ---
        items(battles) { battle ->
            val userVote = votedBattles[battle.id]
            val hasVoted = userVote != null

            val isLoadingAnalysis = battleIsLoadingAnalysis[battle.id] ?: false
            val expertReport = battleExpertAnalysis[battle.id]
            val winningCandidate = battleWinningCandidate[battle.id]
            val winningMargin = battleWinningMargin[battle.id]

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("battle_card_${battle.id}"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (hasVoted) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Category Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WorkOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = battle.category,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (hasVoted) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "VOTE COUNTED (+15 Pts)",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // DUAL SPLIT LAYOUT (COMPETITORS)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // CANDIDATE A Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    if (!hasVoted) {
                                        viewModel.voteInBattle(battle.id, "A")
                                        Toast.makeText(context, "🎉 Voted for Candidate A! Earned +15 Arena points!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .border(
                                    width = if (userVote == "A") 2.dp else 1.dp,
                                    color = if (userVote == "A") MaterialTheme.colorScheme.primary
                                    else if (hasVoted) MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (userVote == "A") MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (userVote == "A") Icons.Default.CheckCircle else Icons.Default.PersonOutline,
                                            contentDescription = null,
                                            tint = if (userVote == "A") MaterialTheme.colorScheme.primary else Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = battle.candidateAName,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (!hasVoted) {
                                        Text(
                                            text = "Tap to Vote",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Text(
                                    text = battle.candidateAHighlight,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(top = 2.dp)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = battle.candidateADetails,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 15.sp
                                )

                                // VOTING CONSENSUS STATS BAR (Only revealed after voting!)
                                if (hasVoted) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    val percentA = battle.defaultAVotesPercent + if (userVote == "A") 1 else 0
                                    val percentB = battle.defaultBVotesPercent + if (userVote == "B") 1 else 0
                                    val total = percentA + percentB
                                    val finalPercentVal = ((percentA.toFloat() / total.toFloat()) * 100).toInt()

                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Community consensus: $finalPercentVal% voted A",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Gray
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { finalPercentVal / 100f },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                        )
                                    }
                                }
                            }
                        }

                        // VS SEPARATOR WITH GLOW
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "VS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // CANDIDATE B Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    if (!hasVoted) {
                                        viewModel.voteInBattle(battle.id, "B")
                                        Toast.makeText(context, "🎉 Voted for Candidate B! Earned +15 Arena points!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                .border(
                                    width = if (userVote == "B") 2.dp else 1.dp,
                                    color = if (userVote == "B") MaterialTheme.colorScheme.primary
                                    else if (hasVoted) MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(16.dp)
                                ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (userVote == "B") MaterialTheme.colorScheme.primary.copy(alpha = 0.04f)
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (userVote == "B") Icons.Default.CheckCircle else Icons.Default.PersonOutline,
                                            contentDescription = null,
                                            tint = if (userVote == "B") MaterialTheme.colorScheme.primary else Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = battle.candidateBName,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    if (!hasVoted) {
                                        Text(
                                            text = "Tap to Vote",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Text(
                                    text = battle.candidateBHighlight,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(top = 2.dp)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = battle.candidateBDetails,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 15.sp
                                )

                                // VOTING CONSENSUS STATS BAR (Only revealed after voting!)
                                if (hasVoted) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    val percentA = battle.defaultAVotesPercent + if (userVote == "A") 1 else 0
                                    val percentB = battle.defaultBVotesPercent + if (userVote == "B") 1 else 0
                                    val total = percentA + percentB
                                    val finalPercentVal = ((percentB.toFloat() / total.toFloat()) * 100).toInt()

                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "Community consensus: $finalPercentVal% voted B",
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Gray
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LinearProgressIndicator(
                                            progress = { finalPercentVal / 100f },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // TRIGGER DYNAMIC AI EXPERT ANALYSIS DECK
                    if (hasVoted) {
                        Spacer(modifier = Modifier.height(16.dp))

                        if (expertReport == null && !isLoadingAnalysis) {
                            Button(
                                onClick = {
                                    viewModel.requestBattleExpertAnalysis(
                                        battleId = battle.id,
                                        category = battle.category,
                                        candidateAName = battle.candidateAName,
                                        candidateADetails = battle.candidateADetails,
                                        candidateBName = battle.candidateBName,
                                        candidateBDetails = battle.candidateBDetails
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("battle_ai_button_${battle.id}"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Call AI Recruiter Committee Verdict", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        } else if (isLoadingAnalysis) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    Text("Gathering Silicon Valley resume jury verdict...", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }

                        // THE RECRUITER OPINION REPORT
                        expertReport?.let { reportText ->
                            val isWinnerA = winningCandidate == "A"
                            val selectedWinnerTitle = if (isWinnerA) battle.candidateAName else battle.candidateBName
                            val margins = winningMargin ?: "INDETERMINATE GAP"

                            Spacer(modifier = Modifier.height(12.dp))

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("battle_expert_report_${battle.id}"),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "OFFICIAL JURY SELECTION",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.primary,
                                                letterSpacing = 0.5.sp
                                            )
                                            Text(
                                                text = selectedWinnerTitle,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Black,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.primary)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = margins.uppercase(),
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                                    )

                                    Text(
                                        text = reportText,
                                        fontSize = 12.sp,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 16.5.sp
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Check user vote matches jury selection recommendation!
                                    val userMatchesJury = (userVote == "A" && isWinnerA) || (userVote == "B" && !isWinnerA)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (userMatchesJury) Color(0xFFE8F5E9) else Color(0xFFECEFF1)
                                            )
                                            .padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (userMatchesJury) Icons.Default.CheckCircle else Icons.Default.HelpOutline,
                                            contentDescription = null,
                                            tint = if (userMatchesJury) Color(0xFF2E7D32) else Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (userMatchesJury) "Your vote aligned perfectly with elite recruiter panel selections! (+25 Pts credited)"
                                            else "Elite recruiter panel chose the alternate profile. Read their breakdown to see why formatting style won this battle!",
                                            fontSize = 10.5.sp,
                                            color = if (userMatchesJury) Color(0xFF2E7D32) else Color.Black,
                                            fontWeight = FontWeight.Medium,
                                            lineHeight = 14.sp,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
