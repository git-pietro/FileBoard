package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "board_projects")
data class BoardProject(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val vertical: String, // e.g., "Architecture & CAD", "Legal Case Briefs", "Creative Video Production"
    val description: String,
    val storageUsed: String,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "file_board_cards")
data class FileBoardCard(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val boardId: Int,
    val fileName: String,
    val fileSize: String,
    val fileType: String, // "PDF", "VIDEO", "CAD", "CODE", "IMAGE", "CONTRACT", "RESEARCH", "ZIP"
    val columnName: String, // "Incoming", "Reviewing", "Approved", "Published", "Archived"
    val addedDate: Long = System.currentTimeMillis(),
    val description: String,
    val tags: String, // Pipe-separated string: "HighPriority|Civil|v2"
    val aiSummary: String = "",
    val aiClass: String = "", // AI auto-classification: "Structural blueprint", "Bilingual SLA Contract"
    val aiEntities: String = "", // Key-value or custom metadata: "Client: ABC, Value: $50k"
    val version: Int = 1,
    val originalFolder: String = "local/workspace",
    val isFavorite: Boolean = false,
    val duplicateWarning: String = "" // Empty means no warning, else matches a duplicate's name
)
