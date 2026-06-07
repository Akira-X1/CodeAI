package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM projects ORDER BY id ASC")
    fun getAllProjects(): Flow<List<Project>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProject(project: Project): Long

    @Query("SELECT * FROM code_files WHERE projectId = :projectId")
    fun getFilesForProject(projectId: Int): Flow<List<CodeFile>>

    @Query("SELECT * FROM code_files WHERE id = :fileId")
    suspend fun getFileById(fileId: Int): CodeFile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCodeFile(file: CodeFile): Long

    @Update
    suspend fun updateCodeFile(file: CodeFile)

    @Query("SELECT * FROM chat_logs WHERE projectId = :projectId ORDER BY timestamp ASC")
    fun getChatLogsForProject(projectId: Int): Flow<List<ChatLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatLog(log: ChatLog)

    @Query("SELECT * FROM terminal_logs WHERE projectId = :projectId AND terminalName = :terminalName ORDER BY timestamp ASC")
    fun getTerminalLogs(projectId: Int, terminalName: String): Flow<List<TerminalLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTerminalLog(log: TerminalLog)

    @Query("DELETE FROM terminal_logs WHERE projectId = :projectId AND terminalName = :terminalName")
    suspend fun clearTerminalLogs(projectId: Int, terminalName: String)

    @Delete
    suspend fun deleteProject(project: Project)

    @Query("DELETE FROM code_files WHERE projectId = :projectId")
    suspend fun deleteFilesForProject(projectId: Int)

    @Query("DELETE FROM chat_logs WHERE projectId = :projectId")
    suspend fun deleteChatLogsForProject(projectId: Int)

    @Query("DELETE FROM terminal_logs WHERE projectId = :projectId")
    suspend fun deleteTerminalLogsForProject(projectId: Int)

    @Delete
    suspend fun deleteCodeFile(file: CodeFile)
}
