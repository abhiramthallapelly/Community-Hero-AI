package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CivicIssueDao {

    // --- Civic Issues ---
    @Query("SELECT * FROM civic_issues ORDER BY timestamp DESC")
    fun getAllIssues(): Flow<List<CivicIssue>>

    @Query("SELECT * FROM civic_issues WHERE id = :id")
    fun getIssueById(id: Int): Flow<CivicIssue?>

    @Query("SELECT * FROM civic_issues WHERE id = :id")
    suspend fun getIssueByIdSync(id: Int): CivicIssue?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIssue(issue: CivicIssue): Long

    @Update
    suspend fun updateIssue(issue: CivicIssue)

    @Query("DELETE FROM civic_issues WHERE id = :id")
    suspend fun deleteIssueById(id: Int)

    // --- Comments ---
    @Query("SELECT * FROM comments WHERE issueId = :issueId ORDER BY timestamp ASC")
    fun getCommentsForIssue(issueId: Int): Flow<List<Comment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment): Long

    // --- Disaster Alerts ---
    @Query("SELECT * FROM disaster_alerts WHERE isActive = 1 ORDER BY timestamp DESC")
    fun getActiveAlerts(): Flow<List<DisasterAlert>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: DisasterAlert): Long

    @Query("UPDATE disaster_alerts SET isActive = 0 WHERE id = :id")
    suspend fun dismissAlert(id: Int)

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)
}
