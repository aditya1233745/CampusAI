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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.MainViewModel

data class BrandTopicSeed(
    val topic: String,
    val keywords: String,
    val tone: String,
    val audience: String
)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AIBrandBuilderScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentResult by viewModel.brandBuilderResult.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGeneratingBrandContent.collectAsStateWithLifecycle()
    val activeTopic by viewModel.brandBuilderTopic.collectAsStateWithLifecycle()
    val userPoints by viewModel.userPoints.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val seedTopics = remember {
        listOf(
            BrandTopicSeed(
                topic = "Built a distributed task scheduler in Go that scales to 1M requests/min with Redis queues.",
                keywords = "Go, Redis, Distributed Systems, Sharding",
                tone = "Authoritative Tech Deep-Dive",
                audience = "Tech Architects & Team Leads"
            ),
            BrandTopicSeed(
                topic = "Optimized a legacy React Native codebase to reduce bundle size by 42% and improve startup time.",
                keywords = "React Native, Webpack, Mobile Performance, Bundle Analyzer",
                tone = "Conversational & Analytical Storytelling",
                audience = "Mobile Engineers & CTOs"
            ),
            BrandTopicSeed(
                topic = "Sourced and implemented an offline-first Room cache system that prevented active database spikes.",
                keywords = "Kotlin Coroutines, Android Room, Offline-First, Cache Invalidation",
                tone = "Educational / Developer Tutorial",
                audience = "Android Enthusiasts & Recruiters"
            )
        )
    }

    var customTopic by remember { mutableStateOf("") }
    var customKeywords by remember { mutableStateOf("") }
    var customTone by remember { mutableStateOf("Authoritative Tech Deep-Dive") }
    var customAudience by remember { mutableStateOf("Tech Recruiters & Engineering Leads") }
    var selectedPackType by remember { mutableStateOf("Full Branding Booster Pack") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("ai_brand_builder_screen")
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp)
    ) {
        // Banner Header
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("brand_builder_intro_banner"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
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
                            imageVector = Icons.Default.Public,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "AI Brand Builder",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                             ) {
                                Text(
                                    text = "BOOST REACH",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Synthesize professional LinkedIn articles, viral X/Twitter threads, tech blogs, and organic branding strategies from simple achievements or projects to establish technical authority online.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        if (currentResult == null && !isGenerating) {
            // Seed Examples
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "💡 Interactive Developer Seed Achievements",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    Text(
                        text = "Select any of these realistic draft bullets to prefill instantly:",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )

                    seedTopics.forEachIndexed { idx, seed ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    customTopic = seed.topic
                                    customKeywords = seed.keywords
                                    customTone = seed.tone
                                    customAudience = seed.audience
                                    Toast.makeText(context, "Prefilled successfully!", Toast.LENGTH_SHORT).show()
                                }
                                .testTag("brand_seed_${idx}"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.1f)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = seed.topic,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(MaterialTheme.colorScheme.secondaryContainer)
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "Tags: ${seed.keywords}",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = "•  ${seed.tone}",
                                        fontSize = 9.5.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Input Form
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("brand_builder_form_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "✍️ Draft Your Branding Input",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )

                        // 1st: Core Topic / Achievement / Feature Description
                        Column {
                            Text(
                                text = "Topic / Accomplishment / Milestone Description",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = customTopic,
                                onValueChange = { customTopic = it },
                                placeholder = { Text("What did you build, optimize, resolve, or learn?", fontSize = 11.5.sp) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("brand_input_topic")
                                    .height(100.dp),
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        // 2nd: Keywords to prioritize
                        Column {
                            Text(
                                text = "Target Buzzwords & Tech Keywords (comma-separated)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = customKeywords,
                                onValueChange = { customKeywords = it },
                                placeholder = { Text("e.g. Kotlin, Docker, AWS S3, SQL indexing", fontSize = 11.5.sp) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("brand_input_keywords"),
                                textStyle = LocalTextStyle.current.copy(fontSize = 12.sp),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        // Flow layout for Tone and Audience
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Target Content Tone",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = customTone,
                                    onValueChange = { customTone = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("brand_input_tone"),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 11.5.sp),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Target Audience",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = customAudience,
                                    onValueChange = { customAudience = it },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("brand_input_audience"),
                                    textStyle = LocalTextStyle.current.copy(fontSize = 11.5.sp),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }

                        // Generate CTA Button
                        Button(
                            onClick = {
                                if (customTopic.isBlank()) {
                                    Toast.makeText(context, "Please describe your topic or achievement first", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.generateBrandContent(
                                        topic = customTopic,
                                        keywords = customKeywords,
                                        tone = customTone,
                                        audience = customAudience,
                                        type = selectedPackType
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("btn_build_brand_content"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Synthesize Brand Booster Assets", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Processing / Generating indicator
        if (isGenerating) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("brand_builder_generating_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(42.dp),
                            strokeWidth = 3.dp
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Synthesizing Organic Tech Influence...",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Polishing executive-level LinkedIn hooks, drafting structured 4-part X/Twitter threads, composing technical blog blueprints, and modeling distribution channels for high virality...",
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

        // Result displays
        val result = currentResult
        if (result != null && !isGenerating) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "🚀 Your Brand Authority Blueprint",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Generated on: ${activeTopic?.take(40)}...",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+25 REPUTATION",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Parsing sections
            val linkedInPost = parseBrandSection(result, "📱 LINKEDIN POST:")
            val twitterThread = parseBrandSection(result, "🐦 TWITTER/X THREAD:")
            val blogStarter = parseBrandSection(result, "✍️ TECH BLOG STARTER:")
            val strategy = parseBrandSection(result, "👤 BRANDING STRATEGY:")

            val sections = listOf(
                BrandSection(
                    title = "Professional LinkedIn Copy",
                    desc = "Optimized for HR directors, team leads, and networking reach",
                    icon = Icons.Default.Campaign,
                    content = linkedInPost,
                    colorType = "primary",
                    testTag = "brand_output_linkedin"
                ),
                BrandSection(
                    title = "Viral X / Twitter Thread",
                    desc = "Split segments optimized for developer feedback and retweets",
                    icon = Icons.Default.Share,
                    content = twitterThread,
                    colorType = "secondary",
                    testTag = "brand_output_twitter"
                ),
                BrandSection(
                    title = "Tech Blog Blueprint",
                    desc = "SEO Title, structured introduction, and major adapter outlines",
                    icon = Icons.Default.MenuBook,
                    content = blogStarter,
                    colorType = "tertiary",
                    testTag = "brand_output_blog"
                ),
                BrandSection(
                    title = "Personal Branding Strategy",
                    desc = "Custom bio taglines and online sub-forum promotion hooks",
                    icon = Icons.Default.Face,
                    content = strategy,
                    colorType = "success",
                    testTag = "brand_output_strategy"
                )
            )

            val isParsed = sections.any { it.content.isNotEmpty() }

            if (isParsed) {
                sections.forEach { sec ->
                    if (sec.content.isNotEmpty()) {
                        item {
                            val resolvedColor = when (sec.colorType) {
                                "primary" -> MaterialTheme.colorScheme.primary
                                "secondary" -> MaterialTheme.colorScheme.secondary
                                "tertiary" -> MaterialTheme.colorScheme.tertiary
                                "success" -> Color(0xFF2E7D32)
                                else -> MaterialTheme.colorScheme.primary
                            }

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag(sec.testTag),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(resolvedColor.copy(alpha = 0.08f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = sec.icon,
                                                    contentDescription = null,
                                                    tint = resolvedColor,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            Column {
                                                Text(
                                                    text = sec.title,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = sec.desc,
                                                    fontSize = 10.sp,
                                                    color = Color.Gray
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = {
                                                clipboardManager.setText(AnnotatedString(sec.content))
                                                Toast.makeText(context, "${sec.title} copied to clipboard!", Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(34.dp).testTag("copy_btn_${sec.testTag}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy Content",
                                                tint = resolvedColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f)
                                    )

                                    Text(
                                        text = sec.content,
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
                // Fallback raw block
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("raw_brand_fallback"),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Text("Unfiltered Brand Builder Kit", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }

                                IconButton(
                                    onClick = {
                                        clipboardManager.setText(AnnotatedString(result))
                                        Toast.makeText(context, "Full brand kit copied!", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy raw response", modifier = Modifier.size(16.dp))
                                }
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

            // CTA clear button
            item {
                Button(
                    onClick = { viewModel.clearBrandBuilder() },
                    modifier = Modifier.fillMaxWidth().testTag("btn_clear_brand_builder").height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Design Content on Another Milestone", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

data class BrandSection(
    val title: String,
    val desc: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val content: String,
    val colorType: String,
    val testTag: String
)

private fun parseBrandSection(text: String, prefix: String): String {
    val startIndex = text.indexOf(prefix)
    if (startIndex == -1) return ""

    val prefixes = listOf(
        "📱 LINKEDIN POST:",
        "🐦 TWITTER/X THREAD:",
        "✍️ TECH BLOG STARTER:",
        "👤 BRANDING STRATEGY:"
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
