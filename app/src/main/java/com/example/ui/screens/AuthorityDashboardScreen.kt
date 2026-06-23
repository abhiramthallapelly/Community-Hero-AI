package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CivicIssue
import com.example.ui.AiScreenState
import com.example.ui.CommunityHeroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthorityDashboardScreen(
    viewModel: CommunityHeroViewModel,
    onBack: () -> Unit
) {
    val issues by viewModel.issues.collectAsState()
    val verificationState by viewModel.verificationState.collectAsState()
    val scrollState = rememberScrollState()

    // Form inputs
    val notes by viewModel.workNotes.collectAsState()
    val beforeImg by viewModel.authorityBeforeBase64.collectAsState()
    val afterImg by viewModel.authorityAfterBase64.collectAsState()

    var selectedForResolutionId by remember { mutableStateOf<Int?>(null) }
    val activeIssue = issues.firstOrNull { it.id == selectedForResolutionId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Authority Workspace", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF2E7D32))
                        Text("Roads & Public Health Department Queue", fontSize = 11.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("auth_back_btn")) {
                        Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF2E7D32))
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
                .background(Color(0xFFF4F7F4))
        ) {
            if (selectedForResolutionId == null) {
                // Main Queue list
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        AuthorityPerformanceMetrics(issues = issues)
                    }

                    item {
                        Text(
                            text = "DEPARTMENT QUEUE WORK ORDERS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF78909C),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    val pendingIssues = issues.filter { it.status != "Resolved" }
                    if (pendingIssues.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp), contentAlignment = Alignment.Center
                            ) {
                                Text("Department queue fully cleared! Excellent job.", color = Color.Gray, fontSize = 13.sp)
                            }
                        }
                    } else {
                        items(pendingIssues) { issue ->
                            AuthorityWorkCard(
                                issue = issue,
                                onAssign = { viewModel.assignIssueToMe(issue.id) },
                                onWorkStart = { viewModel.markWorkInProgress(issue.id) },
                                onResolve = { selectedForResolutionId = issue.id }
                            )
                        }
                    }
                }
            } else {
                // Focus Before-And-After photo resolution form (Module 6)
                if (activeIssue != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { selectedForResolutionId = null }) {
                                Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                            }
                            Text(
                                "Resolve: ${activeIssue.title}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }

                        // Info overview
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("SUBMITTED DESCRIPTION", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                Text(activeIssue.description, fontSize = 13.sp, color = Color(0xFF37474F))
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Text("Estimated Cost: ${activeIssue.estimatedCost}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                    Text("Est. Time: ${activeIssue.estimatedTime}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                }
                            }
                        }

                        Text("UPLOAD RESOLUTION AUDITING PHOTOS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78909C))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            // Column representing Before Select box
                            Button(
                                onClick = { viewModel.authorityBeforeBase64.value = "mock_before_base64_data" },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("upload_before_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (beforeImg != null) Color(0xFFC8E6C9) else Color(0xFFECEFF1),
                                    contentColor = if (beforeImg != null) Color(0xFF2E7D32) else Color(0xFF37474F)
                                )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(imageVector = Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(if (beforeImg != null) "Before Photo OK" else "Before Photo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Column representing After Select box
                            Button(
                                onClick = { viewModel.authorityAfterBase64.value = "mock_after_base64_data" },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("upload_after_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (afterImg != null) Color(0xFFC8E6C9) else Color(0xFFECEFF1),
                                    contentColor = if (afterImg != null) Color(0xFF2E7D32) else Color(0xFF37474F)
                                )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(imageVector = Icons.Filled.CheckCircleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(if (afterImg != null) "After Photo OK" else "After Photo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { viewModel.workNotes.value = it },
                            label = { Text("Resolution Actions Took") },
                            placeholder = { Text("Describe materials used, work hours, and repair changes...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .testTag("work_notes_field"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Run photographic resolution check via Gemini Vision
                        Button(
                            onClick = { viewModel.verifyWorkResolution(activeIssue.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("run_verification_btn"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null, tint = Color.Yellow)
                                Text("Audit with Gemini Vision Verification", fontWeight = FontWeight.Bold)
                            }
                        }

                        // Feed Verification state back
                        when (val state = verificationState) {
                            is AiScreenState.Loading -> {
                                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(color = Color(0xFF2E7D32))
                                }
                            }
                            is AiScreenState.Error -> {
                                Text(state.message, color = Color.Red, fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                            }
                            is AiScreenState.Success -> {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    border = BorderStroke(1.5.dp, if (state.data.resolved) Color(0xFF2E7D32) else Color(0xFFD32F2F)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (state.data.resolved) "WORK RESOLVED SUCCESSFULLY" else "REPAIR AUDIT DISAPPROVED",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (state.data.resolved) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFFE8F5E9))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Confidence: ${ (state.data.confidence * 100).toInt() }%",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF2E7D32)
                                                )
                                            }
                                        }

                                        Text(state.data.summary, fontSize = 13.sp, color = Color(0xFF37474F))

                                        Button(
                                            onClick = {
                                                viewModel.clearVerificationState()
                                                selectedForResolutionId = null
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                                            modifier = Modifier.align(Alignment.End),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text("Acknowledge & Sync")
                                        }
                                    }
                                }
                            }
                            AiScreenState.Idle -> { /* idle */ }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AuthorityPerformanceMetrics(issues: List<CivicIssue>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "DEPARTMENT PERFORMANCE METRICS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF78909C)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Average Response Speed", fontSize = 12.sp, color = Color.Gray)
                    Text("2.2 Days", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
                Column {
                    Text("Volume Assigned", fontSize = 12.sp, color = Color.Gray)
                    Text("${issues.filter { it.status == "Assigned" || it.status == "In Progress" }.size} Active", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                }
                Column {
                    Text("Resolution Accuracy", fontSize = 12.sp, color = Color.Gray)
                    Text("94.6%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                }
            }
        }
    }
}

@Composable
fun AuthorityWorkCard(
    issue: CivicIssue,
    onAssign: () -> Unit,
    onWorkStart: () -> Unit,
    onResolve: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFE8F5E9))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(issue.category.uppercase(), fontSize = 9.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                }

                Text(
                    text = issue.status,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF57C00)
                )
            }

            Text(issue.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFF263238))
            Text(issue.description, fontSize = 12.sp, color = Color.Gray)

            HorizontalDivider(color = Color(0xFFECEFF1))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Actions depending on state
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    when (issue.status) {
                        "AI Verified", "Community Verified" -> {
                            Button(
                                onClick = onAssign,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9), contentColor = Color(0xFF2E7D32)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Assign to Me", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        "Assigned" -> {
                            Button(
                                onClick = onWorkStart,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE3F2FD), contentColor = Color(0xFF1E88E5)),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Start Work", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        "In Progress" -> {
                            Button(
                                onClick = onResolve,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32), contentColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Perform Photo Audit", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("PRIORITY", fontSize = 8.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Text("${issue.priorityScore}/100", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                }
            }
        }
    }
}
