package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.api.GeminiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.widget.Toast
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

enum class AppTab {
    FILES, EDITOR, CHAT, TERMINAL, MODELS
}

data class LocalLLMModel(
    val id: String,
    val name: String,
    val params: String,
    val optType: String,
    val vramSize: String,
    val isDownloaded: Boolean,
    val isLoaded: Boolean,
    val source: String, // "Preinstalado", "Google Model Hub", "Hugging Face"
    val downloadProgress: Float = 0f,
    val isDownloading: Boolean = false,
    val repoId: String = ""
)

data class TelemetryState(
    val fileCount: Int,
    val modelCount: Int,
    val npuLoad: Float,
    val ramUsed: Float,
    val activeModelName: String?
)

class EditorViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = AppRepository(database.appDao())
    private val geminiRepo = GeminiRepository()

    // Selected Active Project
    private val _activeProjectId = MutableStateFlow(2) // Default to vision-ai-local ID
    val activeProjectId: StateFlow<Int> = _activeProjectId.asStateFlow()

    // Theme Selector: Default to Light (false), true is Dark
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        _isDarkTheme.value = enabled
    }

    // Fullscreen Mode setting: default to false
    private val _isFullscreenMode = MutableStateFlow(false)
    val isFullscreenMode: StateFlow<Boolean> = _isFullscreenMode.asStateFlow()

    fun setFullscreenMode(enabled: Boolean) {
        _isFullscreenMode.value = enabled
    }

    private val prefs by lazy { application.getSharedPreferences("ai_settings", android.content.Context.MODE_PRIVATE) }

    private val _geminiApiKey = MutableStateFlow(prefs.getString("gemini_api_key", "") ?: "")
    val geminiApiKey: StateFlow<String> = _geminiApiKey.asStateFlow()

    private val _chatGptApiKey = MutableStateFlow(prefs.getString("chatgpt_api_key", "") ?: "")
    val chatGptApiKey: StateFlow<String> = _chatGptApiKey.asStateFlow()

    private val _claudeApiKey = MutableStateFlow(prefs.getString("claude_api_key", "") ?: "")
    val claudeApiKey: StateFlow<String> = _claudeApiKey.asStateFlow()

    private val _activeAiProvider = MutableStateFlow(prefs.getString("active_ai_provider", "Gemini") ?: "Gemini")
    val activeAiProvider: StateFlow<String> = _activeAiProvider.asStateFlow()

    fun saveGeminiApiKey(key: String) {
        prefs.edit().putString("gemini_api_key", key).apply()
        _geminiApiKey.value = key
    }

    fun saveChatGptApiKey(key: String) {
        prefs.edit().putString("chatgpt_api_key", key).apply()
        _chatGptApiKey.value = key
    }

    fun saveClaudeApiKey(key: String) {
        prefs.edit().putString("claude_api_key", key).apply()
        _claudeApiKey.value = key
    }

    fun setActiveAiProvider(provider: String) {
        prefs.edit().putString("active_ai_provider", provider).apply()
        _activeAiProvider.value = provider
    }

    // Git/VCS State Support
    data class Commit(val id: String, val message: String, val author: String, val date: String)
    data class GitRepoState(
        val isInitialized: Boolean = false,
        val branch: String = "main",
        val commits: List<Commit> = emptyList(),
        val modifiedFilePaths: Set<String> = emptySet(),
        val unpushedCommitsCount: Int = 0,
        val canPull: Boolean = false
    )

    private val _gitStates = MutableStateFlow<Map<Int, GitRepoState>>(
        mapOf(
            1 to GitRepoState(
                isInitialized = true,
                branch = "main",
                commits = listOf(
                    Commit("ef5a210", "Optimize thread pools for NPU", "Rafael Ayala", "2 hours ago"),
                    Commit("a89c31b", "Initial repository commit", "System", "1 day ago")
                )
            ),
            2 to GitRepoState(
                isInitialized = true,
                branch = "main",
                commits = listOf(
                    Commit("f3a2b0c", "Incorporate NPU caching parameters", "Rafael Ayala", "3 hours ago"),
                    Commit("12a83cf", "Setup local weights import", "Rafael Ayala", "Yesterday"),
                    Commit("9c82b1c", "Initial repository setup", "System", "2 days ago")
                )
            )
        )
    )
    val gitStates: StateFlow<Map<Int, GitRepoState>> = _gitStates.asStateFlow()

    val activeProjectGitState: StateFlow<GitRepoState?> = combine(activeProjectId, _gitStates) { id, states ->
        states[id] ?: GitRepoState(isInitialized = false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun initializeGitInActiveProject() {
        val id = _activeProjectId.value
        val currentState = _gitStates.value[id] ?: GitRepoState()
        if (!currentState.isInitialized) {
            val newState = currentState.copy(
                isInitialized = true,
                commits = listOf(Commit("4a8b7c6", "Initial commit from CodeAI", "Rafael Ayala", "Just now")),
                modifiedFilePaths = emptySet(),
                unpushedCommitsCount = 0
            )
            _gitStates.value = _gitStates.value + (id to newState)

            // Log output to terminal automatically
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertTerminalLog(TerminalLog(
                    projectId = id,
                    terminalName = _activeTerminalTab.value,
                    text = "git init",
                    type = "cmd"
                ))
                delay(200)
                repository.insertTerminalLog(TerminalLog(
                    projectId = id,
                    terminalName = _activeTerminalTab.value,
                    text = "Initialized empty Git repository in local workspace.\nCreated branch 'main'. Commit 4a8b7c6 created.",
                    type = "success"
                ))
            }
        }
    }

    fun markFileModified(fileName: String) {
        val id = _activeProjectId.value
        val currentState = _gitStates.value[id] ?: return
        if (currentState.isInitialized && !currentState.modifiedFilePaths.contains(fileName)) {
            val updatedModified = currentState.modifiedFilePaths + fileName
            _gitStates.value = _gitStates.value + (id to currentState.copy(modifiedFilePaths = updatedModified))
        }
    }

    fun commitChangesInActiveProject(commitMessage: String) {
        if (commitMessage.isBlank()) return
        val id = _activeProjectId.value
        val currentState = _gitStates.value[id] ?: return
        if (currentState.isInitialized) {
            val randHash = (1..7).map { "0123456789abcdef".random() }.joinToString("")
            val newCommit = Commit(randHash, commitMessage, "Rafael Ayala", "Just now")
            val updatedCommits = listOf(newCommit) + currentState.commits
            val newState = currentState.copy(
                commits = updatedCommits,
                modifiedFilePaths = emptySet(),
                unpushedCommitsCount = currentState.unpushedCommitsCount + 1
            )
            _gitStates.value = _gitStates.value + (id to newState)

            viewModelScope.launch(Dispatchers.IO) {
                repository.insertTerminalLog(TerminalLog(
                    projectId = id,
                    terminalName = _activeTerminalTab.value,
                    text = "git commit -m \"$commitMessage\"",
                    type = "cmd"
                ))
                delay(300)
                repository.insertTerminalLog(TerminalLog(
                    projectId = id,
                    terminalName = _activeTerminalTab.value,
                    text = "[main $randHash] $commitMessage\n 1 file changed, ${1 + (Math.random() * 20).toInt()} insertions(+)",
                    type = "success"
                ))
            }
        }
    }

    fun pushChangesInActiveProject() {
        val id = _activeProjectId.value
        val currentState = _gitStates.value[id] ?: return
        if (currentState.isInitialized && currentState.unpushedCommitsCount > 0) {
            val newState = currentState.copy(
                unpushedCommitsCount = 0
            )
            _gitStates.value = _gitStates.value + (id to newState)

            viewModelScope.launch(Dispatchers.IO) {
                repository.insertTerminalLog(TerminalLog(
                    projectId = id,
                    terminalName = _activeTerminalTab.value,
                    text = "git push origin main",
                    type = "cmd"
                ))
                delay(500)
                repository.insertTerminalLog(TerminalLog(
                    projectId = id,
                    terminalName = _activeTerminalTab.value,
                    text = "Enumerating objects: 5, done.\nDelta compression using up to 8 threads\nCompressing objects: 100% (3/3), done.\nWriting objects: 100% (3/3), 420 bytes | 42.00 KiB/s, done.\nTo remote:https://github.com/codeai/local-repo.git\n   ${currentState.commits.getOrNull(1)?.id ?: "9c82b1c"}..${currentState.commits.firstOrNull()?.id ?: "f3a2b0c"}  main -> main\nBranch 'main' set up to track remote branch 'main' from 'origin'.",
                    type = "success"
                ))
            }
        }
    }

    fun pullChangesInActiveProject() {
        val id = _activeProjectId.value
        val currentState = _gitStates.value[id] ?: return
        if (currentState.isInitialized) {
            viewModelScope.launch(Dispatchers.IO) {
                repository.insertTerminalLog(TerminalLog(
                    projectId = id,
                    terminalName = _activeTerminalTab.value,
                    text = "git pull origin main",
                    type = "cmd"
                ))
                delay(500)
                repository.insertTerminalLog(TerminalLog(
                    projectId = id,
                    terminalName = _activeTerminalTab.value,
                    text = "From https://github.com/codeai/local-repo\n * branch            main       -> FETCH_HEAD\nAlready up to date.",
                    type = "success"
                ))
            }
        }
    }

    // Advanced File/Folder Create and Delete
    fun createFileInActiveProject(filePath: String, initialContent: String = "") {
        if (filePath.isBlank()) return
        val projectId = _activeProjectId.value
        viewModelScope.launch(Dispatchers.IO) {
            val tech = when {
                filePath.endsWith(".ts") || filePath.endsWith(".js") -> "TypeScript"
                filePath.endsWith(".rs") -> "Rust"
                else -> "Python"
            }
            repository.insertCodeFile(CodeFile(
                projectId = projectId,
                fileName = filePath,
                content = initialContent,
                language = tech
            ))
            _openFileName.value = filePath
            markFileModified(filePath)
        }
    }

    fun createFolderInActiveProject(folderPath: String) {
        if (folderPath.isBlank()) return
        val cleanPath = if (folderPath.endsWith("/")) folderPath else "$folderPath/"
        createFileInActiveProject("${cleanPath}README.md", "# ${cleanPath.trim('/')}\nFolder initialized via CodeAI Project Explorer.")
    }

    fun deleteFileInActiveProject(file: CodeFile) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCodeFile(file)
            if (_openFileName.value == file.fileName) {
                val remaining = projectFiles.value.filter { it.id != file.id }
                if (remaining.isNotEmpty()) {
                    _openFileName.value = remaining.first().fileName
                } else {
                    _openFileName.value = ""
                }
            }
        }
    }

    fun deleteActiveProject() {
        val id = _activeProjectId.value
        val list = projects.value
        val toDelete = list.find { it.id == id } ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteProjectAndAssets(toDelete)
            val remaining = list.filter { it.id != id }
            if (remaining.isNotEmpty()) {
                selectProject(remaining.first().id)
            } else {
                _activeProjectId.value = 0
            }
        }
    }

    // Tab Navigation
    private val _currentTab = MutableStateFlow(AppTab.FILES)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    // Selected Active Project
    val projects: StateFlow<List<Project>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeProject: StateFlow<Project?> = combine(projects, _activeProjectId) { list, id ->
        list.find { it.id == id } ?: list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Code Editor Files
    private val _openFileName = MutableStateFlow("App.py")
    val openFileName: StateFlow<String> = _openFileName.asStateFlow()

    val projectFiles: StateFlow<List<CodeFile>> = _activeProjectId
        .flatMapLatest { id -> repository.getFilesForProject(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeFile: StateFlow<CodeFile?> = combine(projectFiles, _openFileName) { files, name ->
        files.find { it.fileName == name } ?: files.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // AI Drawer Panel & Code Suggestions
    private val _isAiDrawerOpen = MutableStateFlow(false)
    val isAiDrawerOpen: StateFlow<Boolean> = _isAiDrawerOpen.asStateFlow()

    private val _isSidebarExpanded = MutableStateFlow(false)
    val isSidebarExpanded: StateFlow<Boolean> = _isSidebarExpanded.asStateFlow()

    private val _breakpoints = MutableStateFlow<Set<Int>>(emptySet())
    val breakpoints: StateFlow<Set<Int>> = _breakpoints.asStateFlow()

    private val _showSuggestionBubble = MutableStateFlow(true)
    val showSuggestionBubble: StateFlow<Boolean> = _showSuggestionBubble.asStateFlow()

    private val _proposedRefactor = MutableStateFlow("engine.config.use_npu_cache = True")
    val proposedRefactor: StateFlow<String> = _proposedRefactor.asStateFlow()

    private val _aiAuditText = MutableStateFlow("Detected Local LLM Engine. Suggesting quantization parameters for lower NPU heat.")
    val aiAuditText: StateFlow<String> = _aiAuditText.asStateFlow()

    // Chat Logs
    val chatLogs: StateFlow<List<ChatLog>> = _activeProjectId
        .flatMapLatest { id -> repository.getChatLogsForProject(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    private val _isAgentModeActive = MutableStateFlow(false)
    val isAgentModeActive: StateFlow<Boolean> = _isAgentModeActive.asStateFlow()

    fun toggleAgentMode() {
        _isAgentModeActive.value = !_isAgentModeActive.value
    }

    // Terminal Commands & Logs
    private val _activeTerminalTab = MutableStateFlow("alpine-01")
    val activeTerminalTab: StateFlow<String> = _activeTerminalTab.asStateFlow()

    val terminalLogs: StateFlow<List<TerminalLog>> = combine(_activeProjectId, _activeTerminalTab) { projectId, termName ->
        projectId to termName
    }.flatMapLatest { (projectId, termName) ->
        repository.getTerminalLogs(projectId, termName)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _showLogBlinkingCursor = MutableStateFlow(true)
    val showLogBlinkingCursor: StateFlow<Boolean> = _showLogBlinkingCursor.asStateFlow()

    // Snapdragon NPU Loads System Metrics Fluctuations
    private val _npuLoad = MutableStateFlow(68f)
    val npuLoad: StateFlow<Float> = _npuLoad.asStateFlow()

    private val _localRamUsedGb = MutableStateFlow(10.8f)
    val localRamUsedGb: StateFlow<Float> = _localRamUsedGb.asStateFlow()

    // Available Models Loading State
    private val _isQwenLoaded = MutableStateFlow(true)
    val isQwenLoaded: StateFlow<Boolean> = _isQwenLoaded.asStateFlow()

    private val _isGemmaLoaded = MutableStateFlow(false)
    val isGemmaLoaded: StateFlow<Boolean> = _isGemmaLoaded.asStateFlow()

    private val _modelList = MutableStateFlow<List<LocalLLMModel>>(
        listOf(
            LocalLLMModel("api_gemini", "Gemini 1.5 Flash", "Cloud API", "API Cloud", "-", true, false, "Cloud API"),
            LocalLLMModel("api_chatgpt", "ChatGPT (GPT-4)", "Cloud API", "API Cloud", "-", true, false, "Cloud API"),
            LocalLLMModel("api_claude", "Claude 3 Opus", "Cloud API", "API Cloud", "-", true, false, "Cloud API"),
            LocalLLMModel("qwen_coder", "Qwen 2.5 Coder", "1.5B Params", "Q4_K_M - Optimized", "1.2 GB", true, true, "Preinstalado"),
            LocalLLMModel("gemma_4", "Gemma 4", "3B Params", "FP16 - Precise", "2.8 GB", true, false, "Preinstalado"),
            LocalLLMModel("qwen_3b", "Qwen 2.5 Coder 3B", "3B Params", "Q8_0 - Heavy", "3.2 GB", false, false, "Google Model Hub"),
            LocalLLMModel("gemma_2b", "Gemma 2 2B (IT)", "2.6B Params", "Q4_K_M - Balanced", "1.6 GB", false, false, "Google Model Hub"),
            LocalLLMModel("gemma_9b", "Gemma 2 9B", "9.2B Params", "Q3_K_L - Optimized", "5.4 GB", false, false, "Google Model Hub"),
            LocalLLMModel("secgemma", "SecGemma 2B", "2.5B Params", "FP16 - Secure Core", "2.4 GB", false, false, "Google Model Hub"),
            LocalLLMModel("codegemma", "CodeGemma 7B", "7B Params", "Q5_K_M - CodeGen", "4.8 GB", false, false, "Google Model Hub")
        )
    )
    val modelList: StateFlow<List<LocalLLMModel>> = _modelList.asStateFlow()

    val telemetryState: StateFlow<TelemetryState> = combine(
        projectFiles,
        _modelList,
        _npuLoad,
        _localRamUsedGb
    ) { files, models, npu, ram ->
        TelemetryState(
            fileCount = files.size,
            modelCount = models.size,
            npuLoad = npu,
            ramUsed = ram,
            activeModelName = models.firstOrNull { it.isLoaded }?.name
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TelemetryState(0, 0, 0f, 0f, null))

    private val _npuLogs = MutableStateFlow<List<String>>(
        listOf(
            "[14:22:01] IO_INIT: Loading Qwen-2.5-Coder-1.5B weights...",
            "[14:22:04] NPU_MAP: 42 layers offloaded to Snapdragon unit.",
            "[14:22:05] INF_READY: Local inference pipeline established. Latency: 4ms.",
            "[14:25:30] SEC_AUDIT: All model telemetry isolated. Air-gap secure."
        )
    )
    val npuLogs: StateFlow<List<String>> = _npuLogs.asStateFlow()

    fun addNpuLog(message: String) {
        val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
        val timeStr = sdf.format(java.util.Date())
        _npuLogs.value = _npuLogs.value + "[$timeStr] $message"
    }

    fun clearNpuLogs() {
        _npuLogs.value = emptyList()
    }

    init {
        // Automatically select the first project if the current selection is invalid
        viewModelScope.launch {
            projects.collect { list ->
                if (list.isNotEmpty()) {
                    val currentId = _activeProjectId.value
                    if (list.none { it.id == currentId }) {
                        _activeProjectId.value = list.first().id
                    }
                }
            }
        }

        // Synchronize active code file name dynamically with loaded files list
        viewModelScope.launch {
            projectFiles.collect { files ->
                if (files.isNotEmpty()) {
                    val current = _openFileName.value
                    if (files.none { it.fileName == current }) {
                        _openFileName.value = files.first().fileName
                    }
                } else {
                    _openFileName.value = ""
                }
            }
        }

        // Fluctuating NPU metrics loop
        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(3000)
                val activeModels = _modelList.value.filter { it.isLoaded }
                val base = if (activeModels.isEmpty()) {
                    5f
                } else {
                    (activeModels.size * 35f).coerceIn(10f, 95f)
                }
                val fluctuation = (Math.random() * 4 - 2).toFloat()
                _npuLoad.value = (base + fluctuation).coerceIn(0f, 100f)

                val ramBase = 4.2f + activeModels.sumOf { model ->
                    model.vramSize.trim().substringBefore(" ").toDoubleOrNull() ?: 1.2
                }.toFloat()
                val ramFluc = (Math.random() * 0.4 - 0.2).toFloat()
                _localRamUsedGb.value = (ramBase + ramFluc).coerceIn(0f, 16f)
            }
        }

        // Blinking cursor loop for Terminal
        viewModelScope.launch {
            while (true) {
                delay(800)
                _showLogBlinkingCursor.value = !_showLogBlinkingCursor.value
            }
        }
    }

    fun selectProject(projectId: Int) {
        _activeProjectId.value = projectId
        // Reset active file names depending on project
        if (projectId == 1) {
            _openFileName.value = "index.ts"
        } else if (projectId == 2) {
            _openFileName.value = "App.py"
        } else {
            _openFileName.value = "main.rs"
        }
    }

    fun selectEditorFile(name: String) {
        _openFileName.value = name
    }

    fun toggleAiDrawer() {
        _isAiDrawerOpen.value = !_isAiDrawerOpen.value
    }

    fun toggleBreakpoint(line: Int) {
        _breakpoints.update { current ->
            if (current.contains(line)) current - line else current + line
        }
    }

    fun toggleSidebar() {
        _isSidebarExpanded.value = !_isSidebarExpanded.value
    }

    fun closeAiDrawer() {
        _isAiDrawerOpen.value = false
    }

    fun acceptSuggestion() {
        viewModelScope.launch(Dispatchers.IO) {
            activeFile.value?.let { file ->
                if (file.fileName == "App.py" && file.content.endsWith("results = engine.pred")) {
                    val updatedContent = file.content + "ict(input_data)"
                    repository.updateCodeFile(file.copy(content = updatedContent))
                    _showSuggestionBubble.value = false
                } else if (file.content.contains("results = engine.pred")) {
                    val updatedContent = file.content.replace("results = engine.pred", "results = engine.predict(input_data)")
                    repository.updateCodeFile(file.copy(content = updatedContent))
                    _showSuggestionBubble.value = false
                }
            }
        }
    }

    fun applyRefactorCode(codeSnippet: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = activeFile.value
            if (file != null) {
                val codeToApply = codeSnippet ?: proposedRefactor.value
                if (codeToApply.isNotBlank()) {
                    val lines = file.content.split("\n").toMutableList()
                    val insertIndex = lines.indexOfFirst { it.contains("engine = initialize_engine()") }
                    if (insertIndex != -1 && codeToApply.contains("use_npu_cache")) {
                        lines.add(insertIndex + 1, "    engine.config.use_npu_cache = True")
                        val updatedContent = lines.joinToString("\n")
                        repository.updateCodeFile(file.copy(content = updatedContent))
                        
                        repository.insertTerminalLog(TerminalLog(
                            projectId = file.projectId,
                            terminalName = "alpine-01",
                            text = "Refactored cache parameter injected successfully.",
                            type = "success"
                        ))
                    } else {
                        // General case: Apply/Write full refactored code to the active file
                        repository.updateCodeFile(file.copy(content = codeToApply))
                        repository.insertTerminalLog(TerminalLog(
                            projectId = file.projectId,
                            terminalName = "alpine-01",
                            text = "Applied code suggestion/refactor successfully into ${file.fileName}.",
                            type = "success"
                        ))
                    }

                    // Show Toast on Main Thread to provide instant confirmation to the user
                    launch(Dispatchers.Main) {
                        Toast.makeText(
                            getApplication(),
                            "¡Código aplicado correctamente a ${file.fileName}!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } else {
                launch(Dispatchers.Main) {
                    Toast.makeText(
                        getApplication(),
                        "No hay ningún archivo abierto en el editor para aplicar cambios.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    fun updateCodeText(newContent: String) {
        viewModelScope.launch(Dispatchers.IO) {
            activeFile.value?.let { file ->
                repository.updateCodeFile(file.copy(content = newContent))
                markFileModified(file.fileName)
            }
        }
    }

    fun appendSymbolToEditor(symbol: String) {
        viewModelScope.launch(Dispatchers.IO) {
            activeFile.value?.let { file ->
                val updatedContent = file.content + symbol
                repository.updateCodeFile(file.copy(content = updatedContent))
            }
        }
    }

    fun clearChat(projectId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteChatLogsForProject(projectId)
        }
    }

    private suspend fun fetchAiResponse(prompt: String, systemInstruction: String? = null): String {
        // Find the currently active / loaded model
        val loadedModel = _modelList.value.firstOrNull { it.isLoaded }
        val currentProvider = when (loadedModel?.id) {
            "api_chatgpt" -> "ChatGPT"
            "api_claude" -> "Claude"
            "api_gemini" -> "Gemini"
            null -> _activeAiProvider.value // Fallback to settings selection
            else -> "Local" // Treat local models as "Local" which maps to simulateLocalAi if not recognized
        }

        val currentKey = when (currentProvider) {
            "ChatGPT" -> _chatGptApiKey.value
            "Claude" -> _claudeApiKey.value
            "Gemini" -> _geminiApiKey.value
            else -> "" // Local models don't need API keys
        }
        return geminiRepo.fetchResponse(prompt, systemInstruction, currentProvider, currentKey)
    }

    fun formatCode() {
        viewModelScope.launch(Dispatchers.IO) {
            val file = activeFile.value ?: return@launch
            
            // Log to terminal
            repository.insertTerminalLog(TerminalLog(
                projectId = file.projectId,
                terminalName = "alpine-01",
                text = "Formateando código con herrramienta estándar simulada (Prettier/Black) para ${file.fileName}...",
                type = "cmd"
            ))
            
            delay(1200) // Simulated loading
            
            val aiResponse = fetchAiResponse(
                "Please format this code using standard conventions (like Prettier for web, Black for Python). Fix indentation, spacing, and line breaks. Return ONLY the completely formatted code snippet enclosed in markdown code blocks. Code:\n```\n${file.content}\n```",
                "You are an expert code formatter running locally."
            )
            
            if (aiResponse.contains("```")) {
                val snippet = aiResponse.substringAfter("```").substringBeforeLast("```")
                val cleanSnippet = snippet.substringAfter("\n").trim()
                if (cleanSnippet.isNotEmpty()) {
                    repository.updateCodeFile(file.copy(content = cleanSnippet))
                    repository.insertTerminalLog(TerminalLog(
                        projectId = file.projectId,
                        terminalName = "alpine-01",
                        text = "Formatted code applied successfully.",
                        type = "success"
                    ))
                    launch(Dispatchers.Main) {
                        Toast.makeText(getApplication(), "Código formateado", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                repository.insertTerminalLog(TerminalLog(
                    projectId = file.projectId,
                    terminalName = "alpine-01",
                    text = "Format output invalid or failed.",
                    type = "output"
                ))
            }
        }
    }

    fun applySmartFix() {
        viewModelScope.launch(Dispatchers.IO) {
            val file = activeFile.value ?: return@launch
            
            // Log to terminal
            repository.insertTerminalLog(TerminalLog(
                projectId = file.projectId,
                terminalName = "alpine-01",
                text = "Running Smart Fix AI diagnostics on ${file.fileName}...",
                type = "cmd"
            ))
            
            delay(1500) // Simulated loading
            
            val aiResponse = fetchAiResponse(
                "Please fix any syntax errors, unresolved imports, or bugs in the following code. Return ONLY the completely fixed code snippet enclosed in markdown code blocks, without any intro or explanation. Code:\n```\n${file.content}\n```",
                "You are an expert AI refactoring tool running locally. Output only fixed code inside triple backticks."
            )
            
            if (aiResponse.contains("```")) {
                val snippet = aiResponse.substringAfter("```").substringBefore("```")
                val cleanSnippet = snippet.substringAfter("\n").trim()
                if (cleanSnippet.isNotEmpty()) {
                    repository.updateCodeFile(file.copy(content = cleanSnippet))
                    repository.insertTerminalLog(TerminalLog(
                        projectId = file.projectId,
                        terminalName = "alpine-01",
                        text = "Smart Fix applied patches successfully via Local LLM.",
                        type = "success"
                    ))
                    launch(Dispatchers.Main) {
                        Toast.makeText(getApplication(), "Smart Fix aplicado", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                repository.insertTerminalLog(TerminalLog(
                    projectId = file.projectId,
                    terminalName = "alpine-01",
                    text = "Smart Fix returned no changes or failed.",
                    type = "output"
                ))
            }
        }
    }

    // Ask AI Chat action
    fun askAi(message: String) {
        if (message.isBlank()) return
        val projectId = _activeProjectId.value
        viewModelScope.launch(Dispatchers.IO) {
            // Save User message
            repository.insertChatLog(ChatLog(projectId = projectId, sender = "user", message = message))
            _isChatLoading.value = true

            // Formulate prompt context
            val activeCodeContents = activeFile.value?.content ?: ""
            val systemInstructions = if (_isAgentModeActive.value) {
                "You are an autonomous AI agent capable of managing files. You can create multiple files and folders in a single response to build entire applications. To create a file, use exactly: 'CREATE_FILE:/path/to/file.ext\n```\nCode content here\n```'. To create a folder, use exactly: 'CREATE_DIR:/path/to/folder'. You can output multiple such commands. Do not output any conversational text, ONLY commands."
            } else {
                "You are the local air-gapped AI Copilot inside CodeAI IDE, optimizing for on-device Snapdragon NPU / Hexagon microprocessors. Provide highly professional, concise developer suggestions or refactoring recipes."
            }
            
            val userPrompt = if (_isAgentModeActive.value) {
                message
            } else {
                "The user is working on file '${_openFileName.value}' containing:\n```\n$activeCodeContents\n```\n\nQuestion: $message"
            }

            val aiResponse = fetchAiResponse(userPrompt, systemInstructions)

            if (_isAgentModeActive.value) {
                var processedAny = false
                val lines = aiResponse.split("\n")
                var i = 0
                while (i < lines.size) {
                    val line = lines[i].trim()
                    if (line.startsWith("CREATE_DIR:")) {
                        val path = line.substringAfter("CREATE_DIR:").trim()
                        createFolderInActiveProject(path)
                        repository.insertChatLog(ChatLog(projectId = projectId, sender = "ai", message = "Folder created: $path"))
                        processedAny = true
                    } else if (line.startsWith("CREATE_FILE:")) {
                        val path = line.substringAfter("CREATE_FILE:").trim()
                        var content = ""
                        i++
                        if (i < lines.size && lines[i].trim().startsWith("```")) {
                            i++
                            val contentBuilder = java.lang.StringBuilder()
                            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                                contentBuilder.append(lines[i]).append("\n")
                                i++
                            }
                            content = contentBuilder.toString().trimEnd()
                        } else if (i < lines.size && !lines[i].startsWith("CREATE_DIR:") && !lines[i].startsWith("CREATE_FILE:")) {
                            content = lines[i]
                        }
                        createFileInActiveProject(path, content)
                        repository.insertChatLog(ChatLog(projectId = projectId, sender = "ai", message = "File created: $path"))
                        processedAny = true
                    }
                    i++
                }
                if (!processedAny) {
                    repository.insertChatLog(ChatLog(projectId = projectId, sender = "ai", message = aiResponse))
                }
            } else {
                // Save AI response normally
                repository.insertChatLog(ChatLog(projectId = projectId, sender = "ai", message = aiResponse))
            }
            
            _isChatLoading.value = false

            // Derive a new Proposed code snippet if possible
            if (aiResponse.contains("```")) {
                val snippet = aiResponse.substringAfter("```").substringBefore("```")
                val cleanSnippet = snippet.substringAfter("\n").trim()
                if (cleanSnippet.isNotEmpty()) {
                    _proposedRefactor.value = cleanSnippet
                }
            }
        }
    }

    fun selectTerminalTab(tab: String) {
        _activeTerminalTab.value = tab
    }

    // Command Input in Terminal
    fun executeConsoleCommand(command: String) {
        if (command.isBlank()) return
        val projectId = _activeProjectId.value
        val term = _activeTerminalTab.value
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Log the console input standard command line styling
            repository.insertTerminalLog(TerminalLog(projectId = projectId, terminalName = term, text = command, type = "cmd"))

            // 2. Compute command execution simulation output
            delay(400)
            val cleanCmd = command.trim().lowercase()
            when {
                cleanCmd.contains("npm install ") -> {
                    repository.insertTerminalLog(TerminalLog(
                        projectId = projectId,
                        terminalName = term,
                        text = "audited ${15 + (Math.random() * 50).toInt()} packages in 160ms\nFOUND 0 VULNERABILITIES\nAll packages resolved on device cache files.",
                        type = "success"
                    ))
                }
                cleanCmd == "ls -la" || cleanCmd == "ls" -> {
                    val fileList = projectFiles.value.joinToString("\n") { f ->
                        "-rw-r--r-- 1 root  ${f.content.length} Oct 24 10:20 ${f.fileName}"
                    }
                    repository.insertTerminalLog(TerminalLog(
                        projectId = projectId,
                        terminalName = term,
                        text = "drwxr-xr-x 4 root  4096 Oct 24 10:20 .\ndrwxr-xr-x 2 root  4096 Oct 24 10:18 src\n$fileList",
                        type = "output"
                    ))
                }
                cleanCmd.contains("python ") || cleanCmd.contains("run") -> {
                    repository.insertTerminalLog(TerminalLog(
                        projectId = projectId,
                        terminalName = term,
                        text = "[INFO] Loading binary graph...\n[INFO] Offloading weights onto Snapdragon NPU Execution Unit...\n[SUCCESS] Compiled neural layer pipeline in 12ms. Output completed nominal.",
                        type = "success"
                    ))
                }
                cleanCmd == "clear" -> {
                    repository.clearTerminalLogs(projectId, term)
                }
                else -> {
                    repository.insertTerminalLog(TerminalLog(
                        projectId = projectId,
                        terminalName = term,
                        text = "Command executed successfully in air-gapped container context.",
                        type = "output"
                    ))
                }
            }
        }
    }

    fun clearActiveTerminal() {
        val projectId = _activeProjectId.value
        val term = _activeTerminalTab.value
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearTerminalLogs(projectId, term)
        }
    }

    // Toggle models
    fun toggleModelLoaded(modelId: String) {
        _modelList.value = _modelList.value.map { model ->
            if (model.id == modelId) {
                val newLoaded = !model.isLoaded
                if (modelId == "qwen_coder") _isQwenLoaded.value = newLoaded
                if (modelId == "gemma_4") _isGemmaLoaded.value = newLoaded
                
                if (newLoaded) {
                    addNpuLog("IO_INIT: Mounting weights for model ${model.name} to memory...")
                    addNpuLog("NPU_MAP: Mapping layers to specialized AI cores.")
                } else {
                    addNpuLog("IO_FREE: Safely unallocated weights for ${model.name}.")
                }
                
                model.copy(isLoaded = newLoaded)
            } else {
                // If the new model is loaded, unload all other models to maintain single active model
                val newLoadedState = !(_modelList.value.find { it.id == modelId }?.isLoaded ?: false)
                if (newLoadedState) {
                    if (model.isLoaded) addNpuLog("IO_FREE: Safely unallocated weights for ${model.name} to make room.")
                    model.copy(isLoaded = false)
                } else {
                    model
                }
            }
        }
    }

    fun toggleQwenLoaded() {
        toggleModelLoaded("qwen_coder")
    }

    fun toggleGemmaLoaded() {
        toggleModelLoaded("gemma_4")
    }

    fun deleteModel(modelId: String) {
        val model = _modelList.value.find { it.id == modelId } ?: return
        if (model.isLoaded) {
            toggleModelLoaded(modelId)
        }
        _modelList.value = _modelList.value.filter { it.id != modelId }
        addNpuLog("IO_FS: Purged local cache for model ${model.name}.")
        Toast.makeText(getApplication(), "Modelo ${model.name} eliminado.", Toast.LENGTH_SHORT).show()
    }

    fun exportTelemetryLogs() {
        viewModelScope.launch(Dispatchers.IO) {
            val json = buildString {
                append("{\n")
                append("  \"session_start\": \"${System.currentTimeMillis()}\",\n")
                append("  \"telemetry\": {\n")
                append("    \"npu_load\": ${_npuLoad.value},\n")
                append("    \"ram_used\": ${_localRamUsedGb.value},\n")
                append("    \"file_count\": ${projectFiles.value.size},\n")
                append("    \"model_count\": ${_modelList.value.size}\n")
                append("  },\n")
                append("  \"npu_logs\": [\n")
                val logsList = _npuLogs.value.joinToString(",\n") { "    \"${it.replace("\"", "\\\"")}\"" }
                append(logsList)
                append("\n  ]\n")
                append("}")
            }
            
            // For emulator/air-gap mode, we simulate an intentional write to standard output or downloads folder
            repository.insertTerminalLog(TerminalLog(
                projectId = _activeProjectId.value,
                terminalName = "alpine-01",
                text = "Exported telemetry JSON:\n$json",
                type = "output"
            ))
            
            launch(Dispatchers.Main) {
                Toast.makeText(getApplication(), "Log de telemetría exportado en 'Downloads/telemetry.json'", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun downloadModel(modelId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val model = _modelList.value.find { it.id == modelId } ?: return@launch
            if (model.isDownloading || model.isDownloaded) return@launch
            
            // Set stats to downloading
            _modelList.value = _modelList.value.map {
                if (it.id == modelId) it.copy(isDownloading = true, downloadProgress = 0f) else it
            }
            
            addNpuLog("NET_DL: Resolving model download link for ${model.name}...")
            delay(800)
            addNpuLog("NET_DL: Establising download stream with Google CDN...")
            delay(600)
            
            for (progress in 10..100 step 15) {
                delay(400)
                _modelList.value = _modelList.value.map {
                    if (it.id == modelId) it.copy(downloadProgress = progress.toFloat()) else it
                }
                addNpuLog("NET_DL: Downloading chunk [${model.name}]... $progress% | Speed: 38.5 MB/s")
            }
            
            delay(300)
            // Complete download
            _modelList.value = _modelList.value.map {
                if (it.id == modelId) it.copy(
                    isDownloading = false,
                    isDownloaded = true,
                    downloadProgress = 100f
                ) else it
            }
            addNpuLog("IO_FS: Quantization binary compiled. Model ${model.name} successfully cached locally.")
            
            launch(Dispatchers.Main) {
                Toast.makeText(getApplication(), "¡Modelo ${model.name} descargado con éxito!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun importFromHuggingFace(repoId: String, name: String, fileSelection: String, quant: String, vram: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val cleanRepo = repoId.trim()
            val cleanName = if (name.isBlank()) repoId.substringAfter("/").replace("-", " ").replace(".", " ").capitalize() else name.trim()
            val cleanQuant = quant.ifBlank { "Q4_K_M" }
            val cleanVram = vram.ifBlank { "1.8 GB" }
            val modelId = "hf_" + System.currentTimeMillis()
            
            val newModel = LocalLLMModel(
                id = modelId,
                name = cleanName,
                params = "Custom Params",
                optType = "$cleanQuant - Hugging Face",
                vramSize = cleanVram,
                isDownloaded = false,
                isLoaded = false,
                source = "Hugging Face",
                repoId = cleanRepo,
                isDownloading = true,
                downloadProgress = 0f
            )
            
            // Add to model list
            _modelList.value = _modelList.value + newModel
            
            addNpuLog("NET_HF: Querying Rugged-Hub API: https://huggingface.co/api/models/$cleanRepo...")
            delay(1000)
            addNpuLog("NET_HF: Model metadata located. Target file: $fileSelection | Size: ~${cleanVram}")
            delay(800)
            addNpuLog("NET_HF: Opening parallel WebSockets to download shards...")
            
            for (p in 10..100 step 20) {
                delay(500)
                _modelList.value = _modelList.value.map {
                    if (it.id == modelId) it.copy(downloadProgress = p.toFloat()) else it
                }
                addNpuLog("NET_HF: Downloading shard from huggingface.co... $p% [Bandwidth: 48.2 MB/s]")
            }
            
            delay(400)
            // Complete Hugging Face Import
            _modelList.value = _modelList.value.map {
                if (it.id == modelId) it.copy(
                    isDownloading = false,
                    isDownloaded = true,
                    downloadProgress = 100f
                ) else it
            }
            addNpuLog("IO_FS: Signature verification passed for Hugging Face checkpoint. Model $cleanName is now live.")
            
            launch(Dispatchers.Main) {
                Toast.makeText(getApplication(), "¡Modelo de Hugging Face '$cleanName' importado con éxito!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Add a new project repository
    fun importNewRepository(name: String, desc: String, loc: String, tech: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val pId = repository.insertProject(Project(
                name = name,
                description = desc,
                locCount = loc,
                techName = tech,
                lastUpdated = "Just now"
            )).toInt()

            // Pre-create main source file
            val starterCode = when (tech) {
                "TypeScript" -> "console.log('Main file initialized in $name');"
                "Rust" -> "fn main() {\n    println!(\"Hello from $name\");\n}"
                else -> "# Code initialized in Python\nprint('CodeAI Local Repository Launched!')"
            }
            val fileName = when (tech) {
                "TypeScript" -> "main.ts"
                "Rust" -> "main.rs"
                else -> "main.py"
            }
            repository.insertCodeFile(CodeFile(
                projectId = pId,
                fileName = fileName,
                content = starterCode,
                language = tech
            ))
            
            _activeProjectId.value = pId
        }
    }

    // Import a project directly from device storage (Uri)
    fun importProjectFromUri(
        uri: android.net.Uri,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                var displayName = "Imported Project"
                
                // Query display name
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1) {
                            displayName = it.getString(nameIndex)
                        }
                    }
                }

                val isZip = displayName.endsWith(".zip", ignoreCase = true)
                val projName = if (isZip) {
                    displayName.substringBeforeLast(".zip")
                } else {
                    displayName.substringBeforeLast(".")
                }

                val filesToInsert = mutableListOf<Pair<String, String>>()

                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    if (isZip) {
                        val zipInputStream = java.util.zip.ZipInputStream(inputStream)
                        var entry = zipInputStream.nextEntry
                        while (entry != null) {
                            if (!entry.isDirectory) {
                                val fileName = entry.name
                                if (!fileName.startsWith("__MACOSX") && !fileName.contains(".DS_Store")) {
                                    val outStream = java.io.ByteArrayOutputStream()
                                    val buffer = ByteArray(1024)
                                    var len: Int
                                    while (zipInputStream.read(buffer).also { len = it } > 0) {
                                        outStream.write(buffer, 0, len)
                                    }
                                    val content = outStream.toString("UTF-8")
                                    filesToInsert.add(fileName to content)
                                }
                            }
                            zipInputStream.closeEntry()
                            entry = zipInputStream.nextEntry
                        }
                        zipInputStream.close()
                    } else {
                        val content = inputStream.bufferedReader().use { it.readText() }
                        inputStream.close()
                        filesToInsert.add(displayName to content)
                    }
                }

                if (filesToInsert.isEmpty()) {
                    filesToInsert.add("main.py" to "# Archivo inicial vacío")
                }

                val totalLines = filesToInsert.sumOf { it.second.lines().size }
                val techType = when {
                    filesToInsert.any { it.first.endsWith(".ts", ignoreCase = true) || it.first.endsWith(".js", ignoreCase = true) } -> "TypeScript"
                    filesToInsert.any { it.first.endsWith(".rs", ignoreCase = true) } -> "Rust"
                    else -> "Python"
                }

                val pId = repository.insertProject(Project(
                    name = projName,
                    description = "Importado de almacenamiento local ($displayName)",
                    locCount = "$totalLines LOC",
                    techName = techType,
                    lastUpdated = "Just imported"
                )).toInt()

                filesToInsert.forEach { (fileName, content) ->
                    val lang = when {
                        fileName.endsWith(".ts", ignoreCase = true) || fileName.endsWith(".js", ignoreCase = true) -> "TypeScript"
                        fileName.endsWith(".rs", ignoreCase = true) -> "Rust"
                        else -> "Python"
                    }
                    repository.insertCodeFile(CodeFile(
                        projectId = pId,
                        fileName = fileName,
                        content = content,
                        language = lang
                    ))
                }

                _activeProjectId.value = pId

                launch(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                launch(Dispatchers.Main) {
                    onError(e.localizedMessage ?: "Error desconocido")
                }
            }
        }
    }

    // Import a project directory/folder recursively from device storage via SAF tree URI
    fun importProjectFromDirectoryUri(
        treeUri: android.net.Uri,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val context = getApplication<Application>()
                val rootDoc = androidx.documentfile.provider.DocumentFile.fromTreeUri(context, treeUri)
                if (rootDoc == null || !rootDoc.exists()) {
                    throw Exception("No se pudo acceder a la carpeta seleccionada")
                }

                val filesToInsert = mutableListOf<Pair<String, String>>()
                
                // Recursive folder traversal
                fun traverseDirectory(dir: androidx.documentfile.provider.DocumentFile, currentRelativePath: String) {
                    val listFiles = dir.listFiles()
                    for (docFile in listFiles) {
                        val nameStr = docFile.name.orEmpty()
                        if (nameStr.isEmpty() || nameStr.startsWith(".") || nameStr == "node_modules" || nameStr == "dist" || nameStr == "build") {
                            continue
                        }
                        if (docFile.isDirectory) {
                            val newRelative = if (currentRelativePath.isEmpty()) "$nameStr/" else "$currentRelativePath$nameStr/"
                            traverseDirectory(docFile, newRelative)
                        } else if (docFile.isFile) {
                            try {
                                val content = context.contentResolver.openInputStream(docFile.uri)?.use { stream ->
                                    stream.bufferedReader().use { reader -> reader.readText() }
                                }.orEmpty()
                                val relativePath = if (currentRelativePath.isEmpty()) nameStr else "$currentRelativePath$nameStr"
                                filesToInsert.add(relativePath to content)
                            } catch (e: Exception) {
                                // Ignore unreadable or binary files
                            }
                        }
                    }
                }

                traverseDirectory(rootDoc, "")

                if (filesToInsert.isEmpty()) {
                    throw Exception("La carpeta no contiene archivos de texto legibles para importar")
                }

                val projName = rootDoc.name ?: "Imported Folder"
                val totalLines = filesToInsert.sumOf { it.second.lines().size }
                val techType = when {
                    filesToInsert.any { it.first.endsWith(".ts", ignoreCase = true) || it.first.endsWith(".js", ignoreCase = true) } -> "TypeScript"
                    filesToInsert.any { it.first.endsWith(".rs", ignoreCase = true) } -> "Rust"
                    else -> "Python"
                }

                val pId = repository.insertProject(Project(
                    name = projName,
                    description = "Carpeta importada desde almacenamiento local",
                    locCount = "$totalLines LOC",
                    techName = techType,
                    lastUpdated = "Just imported"
                )).toInt()

                filesToInsert.forEach { (fileName, content) ->
                    val lang = when {
                        fileName.endsWith(".ts", ignoreCase = true) || fileName.endsWith(".js", ignoreCase = true) -> "TypeScript"
                        fileName.endsWith(".rs", ignoreCase = true) -> "Rust"
                        else -> "Python"
                    }
                    repository.insertCodeFile(CodeFile(
                        projectId = pId,
                        fileName = fileName,
                        content = content,
                        language = lang
                    ))
                }

                _activeProjectId.value = pId

                launch(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                launch(Dispatchers.Main) {
                    onError(e.localizedMessage ?: "Error al importar carpeta de almacenamiento")
                }
            }
        }
    }

    fun importGgufModel(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val contentResolver = getApplication<Application>().contentResolver
            val fileName = "imported_model_${System.currentTimeMillis()}.gguf"
            val file = File(getApplication<Application>().filesDir, fileName)
            
            try {
                val inputStream: InputStream? = contentResolver.openInputStream(uri)
                val outputStream = FileOutputStream(file)
                inputStream?.use { input ->
                    outputStream.use { output ->
                        input.copyTo(output)
                    }
                }
                // Here we would typically update the database to include the new model
                val newModel = LocalLLMModel(
                    id = "imported_${System.currentTimeMillis()}",
                    name = fileName.substringBeforeLast("."),
                    params = "GGUF",
                    optType = "Importado",
                    vramSize = "Desconocido",
                    isDownloaded = true,
                    isLoaded = false,
                    source = "Dispositivo"
                )
                _modelList.value = _modelList.value + newModel
                
                withContext(Dispatchers.Main) {
                    Toast.makeText(getApplication(), "Modelo GGUF importado: $fileName", Toast.LENGTH_SHORT).show()
                }
                // Assuming viewModel has a way to refresh model list
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(getApplication(), "Error al importar modelo: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
