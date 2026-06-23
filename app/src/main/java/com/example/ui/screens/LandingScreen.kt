package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.UserRole

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LandingScreen(
    onRoleSelected: (UserRole) -> Unit,
    totalReportsCount: Int,
    resolvedReportsCount: Int,
    citizenshipPoints: Int
) {
    val scrollState = rememberScrollState()

    // Animation trigger for loading
    var isLaunched by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isLaunched = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF9FAFC))
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // App Logo & Header
        AnimatedVisibility(
            visible = isLaunched,
            enter = fadeIn(animationSpec = tween(600)) + expandVertically()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1E88E5), Color(0xFF0D47A1))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalActivity,
                        contentDescription = "Logo",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Community Hero AI",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0D47A1),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "AI-Powered Hyperlocal Civic Intelligence",
                    fontSize = 14.sp,
                    color = Color(0xFF5C6BC0),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Custom Decorative Drawing (Fallback for Hero Image)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFE3F2FD), Color(0xFFBBDEFB)),
                        radius = 400f
                    )
                )
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationCity,
                    contentDescription = null,
                    tint = Color(0xFF0D47A1),
                    modifier = Modifier.size(72.dp)
                )
                Column {
                    Text(
                        text = "Smart-City Hub",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D47A1),
                        fontSize = 20.sp
                    )
                    Text(
                        text = "Empowering citizens to report hazards, track departmental speeds, and resolve local bugs.",
                        fontSize = 12.sp,
                        color = Color(0xFF1565C0),
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Statistics Cards
        Text(
            text = "PLATFORM METRICS",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF78909C),
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = "Reported",
                value = "$totalReportsCount",
                icon = Icons.Filled.Warning,
                color = Color(0xFF0D47A1),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Resolved",
                value = "$resolvedReportsCount",
                icon = Icons.Filled.CheckCircle,
                color = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
            StatCard(
                title = "Citizen score",
                value = "$citizenshipPoints XP",
                icon = Icons.Filled.MilitaryTech,
                color = Color(0xFFEF6C00),
                modifier = Modifier.weight(1.2f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Choose Role Segment
        Text(
            text = "SELECT WORKSPACE PORTAL",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF78909C),
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(10.dp))

        PortalRoleCard(
            title = "Citizen Portal",
            desc = "Report community bugs, chat with Gemini AI, and earn community reward badges.",
            icon = Icons.Filled.HowToVote,
            accentColor = Color(0xFF1E88E5),
            testTag = "citizen_portal_btn",
            onClick = { onRoleSelected(UserRole.CITIZEN) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        PortalRoleCard(
            title = "Municipal Authority",
            desc = "Inspect assigned issues, perform before/after photographic repairs, and obtain Gemini audits.",
            icon = Icons.Filled.Engineering,
            accentColor = Color(0xFF43A047),
            testTag = "authority_portal_btn",
            onClick = { onRoleSelected(UserRole.AUTHORITY) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        PortalRoleCard(
            title = "Global Administrator",
            desc = "Analyze departmental dashboards, monitor metrics, and dispatch critical disaster alerts.",
            icon = Icons.Filled.AdminPanelSettings,
            accentColor = Color(0xFFE53935),
            testTag = "admin_portal_btn",
            onClick = { onRoleSelected(UserRole.ADMIN) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        // AI Feature Showcase
        Text(
            text = "AI-POWERED civic MODULES",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF78909C),
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(8.dp))

        AiModuleRow(Icons.Filled.Visibility, "Vision Analysis", "Auto-extracts severity, cost, time & safety department.")
        AiModuleRow(Icons.Filled.Mic, "Voice Reporter", "Convert spoken descriptions into fully structure files.")
        AiModuleRow(Icons.Filled.Compare, "Before & After", "AI compares photo pairs to verify resolution trust.")
        AiModuleRow(Icons.Filled.Forum, "Civic Chatbot", "Conversational track and info queries.")

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF263238)
            )
            Text(
                text = title,
                fontSize = 11.sp,
                color = Color(0xFF78909C),
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun PortalRoleCard(
    title: String,
    desc: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF263238)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = desc,
                    fontSize = 12.sp,
                    color = Color(0xFF546E7A),
                    lineHeight = 16.sp
                )
            }

            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFB0BEC5),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun AiModuleRow(
    icon: ImageVector,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF5C6BC0),
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF37474F)
            )
            Text(
                text = desc,
                fontSize = 11.sp,
                color = Color(0xFF78909C)
            )
        }
    }
}
