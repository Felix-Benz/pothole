package com.example.pothole.data

import kotlinx.coroutines.flow.Flow

interface ReportRepository {
    val currentUserId: String

    /** Sorted nearest first. */
    fun nearbyReports(latitude: Double, longitude: Double): Flow<List<Report>>

    fun myReports(): Flow<List<Report>>

    fun report(id: String): Flow<Report?>

    suspend fun submit(report: Report): Report

    suspend fun confirm(id: String)

    suspend fun toggleFixInProgress(id: String)

    suspend fun toggleResolved(id: String)
}
