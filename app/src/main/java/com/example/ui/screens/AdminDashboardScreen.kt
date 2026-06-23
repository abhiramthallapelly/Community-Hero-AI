package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CivicIssue
import com.example.data.DisasterAlert
import com.example.ui.CommunityHeroViewModel

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: CommunityHeroViewModel,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val issues by viewModel.issues.collectAsState()
    val activeAlerts by viewModel.activeAlerts.collectAsState()

    // Dispatcher states
    val alertTitle = remember { mutableStateOf("") }
    val alertDesc = remember { mutableStateOf("") }
    val alertLocation = remember { mutableStateOf("") }
    val alertType = remember { mutableStateOf("Flood") } // Default

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Global Admin Panel", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFFE53935))
                        Text("Smart City Orchestrator & Health", fontSize = 11.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_btn")) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFFE53935))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                modifier = Modifier.shadowUnderline()
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFFCF8F8))
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Stats Hub
            AdminInsightsStats(issues = issues)

            // Platform health analytics
            Text("PLATFORM SERVICES TELEMETRY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78909C))

            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlatformTelemetryBar("Gemini API REST gateway", 0.98f, Color(0xFF4CAF50))
                    PlatformTelemetryBar("Local SQLite database persistence", 1.0f, Color(0xFF4CAF50))
                    PlatformTelemetryBar("Emergency broadcast cellular dispatch", 0.96f, Color(0xFF4CAF50))
                }
            }

            // Department speed meters
            Text("DEPARTMENT PERFORMANCE RATINGS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78909C))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DepartmentMetricRow("Road Maintenance", "1.8 Days to Resolve", Color(0xFF1E88E5))
                    DepartmentMetricRow("Public Health & Garbage", "0.9 Days to Resolve", Color(0xFF43A047))
                    DepartmentMetricRow("Water & Sewerage", "1.4 Days to Resolve", Color(0xFF26C6DA))
                    DepartmentMetricRow("Power Supply Authority", "2.1 Days to Resolve", Color(0xFFEF6C00))
                }
            }

            // Critical dispatch form
            Text("DISPATCH CRITICAL DISASTER ALERT", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78909C))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, Color(0xFFE53935).copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Broadcast Immediate Crisis Siren Alert",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE53935),
                        fontSize = 14.sp
                    )
                    Text(
                        "This will bypass all department queues and trigger a red warning card on all citizens' screen feeds.",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    // Alert Choice row
                    Text("ALERT TYPE", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Flood", "Fire", "Collapse", "Blockage").forEach { type ->
                            val selected = alertType.value == type
                            Box(
                                modifier = Modifier
                                    .border(
                                        1.3.dp,
                                        if (selected) Color(0xFFE53935) else Color(0xFFCFD8DC),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) Color(0xFFFFEBEE) else Color.White)
                                    .clickable { alertType.value = type }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = type,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color(0xFFE53935) else Color(0xFF37474F)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = alertTitle.value,
                        onValueChange = { alertTitle.value = it },
                        label = { Text("Crisis Siren Title") },
                        placeholder = { Text("e.g. Extreme Flash Floods in Sector 5") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_alert_title"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = alertDesc.value,
                        onValueChange = { alertDesc.value = it },
                        label = { Text("Crisis Description & Warning") },
                        placeholder = { Text("e.g. Heavy cloudburst burst water lines. Avoid transit near underpass.") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_alert_desc"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = alertLocation.value,
                        onValueChange = { alertLocation.value = it },
                        label = { Text("Impacted Area Coordinates") },
                        placeholder = { Text("e.g. Underpass Road, West Central Sector") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_alert_location"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = {
                            if (alertTitle.value.isNotBlank() && alertDesc.value.isNotBlank()) {
                                viewModel.dispatchDisasterAlert(
                                    type = alertType.value,
                                    title = "CRITICAL BROADCAST: " + alertTitle.value,
                                    description = alertDesc.value,
                                    location = alertLocation.value
                                )
                                // Clear inputs
                                alertTitle.value = ""
                                alertDesc.value = ""
                                alertLocation.value = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("dispatch_alert_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Filled.Campaign, contentDescription = null, tint = Color.White)
                            Text("Broadcast Crisis Blast Notification", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // List of currently active Disaster Alerts
            if (activeAlerts.isNotEmpty()) {
                Text("ACTIVE BROADCAST SIRENS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78909C))

                activeAlerts.forEach { alert ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        border = BorderStroke(1.dp, Color(0xFFFFCDD2))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(alert.title, fontWeight = FontWeight.Bold, color = Color(0xFFC62828), fontSize = 13.sp)
                                Text("${alert.description} • ${alert.location}", fontSize = 11.sp, color = Color.Gray)
                            }

                            IconButton(
                                onClick = { viewModel.dismissDisasterAlert(alert.id) },
                                modifier = Modifier
                                    .testTag("dismiss_alert_btn_${alert.id}")
                                    .background(Color.White, CircleShape)
                                    .size(24.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Close, contentDescription = null, tint = Color.Red, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun AdminInsightsStats(issues: List<CivicIssue>) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("GLOBAL PERFORMANCE PORTFOLIO", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78909C))
            Spacer(modifier = Modifier.height(12.dp))

            val totCount = issues.size
            val solvedCount = issues.filter { it.status == "Resolved" }.size
            val pendingCount = totCount - solvedCount
            val resRate = if (totCount > 0) (solvedCount.toFloat() / totCount.toFloat() * 100).toInt() else 100

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Aggregate Resolved", fontSize = 11.sp, color = Color.Gray)
                    Text("$solvedCount Problems", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                }
                Column {
                    Text("Incident volume", fontSize = 11.sp, color = Color.Gray)
                    Text("$totCount Enrolled", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E88E5))
                }
                Column {
                    Text("Platform SpeedRate", fontSize = 11.sp, color = Color.Gray)
                    Text("$resRate% Resolved", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
            }
        }
    }
}

@Composable
fun PlatformTelemetryBar(label: String, score: Float, color: Color) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF37474F))
            Text("${(score*100).toInt()}% uptime", fontSize = 11.sp, color = color, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(progress = score, color = color, trackColor = Color(0xFFECEFF1), modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(CircleShape))
    }
}

@Composable
fun DepartmentMetricRow(deptName: String, valueStr: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape))
            Spacer(modifier = Modifier.width(8.dp))
            Text(deptName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF37474F))
        }
        Text(valueStr, fontSize = 12.sp, color = Color.Gray)
    }
}
