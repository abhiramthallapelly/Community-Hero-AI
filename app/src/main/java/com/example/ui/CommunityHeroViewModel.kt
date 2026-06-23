package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class UserRole {
    CITIZEN,
    AUTHORITY,
    ADMIN
}

data class ChatMessage(
    val senderName: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class CommunityHeroViewModel(
    application: Application,
    private val repository: CivicIssueRepository,
    private val geminiService: GeminiService
) : AndroidViewModel(application) {

    // --- Active User Context ---
    private val _currentRole = MutableStateFlow(UserRole.CITIZEN)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    fun switchRole(role: UserRole) {
        _currentRole.value = role
    }

    // --- State Observables from DB ---
    val issues: StateFlow<List<CivicIssue>> = repository.allIssues
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeAlerts: StateFlow<List<DisasterAlert>> = repository.activeAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Issue Detail Comments Support ---
    private val _selectedIssueId = MutableStateFlow<Int?>(null)
    val selectedIssueId: StateFlow<Int?> = _selectedIssueId.asStateFlow()

    val currentComments: StateFlow<List<Comment>> = _selectedIssueId
        .flatMapLatest { id ->
            if (id != null) repository.getComments(id) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectIssue(id: Int?) {
        _selectedIssueId.value = id
    }

    // --- Reporting Form State ---
    val reportDescription = MutableStateFlow("")
    val reportImageBase64 = MutableStateFlow<String?>(null)
    val reportImageBitmap = MutableStateFlow<Bitmap?>(null)
    val reportLatitude = MutableStateFlow(12.9716) // Default coordinate city center
    val reportLongitude = MutableStateFlow(77.5946)
    val voiceRecordingState = MutableStateFlow(false) // Speak indicators

    // AI vision analysis before submission states
    private val _aiAnalysisState = MutableStateFlow<AiScreenState<CivicAnalysis>>(AiScreenState.Idle)
    val aiAnalysisState: StateFlow<AiScreenState<CivicAnalysis>> = _aiAnalysisState.asStateFlow()

    // --- Duplicate Check State ---
    private val _duplicateReport = MutableStateFlow<CivicIssue?>(null)
    val duplicateReport: StateFlow<CivicIssue?> = _duplicateReport.asStateFlow()

    // --- Conversational Assistant Chat State ---
    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("Community AI", "Hi! I'm your local smart-city intelligence system. Ask me to track your complaints, view active coordinate hotspots, or list contact numbers.", false)
    ))
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory.asStateFlow()
    val chatInputText = MutableStateFlow("")
    val chatLoading = MutableStateFlow(false)

    // --- Authority Work Order States ---
    val workNotes = MutableStateFlow("")
    val authorityBeforeBase64 = MutableStateFlow<String?>(null)
    val authorityAfterBase64 = MutableStateFlow<String?>(null)
    val authorityBeforeBitmap = MutableStateFlow<Bitmap?>(null)
    val authorityAfterBitmap = MutableStateFlow<Bitmap?>(null)

    private val _verificationState = MutableStateFlow<AiScreenState<ResolutionVerification>>(AiScreenState.Idle)
    val verificationState: StateFlow<AiScreenState<ResolutionVerification>> = _verificationState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.populateInitialData()
        }

        // Auto-trigger geographical duplicate check when latitude/longitude or details adjust
        combine(reportLatitude, reportLongitude, issues) { lat, lng, list ->
            findGeoDuplicate(lat, lng, list)
        }.onEach { match ->
            _duplicateReport.value = match
        }.launchIn(viewModelScope)
    }

    // --- Business Logic Operations ---

    fun runAiAnalysis() {
        val desc = reportDescription.value
        val base64 = reportImageBase64.value
        if (desc.isBlank()) {
            _aiAnalysisState.value = AiScreenState.Error("Please enter a short description of the problem first.")
            return
        }

        _aiAnalysisState.value = AiScreenState.Loading
        viewModelScope.launch {
            try {
                val result = geminiService.analyzeCivicIssue(desc, base64)
                _aiAnalysisState.value = AiScreenState.Success(result)
            } catch (e: Exception) {
                _aiAnalysisState.value = AiScreenState.Error(e.message ?: "Failed to analyze.")
            }
        }
    }

    fun submitReport() {
        val analysis = (_aiAnalysisState.value as? AiScreenState.Success<CivicAnalysis>)?.data ?: return
        viewModelScope.launch {
            val isUrgent = analysis.severity == "Critical"
            val newIssue = CivicIssue(
                title = analysis.title,
                description = reportDescription.value,
                category = analysis.category,
                severity = analysis.severity,
                confidence = analysis.confidence,
                priorityScore = analysis.priorityScore,
                department = analysis.department,
                estimatedCost = analysis.estimatedCost,
                estimatedTime = analysis.estimatedTime,
                latitude = reportLatitude.value,
                longitude = reportLongitude.value,
                status = "AI Verified",
                upvotes = 1,
                verificationCount = 0,
                reporterName = "Smart Citizen",
                imageUrl = reportImageBase64.value,
                isEmergency = isUrgent
            )

            repository.insertIssue(newIssue)

            // If severity is critical, automatically trigger public Disaster alert!
            if (isUrgent) {
                repository.addDisasterAlert(
                    DisasterAlert(
                        type = when (analysis.category) {
                            "Fire Incident" -> "Fire"
                            "Flooding" -> "Flood"
                            "Fallen Tree" -> "Fallen Tree"
                            else -> "Road Blockage"
                        },
                        title = "EMERGENCY: " + analysis.title,
                        description = reportDescription.value,
                        location = "Lat: ${reportLatitude.value.toString().take(7)}, Lng: ${reportLongitude.value.toString().take(7)}"
                    )
                )
            }

            // Clear draft state
            resetReportForm()
        }
    }

    fun resetReportForm() {
        reportDescription.value = ""
        reportImageBase64.value = null
        reportImageBitmap.value = null
        _aiAnalysisState.value = AiScreenState.Idle
        _duplicateReport.value = null
    }

    fun simulateVoiceReporting() {
        voiceRecordingState.value = true
        viewModelScope.launch {
            kotlinx.coroutines.delay(2000) // Simulating spoken duration
            voiceRecordingState.value = false
            reportDescription.value = "A large pothole has opened up next to the bus stop corner, leaking mud onto the road."
            runAiAnalysis()
        }
    }

    fun handleUpvote(issueId: Int) {
        viewModelScope.launch {
            repository.upvoteIssue(issueId)
        }
    }

    fun handleVerify(issueId: Int) {
        viewModelScope.launch {
            repository.verifyIssue(issueId)
        }
    }

    fun addCommentToIssue(text: String) {
        val issueId = _selectedIssueId.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addComment(
                Comment(
                    issueId = issueId,
                    authorName = "Smart Citizen",
                    text = text
                )
            )
        }
    }

    // --- Authority Actions ---

    fun verifyWorkResolution(issueId: Int) {
        val before = authorityBeforeBase64.value ?: ""
        val after = authorityAfterBase64.value ?: ""
        val notes = workNotes.value

        if (before.isEmpty() || after.isEmpty()) {
            _verificationState.value = AiScreenState.Error("Please upload both Before and After work photos.")
            return
        }

        _verificationState.value = AiScreenState.Loading
        viewModelScope.launch {
            try {
                val response = geminiService.verifyRepair(before, after)
                _verificationState.value = AiScreenState.Success(response)

                if (response.resolved) {
                    repository.updateIssueStatus(
                        issueId = issueId,
                        newStatus = "Resolved",
                        notes = notes,
                        afterImage = after,
                        resConfidence = response.confidence
                    )
                } else {
                    repository.updateIssueStatus(
                        issueId = issueId,
                        newStatus = "In Progress",
                        notes = "Resolution verification flagged. Audit message: ${response.summary}",
                        afterImage = null,
                        resConfidence = 0.0f
                    )
                }
            } catch (e: Exception) {
                _verificationState.value = AiScreenState.Error(e.message ?: "Failed verification.")
            }
        }
    }

    fun assignIssueToMe(issueId: Int) {
        viewModelScope.launch {
            repository.updateIssueStatus(issueId, "Assigned")
        }
    }

    fun markWorkInProgress(issueId: Int) {
        viewModelScope.launch {
            repository.updateIssueStatus(issueId, "In Progress")
        }
    }

    fun clearVerificationState() {
        _verificationState.value = AiScreenState.Idle
        workNotes.value = ""
        authorityBeforeBase64.value = null
        authorityAfterBase64.value = null
        authorityBeforeBitmap.value = null
        authorityAfterBitmap.value = null
    }

    // --- Conversational Chat Assistant ---

    fun sendChatMessage() {
        val text = chatInputText.value
        if (text.isBlank()) return

        val userMsg = ChatMessage("Citizen", text, true)
        _chatHistory.value = _chatHistory.value + userMsg
        chatInputText.value = ""
        chatLoading.value = true

        viewModelScope.launch {
            // Gather context on active issues submitted
            val activeIssueSummary = issues.value.take(5).joinToString("\n") { issue ->
                "- ID:${issue.id} title:\"${issue.title}\" category:\"${issue.category}\" status:\"${issue.status}\" dept:\"${issue.department}\" severity:\"${issue.severity}\""
            }
            val systemContext = "The citizen is interacting in Community Hero AI. Below are the local issues currently registered in safety database:\n$activeIssueSummary\n" +
                    "Also, the user's citizenship score is ${userProfile.value?.citizenshipScore ?: 45}."

            val aiAnswer = geminiService.chatCivicAssistant(_chatHistory.value.takeLast(10), systemContext)
            _chatHistory.value = _chatHistory.value + ChatMessage("Community AI", aiAnswer, false)
            chatLoading.value = false
        }
    }

    // --- Disaster Alert Dispatcher (Admin Role) ---

    fun dispatchDisasterAlert(type: String, title: String, description: String, location: String) {
        viewModelScope.launch {
            repository.addDisasterAlert(
                DisasterAlert(
                    type = type,
                    title = title,
                    description = description,
                    location = location
                )
            )
        }
    }

    fun dismissDisasterAlert(alertId: Int) {
        viewModelScope.launch {
            repository.dismissAlert(alertId)
        }
    }

    // Helper: Geographical proximity duplicate checker (e.g. within ~500 meters)
    private fun findGeoDuplicate(lat: Double, lng: Double, activeIssues: List<CivicIssue>): CivicIssue? {
        val tolerance = 0.005 // roughly ~500 meters delta
        return activeIssues.firstOrNull { issue ->
            kotlin.math.abs(issue.latitude - lat) < tolerance &&
                    kotlin.math.abs(issue.longitude - lng) < tolerance &&
                    issue.status != "Resolved"
        }
    }
}

// Simple state wrapper for loading, error, success responses
sealed class AiScreenState<out T> {
    object Idle : AiScreenState<Nothing>()
    object Loading : AiScreenState<Nothing>()
    data class Success<T>(val data: T) : AiScreenState<T>()
    data class Error(val message: String) : AiScreenState<Nothing>()
}

class CommunityHeroViewModelFactory(
    private val application: Application,
    private val repository: CivicIssueRepository,
    private val geminiService: GeminiService
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CommunityHeroViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CommunityHeroViewModel(application, repository, geminiService) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
