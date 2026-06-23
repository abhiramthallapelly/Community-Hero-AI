package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class CivicIssueRepository(private val dao: CivicIssueDao) {

    val allIssues: Flow<List<CivicIssue>> = dao.getAllIssues()
    val activeAlerts: Flow<List<DisasterAlert>> = dao.getActiveAlerts()
    val userProfile: Flow<UserProfile?> = dao.getUserProfile()

    fun getIssue(id: Int): Flow<CivicIssue?> = dao.getIssueById(id)
    suspend fun getIssueSync(id: Int): CivicIssue? = dao.getIssueByIdSync(id)
    fun getComments(issueId: Int): Flow<List<Comment>> = dao.getCommentsForIssue(issueId)

    suspend fun insertIssue(issue: CivicIssue): Long {
        val id = dao.insertIssue(issue)
        // Adjust points for reporting an issue
        addPoints(10, reporting = true)
        return id
    }

    suspend fun addComment(comment: Comment): Long {
        val id = dao.insertComment(comment)
        // Adjust points for uploading evidence / adding comments
        addPoints(10)
        return id
    }

    suspend fun verifyIssue(issueId: Int) {
        val issue = dao.getIssueByIdSync(issueId)
        if (issue != null) {
            val updated = issue.copy(
                verificationCount = issue.verificationCount + 1,
                status = if (issue.status == "Reported" || issue.status == "AI Verified") "Community Verified" else issue.status
            )
            dao.updateIssue(updated)
            // Adjust points for verifying an issue
            addPoints(5, verification = true)
        }
    }

    suspend fun upvoteIssue(issueId: Int) {
        val issue = dao.getIssueByIdSync(issueId)
        if (issue != null) {
            val updated = issue.copy(upvotes = issue.upvotes + 1)
            dao.updateIssue(updated)
        }
    }

    suspend fun updateIssueStatus(issueId: Int, newStatus: String, notes: String? = null, afterImage: String? = null, resConfidence: Float? = null) {
        val issue = dao.getIssueByIdSync(issueId)
        if (issue != null) {
            val updated = issue.copy(
                status = newStatus,
                resolutionNotes = notes ?: issue.resolutionNotes,
                afterImageUrl = afterImage ?: issue.afterImageUrl,
                resolutionConfidence = resConfidence ?: issue.resolutionConfidence
            )
            dao.updateIssue(updated)
            if (newStatus == "Resolved") {
                // Adjust points for successful resolution
                addPoints(20, resolution = true)
            }
        }
    }

    suspend fun addDisasterAlert(alert: DisasterAlert): Long {
        return dao.insertAlert(alert)
    }

    suspend fun dismissAlert(alertId: Int) {
        dao.dismissAlert(alertId)
    }

    suspend fun populateInitialData() {
        // Initialize simple user profile if missing
        val existingProfile = dao.getUserProfile().firstOrNull()
        if (existingProfile == null) {
            val defaultProfile = UserProfile(
                id = 1,
                citizenshipScore = 40,
                reportsSubmitted = 2,
                verificationsDone = 4,
                resolutionsCompleted = 0
            )
            dao.insertUserProfile(defaultProfile)
        }

        // Initialize with default mock issues for first-load smartcity dashboard
        val existingIssues = dao.getAllIssues().firstOrNull()
        if (existingIssues.isNullOrEmpty()) {
            val defaultIssues = listOf(
                CivicIssue(
                    title = "Deep pothole dangerous for scooters",
                    description = "A massive pothole has opened up right near the central metro station bus stop. It is extremely hazardous for motorcycle riders at night.",
                    category = "Pothole",
                    severity = "High",
                    confidence = 0.96f,
                    priorityScore = 88,
                    department = "Road Maintenance",
                    estimatedCost = "₹15,000",
                    estimatedTime = "3 Days",
                    latitude = 12.9716,
                    longitude = 77.5946,
                    status = "AI Verified",
                    upvotes = 34,
                    verificationCount = 4,
                    reporterName = "Anjali Rao"
                ),
                CivicIssue(
                    title = "Illegal garbage dumping corner",
                    description = "Commercial waste has accumulated near Sector 4 public park. Strong odor spreading and stray dogs tearing up garbage bags.",
                    category = "Garbage",
                    severity = "Medium",
                    confidence = 0.94f,
                    priorityScore = 56,
                    department = "Public Health",
                    estimatedCost = "₹3,500",
                    estimatedTime = "1 Day",
                    latitude = 12.9750,
                    longitude = 77.6010,
                    status = "Assigned",
                    upvotes = 18,
                    verificationCount = 2,
                    reporterName = "Ramesh Kumar"
                ),
                CivicIssue(
                    title = "Burst fresh water main line",
                    description = "Water is bubbling up constantly next to the power substation corner. Hundreds of gallons of drinking water being wasted.",
                    category = "Water Leakage",
                    severity = "High",
                    confidence = 0.98f,
                    priorityScore = 92,
                    department = "Water & Sewerage",
                    estimatedCost = "₹25,000",
                    estimatedTime = "2 Days",
                    latitude = 12.9801,
                    longitude = 77.5890,
                    status = "In Progress",
                    upvotes = 42,
                    verificationCount = 8,
                    reporterName = "Sara Khan",
                    isEmergency = true
                ),
                CivicIssue(
                    title = "Broken streetlight blinking",
                    description = "The main street pole pole-22 lamp is completely failing and blinking like a strobe light. Makes the sidewalk very unsafe at night.",
                    category = "Broken Streetlight",
                    severity = "Low",
                    confidence = 0.91f,
                    priorityScore = 32,
                    department = "Power & Electricity",
                    estimatedCost = "₹1,200",
                    estimatedTime = "1 Day",
                    latitude = 12.9680,
                    longitude = 77.5990,
                    status = "Resolved",
                    upvotes = 10,
                    verificationCount = 1,
                    reporterName = "John Doe",
                    afterImageUrl = "resolved_simulated",
                    resolutionNotes = "Replaced sodium lamp bulb with high efficiency LED lamp.",
                    resolutionConfidence = 0.95f
                )
            )

            for (issue in defaultIssues) {
                dao.insertIssue(issue)
            }
        }
    }

    private suspend fun addPoints(points: Int, reporting: Boolean = false, verification: Boolean = false, resolution: Boolean = false) {
        val currentProfile = dao.getUserProfile().firstOrNull() ?: UserProfile()
        val nextPoints = currentProfile.citizenshipScore + points
        val nextReports = if (reporting) currentProfile.reportsSubmitted + 1 else currentProfile.reportsSubmitted
        val nextVerifications = if (verification) currentProfile.verificationsDone + 1 else currentProfile.verificationsDone
        val nextResolutions = if (resolution) currentProfile.resolutionsCompleted + 1 else currentProfile.resolutionsCompleted

        val updated = currentProfile.copy(
            citizenshipScore = nextPoints,
            reportsSubmitted = nextReports,
            verificationsDone = nextVerifications,
            resolutionsCompleted = nextResolutions,
            badgeCommunityHero = nextPoints >= 10,
            badgeCivicChampion = nextPoints >= 80,
            badgeLocalGuardian = nextVerifications >= 5,
            badgeChangeMaker = nextResolutions >= 2,
            badgeSmartCitizen = nextReports >= 3
        )
        dao.insertUserProfile(updated)
    }
}
