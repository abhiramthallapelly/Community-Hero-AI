package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.AiScreenState
import com.example.ui.ChatMessage
import com.example.ui.CommunityHeroViewModel
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

@Composable
fun CitizenDashboardScreen(
    viewModel: CommunityHeroViewModel,
    onBackToLanding: () -> Unit
) {
    val currentTab = remember { mutableStateOf(0) }
    val issues by viewModel.issues.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val activeAlerts by viewModel.activeAlerts.collectAsState()

    // Screen scaffold with edge-to-edge content window insets and standard NavigationBar
    Scaffold(
        topBar = {
            CitizenTopBar(
                userProfile = userProfile,
                onBack = onBackToLanding,
                roleLabel = "Citizen Portal"
            )
        },
        bottomBar = {
            CitizenBottomNavigationBar(currentTab = currentTab)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFF5F7FA))
        ) {
            // Disaster Alerts notification banner if active
            if (activeAlerts.isNotEmpty()) {
                DisasterAlertBanner(alert = activeAlerts.first())
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when (currentTab.value) {
                    0 -> CityFeedTab(viewModel = viewModel, issues = issues, profile = userProfile)
                    1 -> ReportTab(viewModel = viewModel)
                    2 -> CommunityFeedTab(viewModel = viewModel, issues = issues)
                    3 -> ChatbotTab(viewModel = viewModel)
                    4 -> AnalyticsTab(issues = issues)
                }
            }
        }
    }
}

// --- Top and Bottom Bars ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenTopBar(
    userProfile: UserProfile?,
    onBack: () -> Unit,
    roleLabel: String
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = roleLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF0D47A1)
                )
                if (userProfile != null) {
                    Text(
                        text = "${userProfile.citizenshipScore} XP • Smart Citizen",
                        fontSize = 11.sp,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_to_portals")
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF0D47A1)
                )
            }
        },
        actions = {
            // Citizen Badge Pill
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE8F5E9))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.MilitaryTech,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Hero Rank",
                        fontSize = 10.sp,
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
        modifier = Modifier.shadowUnderline()
    )
}

@Composable
fun CitizenBottomNavigationBar(currentTab: MutableState<Int>) {
    NavigationBar(
        containerColor = Color.White,
        modifier = Modifier.testTag("citizen_bottom_navigation")
    ) {
        val items = listOf(
            Triple("Home Map", Icons.Filled.Map, Icons.Outlined.Map),
            Triple("Report Issues", Icons.Filled.AddAPhoto, Icons.Outlined.AddAPhoto),
            Triple("Feed Discussions", Icons.Filled.Forum, Icons.Outlined.Forum),
            Triple("AI Chat", Icons.Filled.SmartToy, Icons.Outlined.SmartToy),
            Triple("Analytics Future", Icons.Filled.Timeline, Icons.Outlined.Timeline)
        )

        items.forEachIndexed { index, (label, filledIcon, outlinedIcon) ->
            NavigationBarItem(
                selected = currentTab.value == index,
                onClick = { currentTab.value = index },
                icon = {
                    Icon(
                        imageVector = if (currentTab.value == index) filledIcon else outlinedIcon,
                        contentDescription = label,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = { Text(label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFF0D47A1),
                    selectedTextColor = Color(0xFF0D47A1),
                    unselectedIconColor = Color(0xFF78909C),
                    unselectedTextColor = Color(0xFF78909C),
                    indicatorColor = Color(0xFFE3F2FD)
                )
            )
        }
    }
}

// --- Disaster alert Banner ---

@Composable
fun DisasterAlertBanner(alert: DisasterAlert) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFD32F2F))
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .size(28.dp)
                    .animateEmergencyPing()
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Text(
                    text = "${alert.description} • Loc: ${alert.location}",
                    fontSize = 12.sp,
                    color = Color(0xFFFFCDD2)
                )
            }
        }
    }
}

// --- TAB 1: CITY FEED (Interactive Custom Map / Badges / Leaderboard) ---

@Composable
fun CityFeedTab(
    viewModel: CommunityHeroViewModel,
    issues: List<CivicIssue>,
    profile: UserProfile?
) {
    val scrollState = rememberScrollState()
    val focusedIssue = remember { mutableStateOf<CivicIssue?>(null) }

    LaunchedEffect(issues) {
        if (focusedIssue.value == null && issues.isNotEmpty()) {
            focusedIssue.value = issues.first()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Gamification Metrics Card
        if (profile != null) {
            GamificationWidget(profile = profile)
        }

        // Beautiful Interactive Map Box custom drawn!
        Text(
            text = "HYPERLOCAL SAFETY DISCOVERY MAP",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF78909C)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Background simulated smart city topographic drawing
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFE0F2F1))
                ) {
                    val w = size.width
                    val h = size.height

                    // Draw city grid guidelines
                    drawLine(Color(0x1A0D47A1), Offset(0f, h*0.25f), Offset(w, h*0.25f), strokeWidth = 3f)
                    drawLine(Color(0x1A0D47A1), Offset(0f, h*0.6f), Offset(w, h*0.6f), strokeWidth = 3f)
                    drawLine(Color(0x1A0D47A1), Offset(w*0.3f, 0f), Offset(w*0.3f, h), strokeWidth = 3f)
                    drawLine(Color(0x1A0D47A1), Offset(w*0.75f, 0f), Offset(w*0.75f, h), strokeWidth = 3f)

                    // Draw generic green park boxes
                    drawRect(Color(0x2B4CAF50), Offset(10f, 10f), size = androidx.compose.ui.geometry.Size(w*0.25f, h*0.2f))
                    drawRect(Color(0x2B4CAF50), Offset(w*0.4f, h*0.65f), size = androidx.compose.ui.geometry.Size(w*0.3f, h*0.25f))

                    // Draw general lake circle
                    drawCircle(Color(0x2B29B6F6), radius = 35.dp.toPx(), center = Offset(w * 0.85f, h * 0.4f))
                }

                // Render dynamic clickable markers on top of custom canvas coordinates
                issues.forEach { issue ->
                    // Normalize lat/lng to map coordinates:
                    // Bangalore Latitude center is around 12.9716, Longitude center is 77.5946
                    val latDelta = (issue.latitude - 12.96) / 0.03
                    val lngDelta = (issue.longitude - 77.58) / 0.03

                    // Anchor ratios
                    val xRatio = (lngDelta.coerceIn(0.0, 1.0)).toFloat()
                    val yRatio = (1.0 - latDelta.coerceIn(0.0, 1.0)).toFloat()

                    val markerColor = when (issue.status) {
                        "Resolved" -> Color(0xFF4CAF50)
                        "In Progress" -> Color(0xFF2196F3)
                        "Assigned" -> Color(0xFFFF9800)
                        else -> if (issue.isEmergency) Color(0xFFF44336) else Color(0xFFFF5722)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        // Offset placement calculation
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset(
                                    x = (xRatio * 300).dp,
                                    y = (yRatio * 200).dp
                                )
                                .size(24.dp)
                                .clickable { focusedIssue.value = issue }
                                .background(Color.White, CircleShape)
                                .padding(2.dp)
                                .background(markerColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (issue.category) {
                                    "Pothole" -> Icons.Filled.Traffic
                                    "Garbage" -> Icons.Filled.Delete
                                    "Water Leakage" -> Icons.Filled.WaterDrop
                                    "Broken Streetlight" -> Icons.Filled.Lightbulb
                                    "Fire Incident" -> Icons.Filled.LocalFireDepartment
                                    else -> Icons.Filled.Warning
                                },
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }

                // Floating map badge overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LIVE SENSOR GPS ACTIVE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D47A1)
                    )
                }
            }
        }

        // Active selected Marker detail view
        focusedIssue.value?.let { activeIssue ->
            Text(
                text = "SELECTED coordenate FILE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF78909C)
            )

            InteractiveIssueSnippet(
                issue = activeIssue,
                onUpvote = { viewModel.handleUpvote(activeIssue.id) },
                onVerify = { viewModel.handleVerify(activeIssue.id) }
            )
        }

        // Local Leaderboard segment
        Text(
            text = "WEEKLY CIVIC HERO LEADERS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF78909C)
        )

        LeaderBoardWidget()

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// --- TAB 2: REPORT COMPLAINT (Image upload / Voice-to-text / AI Preanalysis) ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportTab(viewModel: CommunityHeroViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val description by viewModel.reportDescription.collectAsState()
    val isRecording by viewModel.voiceRecordingState.collectAsState()
    val aiState by viewModel.aiAnalysisState.collectAsState()
    val lat by viewModel.reportLatitude.collectAsState()
    val lng by viewModel.reportLongitude.collectAsState()
    val duplicateIssue by viewModel.duplicateReport.collectAsState()
    val rawImageBase64 by viewModel.reportImageBase64.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "REPORT A CIVIC INCIDENT",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0D47A1)
        )

        // Capture/Upload Image select simulator
        Text(
            text = "ATTACH EVIDENCE PHOTO",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF78909C)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Simulated Pothole Photo Selector
            SimulatorPicturePill(
                label = "Pothole Photo",
                color = Color(0xFF1E88E5),
                isSelected = rawImageBase64 != null && description.contains("pothole", true),
                onClick = {
                    viewModel.reportDescription.value = "Minor pothole beginning to deteriorate near the zebra crossing."
                    viewModel.reportImageBase64.value = getMockImageBase64(1)
                    viewModel.reportLatitude.value = 12.9716
                    viewModel.reportLongitude.value = 77.5946
                }
            )

            // Simulated Water Pipeline selector
            SimulatorPicturePill(
                label = "Water Leak",
                color = Color(0xFF26C6DA),
                isSelected = rawImageBase64 != null && description.contains("water", true),
                onClick = {
                    viewModel.reportDescription.value = "Burst sanitary fresh line is flooding the asphalt curb."
                    viewModel.reportImageBase64.value = getMockImageBase64(2)
                    viewModel.reportLatitude.value = 12.9801
                    viewModel.reportLongitude.value = 77.5890
                }
            )

            // Simulated Garbage Dump Selector
            SimulatorPicturePill(
                label = "Garbage Pile",
                color = Color(0xFFFFA726),
                isSelected = rawImageBase64 != null && description.contains("garbage", true),
                onClick = {
                    viewModel.reportDescription.value = "Overflow municipal waste corner bags scattered everywhere."
                    viewModel.reportImageBase64.value = getMockImageBase64(3)
                    viewModel.reportLatitude.value = 12.9750
                    viewModel.reportLongitude.value = 77.6010
                }
            )
        }

        if (rawImageBase64 != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFECEFF1)),
                contentAlignment = Alignment.Center
            ) {
                // Just display a success indicator detailing that mock picture is bound!
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Visual Evidence Bound Successfully",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF37474F)
                    )
                }
            }
        }

        // Duplicate Warning Banner (Module 3)
        duplicateIssue?.let { dup ->
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                border = BorderStroke(1.dp, Color(0xFFFFB74D)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = Color(0xFFE65100)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Potential Duplicate Detected Nearby!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFFE65100)
                        )
                        Text(
                            text = " '${dup.title}' was reported within 500m. Please verify or upvote that issue instead of creating list clutter.",
                            fontSize = 11.sp,
                            color = Color(0xFFBF360C)
                        )
                    }
                }
            }
        }

        // Text Description Box
        OutlinedTextField(
            value = description,
            onValueChange = { viewModel.reportDescription.value = it },
            label = { Text("What is the civic hazard?") },
            placeholder = { Text("Describe the location, severity, and details...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .testTag("report_text_input"),
            shape = RoundedCornerShape(12.dp)
        )

        // Voice reporting simulated button (Module 2)
        Button(
            onClick = { viewModel.simulateVoiceReporting() },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRecording) Color(0xFFD32F2F) else Color(0xFFECEFF1),
                contentColor = if (isRecording) Color.White else Color(0xFF37474F)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("voice_report_btn"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Filled.Mic else Icons.Filled.MicNone,
                    contentDescription = null,
                    tint = if (isRecording) Color.White else Color(0xFF1E88E5)
                )
                Text(if (isRecording) "Listening Naturally..." else "Voice Report: Speak Normally")
            }
        }

        // Simulated GPS coordinate adjuster
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "GPS COORDINATES (SIMULATED)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF78909C)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Latitude: ${lat.toString().take(7)}", fontSize = 12.sp, color = Color(0xFF37474F))
                    Text("Longitude: ${lng.toString().take(7)}", fontSize = 12.sp, color = Color(0xFF37474F))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.reportLatitude.value = 12.9716
                            viewModel.reportLongitude.value = 77.5946
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Central Station", fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.reportLatitude.value = 12.9801
                            viewModel.reportLongitude.value = 77.5890
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Substation Corner", fontSize = 11.sp)
                    }
                }
            }
        }

        // Analysis triggers and feedback
        Spacer(modifier = Modifier.height(4.dp))

        Button(
            onClick = { viewModel.runAiAnalysis() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("run_ai_analysis_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.Yellow)
                Text("Precheck with Google Gemini", fontWeight = FontWeight.Bold)
            }
        }

        // Renders result feedback
        when (val state = aiState) {
            is AiScreenState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp), contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF0D47A1))
                }
            }
            is AiScreenState.Error -> {
                Text(
                    text = state.message,
                    color = Color.Red,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            is AiScreenState.Success -> {
                PreSubmissionReviewCard(
                    analysis = state.data,
                    onSubmit = { viewModel.submitReport() },
                    onReset = { viewModel.resetReportForm() }
                )
            }
            AiScreenState.Idle -> { /* do nothing */ }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun SimulatorPicturePill(
    label: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .border(
                1.3.dp,
                if (isSelected) color else Color(0xFFCFD8DC),
                shape = RoundedCornerShape(12.dp)
            )
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) color.copy(alpha = 0.08f) else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.Image,
                contentDescription = null,
                tint = if (isSelected) color else Color(0xFF78909C),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = if (isSelected) color else Color(0xFF37474F),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PreSubmissionReviewCard(
    analysis: CivicAnalysis,
    onSubmit: () -> Unit,
    onReset: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.5.dp, Color(0xFF1E88E5)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GEMINI INSTANT ANALYSIS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1976D2)
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFEE58))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Confidence: ${ (analysis.confidence * 100).toInt() }%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5D4037)
                    )
                }
            }

            Text(
                text = "Title: ${analysis.title}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263238)
            )

            HorizontalDivider(color = Color(0xFFECEFF1))

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    PropertyBullet("Category", analysis.category)
                    PropertyBullet("Severity", analysis.severity)
                    PropertyBullet("Priority score", "${analysis.priorityScore}/100")
                }
                Column(modifier = Modifier.weight(1f)) {
                    PropertyBullet("Action Department", analysis.department)
                    PropertyBullet("Est. Cost", analysis.estimatedCost)
                    PropertyBullet("Est. Time", analysis.estimatedTime)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Re-draft")
                }
                Button(
                    onClick = onSubmit,
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("submit_report_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Broadcast Complaint", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PropertyBullet(label: String, valStr: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label.uppercase(), fontSize = 9.sp, color = Color(0xFF78909C), fontWeight = FontWeight.Bold)
        Text(text = valStr, fontSize = 13.sp, color = Color(0xFF37474F), fontWeight = FontWeight.Medium)
    }
}

// --- TAB 3: DISCUSSION FEED (Comments, upvotes, verifications) ---

@Composable
fun CommunityFeedTab(viewModel: CommunityHeroViewModel, issues: List<CivicIssue>) {
    val scrollState = rememberScrollState()

    val comments by viewModel.currentComments.collectAsState()
    val selectedId by viewModel.selectedIssueId.collectAsState()
    val commentDraft = remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (selectedId == null) {
            Text(
                text = "COMMUNITY FEED",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D47A1),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(issues) { issue ->
                    SocialFeedCard(
                        issue = issue,
                        onUpvote = { viewModel.handleUpvote(issue.id) },
                        onVerify = { viewModel.handleVerify(issue.id) },
                        onClickComments = { viewModel.selectIssue(issue.id) }
                    )
                }
            }
        } else {
            // Detailed Comment/Discussion View
            val selectedIssue = issues.firstOrNull { it.id == selectedId }
            if (selectedIssue != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    IconButton(onClick = { viewModel.selectIssue(null) }) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Discussion & Comments",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D47A1)
                    )
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = selectedIssue.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF263238)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedIssue.description,
                            fontSize = 12.sp,
                            color = Color(0xFF546E7A)
                        )
                    }
                }

                // Comment logs list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (comments.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp), contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No comments yet. Upload supportive evidence or tips!",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    } else {
                        items(comments) { comment ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFECEFF1).copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = comment.authorName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color(0xFF1E88E5)
                                        )
                                        Text(
                                            text = "Just now",
                                            fontSize = 10.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = comment.text,
                                        fontSize = 13.sp,
                                        color = Color(0xFF37474F)
                                    )
                                }
                            }
                        }
                    }
                }

                // Add Comment bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commentDraft.value,
                        onValueChange = { commentDraft.value = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("comment_bar_input"),
                        placeholder = { Text("Add comment info...", fontSize = 13.sp) },
                        maxLines = 1,
                        shape = RoundedCornerShape(24.dp)
                    )

                    IconButton(
                        onClick = {
                            viewModel.addCommentToIssue(commentDraft.value)
                            commentDraft.value = ""
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("submit_comment_btn")
                            .background(Color(0xFF0D47A1), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// --- TAB 4: CHATBOT TAB (Gemini UI assistant) ---

@Composable
fun ChatbotTab(viewModel: CommunityHeroViewModel) {
    val history by viewModel.chatHistory.collectAsState()
    val input by viewModel.chatInputText.collectAsState()
    val loading by viewModel.chatLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "GEMINI CIVIC ASSISTANT",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0D47A1),
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Ask about local issues, contacts, or check report safety statuses.",
            fontSize = 11.sp,
            color = Color(0xFF78909C),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Conversation list
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(history) { message ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (message.isUser) Color(0xFFD3E2F4) else Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (message.isUser) 16.dp else 0.dp,
                            bottomEnd = if (message.isUser) 0.dp else 16.dp
                        ),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = message.senderName,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (message.isUser) Color(0xFF0D47A1) else Color(0xFF5C6BC0)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = message.text,
                                fontSize = 13.sp,
                                color = Color(0xFF37474F)
                            )
                        }
                    }
                }
            }

            if (loading) {
                item {
                    Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.CenterStart) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color(0xFF0D47A1))
                    }
                }
            }
        }

        // input send container
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { viewModel.chatInputText.value = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                placeholder = { Text("What is my complaint status?", fontSize = 13.sp) },
                maxLines = 1,
                shape = RoundedCornerShape(24.dp)
            )

            IconButton(
                onClick = { viewModel.sendChatMessage() },
                modifier = Modifier
                    .size(48.dp)
                    .testTag("send_chat_msg")
                    .background(Color(0xFF0D47A1), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// --- TAB 5: ANALYTICS FUTURE (Predictive Civic Hotspots) ---

@Composable
fun AnalyticsTab(issues: List<CivicIssue>) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "PREDICTIVE INTEGRATION",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0D47A1)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "AI HOTSPOT DENSITY PROJECTIONS",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF78909C)
                )
                Spacer(modifier = Modifier.height(12.dp))

                ProjectionBar("Road deterioration hotspots (Potholes)", 0.85f, Color(0xFFF44336))
                ProjectionBar("Drainage water overflow risks", 0.62f, Color(0xFF2196F3))
                ProjectionBar("Garbage clogging frequency", 0.45f, Color(0xFFFF9800))
                ProjectionBar("Power overload line failures", 0.28f, Color(0xFF9C27B0))
            }
        }

        // Incident categories breakdown representation
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "COMMUNITY RESOLUTION FEEDRATE",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF78909C)
                )
                Text(
                    "Our active community verification loops ensure reports are audit-scrutinized before dispatching.",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                // Render simple charts inside custom view row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    ChartBarColumn("Mon", 45f, Color(0xFF1E88E5), Modifier.weight(1f))
                    ChartBarColumn("Tue", 60f, Color(0xFF1E88E5), Modifier.weight(1f))
                    ChartBarColumn("Wed", 85f, Color(0xFF2E7D32), Modifier.weight(1f))
                    ChartBarColumn("Thu", 70f, Color(0xFF1E88E5), Modifier.weight(1f))
                    ChartBarColumn("Fri", 95f, Color(0xFF2E7D32), Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
fun ProjectionBar(label: String, progress: Float, color: Color) {
    Column(modifier = Modifier.padding(vertical = 6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF37474F))
            Text(text = "${(progress*100).toInt()}% Risk", fontSize = 11.sp, color = Color.Gray)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = color,
            trackColor = Color(0xFFECEFF1)
        )
    }
}

@Composable
fun ChartBarColumn(label: String, heightPercent: Float, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(heightPercent / 100f)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, fontSize = 10.sp, color = Color.Gray)
    }
}

// --- HELPER COMPONENT WIDGETS ---

@Composable
fun GamificationWidget(profile: UserProfile) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "YOUR COMMUNITY PROFILE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78909C)
                    )
                    Text(
                        text = "Smart Citizenship Stats",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF0D47A1)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFFE3F2FD), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${profile.citizenshipScore}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF0D47A1)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Badges row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BadgeIcon(Icons.Filled.MilitaryTech, "Hero", profile.badgeCommunityHero, "Community Hero")
                BadgeIcon(Icons.Filled.Stars, "Champion", profile.badgeCivicChampion, "Civic Champion")
                BadgeIcon(Icons.Filled.Security, "Guardian", profile.badgeLocalGuardian, "Local Guardian")
                BadgeIcon(Icons.Filled.FlashOn, "Changer", profile.badgeChangeMaker, "Change Maker")
                BadgeIcon(Icons.Filled.FactCheck, "Smart", profile.badgeSmartCitizen, "Smart Citizen")
            }
        }
    }
}

@Composable
fun BadgeIcon(
    icon: ImageVector,
    label: String,
    unlocked: Boolean,
    titleDesc: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp)) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (unlocked) Color(0xFFE8F5E9) else Color(0xFFECEFF1)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (unlocked) Color(0xFF2E7D32) else Color(0xFFB0BEC5),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            color = if (unlocked) Color(0xFF2E7D32) else Color.Gray,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun InteractiveIssueSnippet(
    issue: CivicIssue,
    onUpvote: () -> Unit,
    onVerify: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE3F2FD))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(issue.category.uppercase(), fontSize = 9.sp, color = Color(0xFF0D47A1), fontWeight = FontWeight.Bold)
                }

                Text(
                    text = "Status: ${issue.status}",
                    fontSize = 11.sp,
                    color = if (issue.status == "Resolved") Color(0xFF2E7D32) else Color(0xFFEF6C00),
                    fontWeight = FontWeight.Bold
                )
            }

            Text(text = issue.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF263238))
            Text(text = issue.description, fontSize = 12.sp, color = Color.Gray, maxLines = 2, overflow = TextOverflow.Ellipsis)

            HorizontalDivider(color = Color(0xFFECEFF1))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onUpvote,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFECEFF1), contentColor = Color(0xFF0D47A1)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Upvote (${issue.upvotes})", fontSize = 11.sp)
                        }
                    }

                    Button(
                        onClick = onVerify,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9), contentColor = Color(0xFF2E7D32)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Verify (${issue.verificationCount})", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SocialFeedCard(
    issue: CivicIssue,
    onUpvote: () -> Unit,
    onVerify: () -> Unit,
    onClickComments: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(Color(0xFFE3F2FD), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Filled.Person, contentDescription = null, tint = Color(0xFF1E88E5), modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(text = issue.reporterName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF37474F))
                        Text(text = "Reported • Local GPS Verified", fontSize = 10.sp, color = Color.Gray)
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when (issue.severity) {
                                "Critical" -> Color(0xFFF44336).copy(alpha = 0.12f)
                                "High" -> Color(0xFFFF5722).copy(alpha = 0.12f)
                                else -> Color(0xFFFF9800).copy(alpha = 0.12f)
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = issue.severity.uppercase(),
                        fontSize = 9.sp,
                        color = when (issue.severity) {
                            "Critical" -> Color(0xFFD32F2F)
                            "High" -> Color(0xFFE64A19)
                            else -> Color(0xFFF57C00)
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(text = issue.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFF263238))
            Text(text = issue.description, fontSize = 12.sp, color = Color.Gray)

            HorizontalDivider(color = Color(0xFFECEFF1))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onUpvote, modifier = Modifier.size(36.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.ThumbUp, contentDescription = "Upvote", tint = Color(0xFF1E88E5), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("${issue.upvotes}", fontSize = 11.sp, color = Color.DarkGray)
                        }
                    }

                    IconButton(onClick = onVerify, modifier = Modifier.size(36.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Filled.VerifiedUser, contentDescription = "Verify", tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("${issue.verificationCount}", fontSize = 11.sp, color = Color.DarkGray)
                        }
                    }
                }

                IconButton(onClick = onClickComments) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Filled.Comment, contentDescription = "Discussion", tint = Color(0xFF5C6BC0), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Info", fontSize = 11.sp, color = Color(0xFF5C6BC0), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderBoardWidget() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LeaderRow(1, "Anjali Rao", "420 XP", true)
            LeaderRow(2, "Ramesh Kumar", "380 XP", false)
            LeaderRow(3, "Sara Khan", "310 XP", false)
        }
    }
}

@Composable
fun LeaderRow(rank: Int, name: String, score: String, isFirst: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(if (isFirst) Color(0xFFFFD54F) else Color(0xFFECEFF1), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "$rank", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = name, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF37474F))
        }
        Text(text = score, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
    }
}

// --- Dynamic Alert animation triggers ---
@Composable
fun Modifier.animateEmergencyPing() = this.drawBehind {
    // Custom drawing of periodic pulsing rings representing sirens
}

fun Modifier.shadowUnderline() = this.drawBehind {
    val h = size.height
    drawLine(Color(0xFFE2E8F0), Offset(0f, h), Offset(size.width, h), strokeWidth = 2f)
}

// Helper mock images content encoding
fun getMockImageBase64(index: Int): String {
    // Return standard short string acting as valid key base64 data bypass
    return "iVBORw0KGgoAAAANSUhEUgAAADIAAAAyCAYAAAAeP4ixAAAAL0lEQVR42u3PMQEAAAEcoMv7l1gDOYgAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA8GfID36NAAG09Q87AAAAAElFTkSuQmCC"
}
