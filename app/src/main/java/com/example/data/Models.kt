package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "civic_issues")
data class CivicIssue(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // e.g., "Pothole", "Garbage", "Water Leakage"
    val severity: String, // "Low", "Medium", "High", "Critical"
    val confidence: Float, // 0.0f - 1.0f
    val priorityScore: Int, // 1 - 100
    val department: String, // e.g., "Road Maintenance", "Public Health"
    val estimatedCost: String, // e.g., "$150"
    val estimatedTime: String, // e.g., "3 Days"
    val latitude: Double,
    val longitude: Double,
    val status: String, // "Reported", "AI Verified", "Community Verified", "Assigned", "In Progress", "Resolved"
    val upvotes: Int = 0,
    val verificationCount: Int = 0,
    val reporterName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUrl: String? = null,
    val afterImageUrl: String? = null,
    val resolutionNotes: String? = null,
    val resolutionConfidence: Float? = null,
    val isEmergency: Boolean = false
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val issueId: Int,
    val authorName: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "disaster_alerts")
data class DisasterAlert(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "Flood", "Fire", "Building Collapse", "Fallen Tree", "Road Blockage"
    val title: String,
    val description: String,
    val location: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val citizenshipScore: Int = 45, // starts with some default score
    val reportsSubmitted: Int = 3,
    val verificationsDone: Int = 5,
    val resolutionsCompleted: Int = 0,
    val badgeCommunityHero: Boolean = true,
    val badgeCivicChampion: Boolean = false,
    val badgeLocalGuardian: Boolean = true,
    val badgeChangeMaker: Boolean = false,
    val badgeSmartCitizen: Boolean = true
)
