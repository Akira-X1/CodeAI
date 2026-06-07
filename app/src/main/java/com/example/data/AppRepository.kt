package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val appDao: AppDao) {
    val allProjects: Flow<List<Project>> = appDao.getAllProjects()

    suspend fun insertProject(project: Project): Long {
        return appDao.insertProject(project)
    }

    fun getFilesForProject(projectId: Int): Flow<List<CodeFile>> {
        return appDao.getFilesForProject(projectId)
    }

    suspend fun getFileById(fileId: Int): CodeFile? {
        return appDao.getFileById(fileId)
    }

    suspend fun insertCodeFile(file: CodeFile): Long {
        return appDao.insertCodeFile(file)
    }

    suspend fun updateCodeFile(file: CodeFile) {
        return appDao.updateCodeFile(file)
    }

    fun getChatLogsForProject(projectId: Int): Flow<List<ChatLog>> {
        return appDao.getChatLogsForProject(projectId)
    }

    suspend fun insertChatLog(log: ChatLog) {
        appDao.insertChatLog(log)
    }

    fun getTerminalLogs(projectId: Int, terminalName: String): Flow<List<TerminalLog>> {
        return appDao.getTerminalLogs(projectId, terminalName)
    }

    suspend fun insertTerminalLog(log: TerminalLog) {
        appDao.insertTerminalLog(log)
    }

    suspend fun deleteChatLogsForProject(projectId: Int) {
        appDao.deleteChatLogsForProject(projectId)
    }

    suspend fun clearTerminalLogs(projectId: Int, terminalName: String) {
        appDao.clearTerminalLogs(projectId, terminalName)
    }

    suspend fun deleteProjectAndAssets(project: Project) {
        appDao.deleteProject(project)
        appDao.deleteFilesForProject(project.id)
        appDao.deleteChatLogsForProject(project.id)
        appDao.deleteTerminalLogsForProject(project.id)
    }

    suspend fun deleteCodeFile(file: CodeFile) {
        appDao.deleteCodeFile(file)
    }
}
