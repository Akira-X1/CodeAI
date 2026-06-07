package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val locCount: String,
    val techName: String, // "TypeScript", "Python", "Rust"
    val lastUpdated: String,
    val isSecure: Boolean = true
)

@Entity(tableName = "code_files")
data class CodeFile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectId: Int,
    val fileName: String,
    val content: String,
    val language: String
)

@Entity(tableName = "chat_logs")
data class ChatLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectId: Int,
    val sender: String, // "user", "ai"
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "terminal_logs")
data class TerminalLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val projectId: Int,
    val terminalName: String, // "alpine-01", "node-server", "py-processor"
    val text: String,
    val type: String, // "info", "success", "warn", "err", "cmd", "output"
    val timestamp: Long = System.currentTimeMillis()
)
