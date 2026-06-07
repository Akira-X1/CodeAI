package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.AnnotatedString
import com.example.AppTab
import com.example.EditorViewModel
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun AppHeader(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    onSettingsClick: () -> Unit
) {
    val localGlassBorder = GlassBorder
    val localSecurityGreen = SecurityGreen
    val localDeepBlack = DeepBlack
    val localCyberLime = CyberLime
    val localOnSurfaceWhite = OnSurfaceWhite
    Surface(
        color = SurfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .drawBehind {
                drawLine(
                    color = localGlassBorder,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 2f
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccountTree,
                    contentDescription = "CodeAI Logo",
                    tint = OnSurfaceWhite,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "CodeAI",
                    style = Typography.headlineLarge.copy(color = OnSurfaceWhite),
                    modifier = Modifier.testTag("app_title")
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Air Gapped Status Badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(localDeepBlack)
                        .border(1.dp, localGlassBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(localSecurityGreen)
                    )
                    Text(
                        text = "LOCAL",
                        style = labelCapsStyle.copy(color = localSecurityGreen)
                    )
                }

                IconButton(
                    onClick = { onTabSelected(AppTab.MODELS) },
                    modifier = Modifier.testTag("cpu_status_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeveloperBoard,
                        contentDescription = "Memory metrics unit",
                        tint = localCyberLime
                    )
                }

                IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Configuración",
                        tint = localOnSurfaceWhite
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit
) {
    val localGlassBorder = GlassBorder
    Surface(
        color = SurfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .navigationBarsPadding()
            .drawBehind {
                drawLine(
                    color = localGlassBorder,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2f
                )
            }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationItem(
                label = "Archivos",
                icon = Icons.Default.FolderOpen,
                selected = currentTab == AppTab.FILES,
                onClick = { onTabSelected(AppTab.FILES) },
                tag = "nav_files"
            )
            NavigationItem(
                label = "Editor",
                icon = Icons.Default.Code,
                selected = currentTab == AppTab.EDITOR,
                onClick = { onTabSelected(AppTab.EDITOR) },
                tag = "nav_editor"
            )
            NavigationItem(
                label = "Chat de IA",
                icon = Icons.Default.Psychology,
                selected = currentTab == AppTab.CHAT,
                onClick = { onTabSelected(AppTab.CHAT) },
                tag = "nav_chat"
            )
            NavigationItem(
                label = "Terminal",
                icon = Icons.Default.Terminal,
                selected = currentTab == AppTab.TERMINAL,
                onClick = { onTabSelected(AppTab.TERMINAL) },
                tag = "nav_terminal"
            )
            NavigationItem(
                label = "Modelos",
                icon = Icons.Default.DeveloperBoard,
                selected = currentTab == AppTab.MODELS,
                onClick = { onTabSelected(AppTab.MODELS) },
                tag = "nav_models"
            )
        }
    }
}

@Composable
fun RowScope.NavigationItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val tint = if (selected) CyberLime else OnSurfaceMuted
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable(onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = labelCapsStyle.copy(color = tint)
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(CyberLime)
                )
            }
        }
    }
}

@Composable
fun FilesScreen(
    viewModel: EditorViewModel
) {
    val projects by viewModel.projects.collectAsState()
    val activeProjectId by viewModel.activeProjectId.collectAsState()
    val npuLoad by viewModel.npuLoad.collectAsState()
    val ramUsed by viewModel.localRamUsedGb.collectAsState()
    val modelList by viewModel.modelList.collectAsState()
    var showImportDialog by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current
    val totalRamGb = remember(context) {
        val activityManager = context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val memoryInfo = android.app.ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        memoryInfo.totalMem.toDouble() / (1024 * 1024 * 1024)
    }
    val hardwareChip = remember {
        val model = android.os.Build.MODEL
        val board = android.os.Build.BOARD
        val hardware = android.os.Build.HARDWARE
        if (hardware.isNotBlank() && hardware != "unknown") hardware.uppercase()
        else if (board.isNotBlank() && board != "unknown") board.uppercase()
        else model.uppercase()
    }

    val localSecurityGreen = SecurityGreen

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundObsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Proyectos Locales",
                    style = Typography.headlineMedium.copy(color = Color.White)
                )
                Text(
                    text = "Gestionando ${projects.size} repositorios en un almacenamiento local aislado.",
                    style = Typography.bodyMedium.copy(color = OnSurfaceMuted)
                )
            }
        }

        // Bento Grid Overview Info Panel
        // Telemetry removed as requested

        // Security card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x0600FF41))
                    .border(1.dp, Color(0x3300FF41), RoundedCornerShape(12.dp))
                    .drawBehind {
                        // Thick cyber edge on the left
                        drawLine(
                            color = localSecurityGreen,
                            start = Offset(0f, 0f),
                            end = Offset(0f, size.height),
                            strokeWidth = 10f
                        )
                    }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Strict Air Gap",
                    tint = SecurityGreen,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = "PROTOCOLO DE SEGURIDAD: AISLAMIENTO ESTRICTO",
                        style = labelCapsStyle.copy(color = SecurityGreen)
                    )
                    Text(
                        text = "Toda la ejecución de modelos reside en capas de memoria no mapeadas. Cifrado local aislado activo.",
                        style = Typography.bodyMedium.copy(color = OnSurfaceWhite)
                    )
                }
            }
        }

        // List Header
        item {
            Text(
                text = "Repositorios Disponibles",
                style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 11.sp),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Grid/List of projects
        items(projects) { project ->
            ProjectCard(
                project = project,
                isActive = project.id == activeProjectId,
                onClick = { viewModel.selectProject(project.id) },
                onDelete = {
                    viewModel.selectProject(project.id)
                    viewModel.deleteActiveProject()
                }
            )
        }

        // Action card import code button
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x0FFFFFFF))
                    .drawBehind {
                        // Drawing dash borders
                        val widthValue = size.width
                        val heightValue = size.height
                        val interval = 12f
                        // Custom drawing code
                    }
                    .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                    .clickable { showImportDialog = true }
                    .testTag("import_repository_card"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircleOutline,
                        contentDescription = "Import",
                        tint = OnSurfaceMuted,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "IMPORTAR REPOSITORIO",
                        style = labelCapsStyle.copy(color = OnSurfaceMuted)
                    )
                }
            }
        }
    }

    if (showImportDialog) {
        val context = LocalContext.current
        ImportProjectDialog(
            onDismiss = { showImportDialog = false },
            onImport = { name, desc, tech ->
                val loc = "${(1 + Math.random() * 15).toInt()}k LOC"
                viewModel.importNewRepository(name, desc, loc, tech)
                showImportDialog = false
            },
            onImportUri = { uri, isDirectory ->
                if (isDirectory) {
                    viewModel.importProjectFromDirectoryUri(
                        treeUri = uri,
                        onSuccess = {
                            Toast.makeText(context, "¡Carpeta importada con éxito!", Toast.LENGTH_SHORT).show()
                            showImportDialog = false
                        },
                        onError = { err ->
                            Toast.makeText(context, "Error al importar carpeta: $err", Toast.LENGTH_LONG).show()
                        }
                    )
                } else {
                    viewModel.importProjectFromUri(
                        uri = uri,
                        onSuccess = {
                            Toast.makeText(context, "¡Proyecto importado con éxito!", Toast.LENGTH_SHORT).show()
                            showImportDialog = false
                        },
                        onError = { err ->
                            Toast.makeText(context, "Error al importar archivo: $err", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            }
        )
    }
}

@Composable
fun ProjectCard(
    project: Project,
    isActive: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val borderGradient = if (isActive) {
        BorderStroke(1.5.dp, CyberLime)
    } else {
        BorderStroke(1.dp, GlassBorder)
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(8.dp))
            .testTag("project_card_${project.name}"),
        shape = RoundedCornerShape(8.dp),
        border = borderGradient,
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) SurfaceContainerHigh else SurfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Custom drawn technology visual chips
                    TechIcon(tech = project.techName)
                    Column {
                        Text(
                            text = project.name,
                            style = Typography.titleLarge.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = project.description,
                            style = Typography.bodyMedium.copy(color = OnSurfaceMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = project.lastUpdated,
                        style = labelCapsStyle.copy(fontSize = 8.sp, color = OnSurfaceMuted)
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp).testTag("delete_project_${project.name}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar Proyecto",
                            tint = ErrorRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(SurfaceContainerHighest)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = project.locCount, style = labelCapsStyle.copy(color = OnSurfaceWhite))
                    }
                    if (project.isSecure) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0x1D00FF41))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(text = "SEGURO", style = labelCapsStyle.copy(color = SecurityGreen))
                        }
                    }
                }

                if (isActive) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Active Folder arrow",
                        tint = CyberLime,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TechIcon(tech: String) {
    val (color, char) = when (tech) {
        "TypeScript" -> ElectricBlue to "TS"
        "Rust" -> ErrorRed to "RS"
        else -> CyberLime to "PY"
    }

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(DeepBlack)
            .border(1.dp, GlassBorder, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = char,
            style = labelCapsStyle.copy(color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        )
    }
}

data class TreeRow(
    val name: String,
    val fullPath: String,
    val isFolder: Boolean,
    val level: Int,
    val file: CodeFile? = null
)



@Composable
fun EditorScreen(
    viewModel: EditorViewModel
) {
    val activeFile by viewModel.activeFile.collectAsState()
    val projectFiles by viewModel.projectFiles.collectAsState()
    val openFileName by viewModel.openFileName.collectAsState()
    val showSuggestionBubble by viewModel.showSuggestionBubble.collectAsState()
    val isAiDrawerOpen by viewModel.isAiDrawerOpen.collectAsState()

    val localGlassBorder = GlassBorder
    val localCyberLime = CyberLime

    // var isSidebarExpanded by remember { mutableStateOf(false) } // Removed
    val isSidebarExpanded by viewModel.isSidebarExpanded.collectAsState()

    val activeProject by viewModel.activeProject.collectAsState()
    val gitState by viewModel.activeProjectGitState.collectAsState()

    val fileContent = activeFile?.content ?: ""
    var gitCommitMessage by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            // SIDEBAR AREA (Explorador + Git)
            if (isSidebarExpanded) {
                Column(
                    modifier = Modifier
                        .width(230.dp)
                        .fillMaxHeight()
                        .background(SurfaceContainerLowest)
                        .drawBehind {
                            drawLine(
                                color = localGlassBorder,
                                start = Offset(size.width, 0f),
                                end = Offset(size.width, size.height),
                                strokeWidth = 2f
                            )
                        }
                ) {
                    FileExplorerSidebar(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        viewModel = viewModel,
                        projectFiles = projectFiles,
                        openFileName = openFileName,
                        onFileSelected = { filePath ->
                            viewModel.selectEditorFile(filePath)
                        }
                    )

                    // 2. Integrated Git Support Area
                    Divider(color = GlassBorder)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceContainerLow)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Source,
                                    contentDescription = null,
                                    tint = CyberLime,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "GIT INTEGRADO",
                                    style = labelCapsStyle.copy(color = OnSurfaceWhite, fontSize = 9.sp)
                                )
                            }

                            if (gitState?.isInitialized == true) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0x1300FF41))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = gitState?.branch?.uppercase() ?: "MAIN",
                                        style = labelCapsStyle.copy(color = SecurityGreen, fontSize = 7.sp)
                                    )
                                }
                            }
                        }

                        if (gitState?.isInitialized == true) {
                            OutlinedTextField(
                                value = gitCommitMessage,
                                onValueChange = { gitCommitMessage = it },
                                placeholder = { Text("Mensaje commit...", style = Typography.bodyMedium.copy(color = OnSurfaceMuted, fontSize = 10.sp)) },
                                textStyle = Typography.bodyMedium.copy(color = OnSurfaceWhite, fontSize = 11.sp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberLime,
                                    unfocusedBorderColor = GlassBorder,
                                    focusedContainerColor = DeepBlack,
                                    unfocusedContainerColor = DeepBlack
                                ),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.fillMaxWidth().height(42.dp),
                                maxLines = 1
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (gitCommitMessage.isNotBlank()) {
                                            viewModel.commitChangesInActiveProject(gitCommitMessage)
                                            gitCommitMessage = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberLime, contentColor = OnCyberLime),
                                    shape = RoundedCornerShape(4.dp),
                                    modifier = Modifier.weight(1f).height(28.dp).testTag("git_commit_sidebar")
                                ) {
                                    Text("Commit", style = labelCapsStyle.copy(fontSize = 8.sp, color = OnCyberLime))
                                }

                                if ((gitState?.unpushedCommitsCount ?: 0) > 0) {
                                    Button(
                                        onClick = { viewModel.pushChangesInActiveProject() },
                                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue, contentColor = OnSurfaceWhite),
                                        shape = RoundedCornerShape(4.dp),
                                        modifier = Modifier.weight(1f).height(28.dp).testTag("git_push_sidebar")
                                    ) {
                                        Text("Push (${gitState?.unpushedCommitsCount})", style = labelCapsStyle.copy(fontSize = 7.sp, color = OnSurfaceWhite))
                                    }
                                }
                            }

                            if (gitState?.modifiedFilePaths?.isNotEmpty() == true) {
                                Column(modifier = Modifier.fillMaxWidth().padding(top = 2.dp)) {
                                    Text(
                                        text = "MODIFICADOS:",
                                        style = labelCapsStyle.copy(color = WarningAmber, fontSize = 7.sp)
                                    )
                                    gitState?.modifiedFilePaths?.forEach { file ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = file,
                                                style = Typography.bodySmall.copy(color = OnSurfaceWhite, fontSize = 9.sp),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "M",
                                                style = Typography.bodySmall.copy(color = WarningAmber, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                            )
                                        }
                                    }
                                }
                            }

                            gitState?.commits?.take(2)?.let { commits ->
                                Divider(color = GlassBorder, modifier = Modifier.padding(vertical = 4.dp))
                                Text(
                                    text = "ÚLTIMOS COMMITS (GIT LOG):",
                                    style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 7.sp)
                                )
                                commits.forEach { commit ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(Color(0x1DF4F6F9))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = commit.id,
                                                style = labelCapsStyle.copy(color = ElectricBlue, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            )
                                        }
                                        Text(
                                            text = commit.message,
                                            style = Typography.bodySmall.copy(color = OnSurfaceWhite, fontSize = 10.sp),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Control VCS no iniciado.",
                                style = Typography.bodySmall.copy(color = OnSurfaceMuted, fontSize = 9.sp)
                            )
                            Button(
                                onClick = { viewModel.initializeGitInActiveProject() },
                                colors = ButtonDefaults.buttonColors(containerColor = CyberLime, contentColor = OnCyberLime),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.fillMaxWidth().height(28.dp).testTag("git_init_sidebar")
                            ) {
                                Text("git init", style = labelCapsStyle.copy(fontSize = 8.sp, color = OnCyberLime))
                            }
                        }
                    }
                }
            }

            // RIGHT HAND SIDE WORKSPACE CONTROLLER
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(DeepBlack)
            ) {
                // Documents layout block
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(SurfaceContainerLowest)
                ) {
                    IconButton(
                        onClick = { viewModel.toggleSidebar() },
                        modifier = Modifier
                            .size(36.dp)
                            .align(Alignment.CenterVertically)
                            .testTag("toggle_sidebar_btn")
                    ) {
                        Icon(
                            imageVector = if (isSidebarExpanded) Icons.Default.MenuOpen else Icons.Default.Menu,
                            contentDescription = "Toggle Sidebar",
                            tint = CyberLime
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        projectFiles.forEach { file ->
                            val isSelected = file.fileName == openFileName
                            Row(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .background(if (isSelected) DeepBlack else SurfaceContainerLowest)
                                    .drawBehind {
                                        if (isSelected) {
                                            drawLine(
                                                color = localCyberLime,
                                                start = Offset(0f, 0f),
                                                end = Offset(size.width, 0f),
                                                strokeWidth = 4f
                                            )
                                        }
                                        drawLine(
                                            color = localGlassBorder,
                                            start = Offset(size.width, 0f),
                                            end = Offset(size.width, size.height),
                                            strokeWidth = 1f
                                        )
                                    }
                                    .clickable { viewModel.selectEditorFile(file.fileName) }
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        file.fileName.endsWith(".ts") -> Icons.Default.Code
                                        file.fileName.endsWith(".md") -> Icons.Default.Description
                                        else -> Icons.Default.DeveloperMode
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) CyberLime else OnSurfaceMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = file.fileName,
                                    style = labelCapsStyle.copy(color = if (isSelected) OnSurfaceWhite else OnSurfaceMuted)
                                )
                            }
                        }
                    }

                    /*
                    // Smart Fix button
                    Button(
                        onClick = { viewModel.applySmartFix() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricBlue.copy(alpha = 0.2f),
                            contentColor = ElectricBlue
                        ),
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(end = 8.dp)
                            .height(28.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AutoFixHigh, contentDescription = "Smart Fix", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("SMART FIX", style = labelCapsStyle.copy(fontSize = 10.sp))
                    }
                    */

                    if (activeFile?.fileName?.endsWith(".html") == true) {
                        var showHtmlPreview by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = { showHtmlPreview = true },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = "Previsualizar HTML", tint = CyberLime)
                        }
                        if (showHtmlPreview) {
                            Dialog(onDismissRequest = { showHtmlPreview = false }) {
                                AndroidView(
                                    factory = { context ->
                                        android.webkit.WebView(context).apply {
                                            webViewClient = android.webkit.WebViewClient()
                                            settings.javaScriptEnabled = true
                                            loadDataWithBaseURL(null, fileContent, "text/html", "UTF-8", null)
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize().background(Color.White)
                                )
                            }
                        }
                    }
                }

                // Scrollable main text editor view
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        val lines = fileContent.split("\n")
                        val breakpoints by viewModel.breakpoints.collectAsState()

                        Column(
                            modifier = Modifier
                                .width(44.dp)
                                .drawBehind {
                                    drawLine(
                                        color = localGlassBorder,
                                        start = Offset(size.width, 0f),
                                        end = Offset(size.width, size.height),
                                        strokeWidth = 1f
                                    )
                                }
                                .padding(vertical = 12.dp)
                        ) {
                            lines.indices.forEach { index ->
                                val lineNum = index + 1
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .size(24.dp)
                                        .clickable { viewModel.toggleBreakpoint(lineNum) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (breakpoints.contains(lineNum)) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .background(Color.Red, CircleShape)
                                        )
                                    } else {
                                        Text(
                                            text = lineNum.toString(),
                                            style = CodeBlockStyle.copy(color = OnSurfaceMuted.copy(alpha = 0.4f), fontSize = 12.sp)
                                        )
                                    }
                                }
                            }
                        }

                        BasicTextField(
                            value = fileContent,
                            onValueChange = { viewModel.updateCodeText(it) },
                            textStyle = CodeBlockStyle.copy(color = OnSurfaceWhite),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 16.dp)
                                .testTag("code_editor_field"),
                            cursorBrush = SolidColor(CyberLime),
                            visualTransformation = SyntaxHighlighterVisualTransformation(),
                            readOnly = activeFile == null
                        )
                    }

                    if (showSuggestionBubble && openFileName == "App.py" && fileContent.endsWith("results = engine.pred")) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(24.dp)
                                .width(220.dp)
                                .shadow(12.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfaceContainer)
                                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                .padding(16.dp)
                                .testTag("suggestion_bubble")
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = CyberLime,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "SUGERENCIA DE IA",
                                        style = labelCapsStyle.copy(color = CyberLime)
                                    )
                                }
                                Text(
                                    text = "¿Completar con predict() y conversión de tensores?",
                                    style = Typography.bodyMedium.copy(color = OnSurfaceWhite)
                                )
                                Button(
                                    onClick = { viewModel.acceptSuggestion() },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberLime, contentColor = OnCyberLime),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(32.dp)
                                        .testTag("accept_suggestion_button"),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(text = "TAB PARA ACEPTAR", style = labelCapsStyle.copy(color = OnCyberLime))
                                }
                            }
                        }
                    }
                }

                SymbolBar(onSymbolClick = { symbol -> viewModel.appendSymbolToEditor(symbol) })
            }
        }



        AnimatedVisibility(
            visible = isAiDrawerOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            AiDrawerPanel(
                viewModel = viewModel,
                onClose = { viewModel.closeAiDrawer() }
            )
        }
    }
}

@Composable
fun SymbolBar(
    onSymbolClick: (String) -> Unit
) {
    val localGlassBorder = GlassBorder
    val symbols = listOf("{", "}", "[", "]", "(", ")", "/", ";", "\"", ":", "=")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(SurfaceContainerLowest)
            .drawBehind {
                drawLine(
                    color = localGlassBorder,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2f
                )
            }
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        symbols.forEach { sym ->
            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 36.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SurfaceContainerHigh)
                    .clickable { onSymbolClick(sym) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = sym,
                    style = labelCapsStyle.copy(color = OnSurfaceWhite, fontSize = 14.sp)
                )
            }
        }
    }
}

@Composable
fun AiDrawerPanel(
    viewModel: EditorViewModel,
    onClose: () -> Unit
) {
    val proposedRefactor by viewModel.proposedRefactor.collectAsState()
    val auditText by viewModel.aiAuditText.collectAsState()
    val chatLogs by viewModel.chatLogs.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    var chatInput by remember { mutableStateOf(TextFieldValue("")) }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val localGlassBorder = GlassBorder
    val localCyberLime = CyberLime

    // Slide auto scroll to end
    LaunchedEffect(chatLogs.size, isChatLoading) {
        if (chatLogs.isNotEmpty()) {
            listState.animateScrollToItem(chatLogs.size)
        }
    }

    Surface(
        color = DeepBlack,
        modifier = Modifier
            .fillMaxHeight()
            .width(320.dp)
            .drawBehind {
                // Drawing borders separating main and panel
                drawLine(
                    color = localGlassBorder,
                    start = Offset(0f, 0f),
                    end = Offset(0f, size.height),
                    strokeWidth = 2f
                )
            }
            .testTag("ai_drawer_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Agente de IA",
                    style = Typography.headlineMedium.copy(color = Color.White)
                )
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_ai_drawer")) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = OnSurfaceWhite)
                }
            }

            // Contextual audit logs panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceContainer)
                    .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                    .drawBehind {
                        drawLine(
                            color = localCyberLime,
                            start = Offset(00f, 00f),
                            end = Offset(0f, size.height),
                            strokeWidth = 8f
                        )
                    }
                    .padding(12.dp)
            ) {
                Text(
                    text = "Objetivo de Auditoría Contextual",
                    style = labelCapsStyle.copy(color = CyberLime)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = auditText,
                    style = Typography.bodyMedium.copy(color = OnSurfaceWhite)
                )
            }

            // Refactor suggestions section card box
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "REFACTORIZACIÓN PROPUESTA",
                    style = labelCapsStyle.copy(color = OnSurfaceMuted)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(SurfaceContainerHigh)
                        .border(1.dp, GlassBorder, RoundedCornerShape(6.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = highlightSyntax(proposedRefactor),
                        style = CodeBlockStyle.copy(color = ElectricBlueContainer)
                    )
                }
                Button(
                    onClick = { viewModel.applyRefactorCode() },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberLime, contentColor = OnCyberLime),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .testTag("apply_refactor_button"),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(text = "Aplicar Cambios", style = labelCapsStyle.copy(color = OnCyberLime))
                }
            }

            Divider(color = GlassBorder)

            // Dynamic Chat Messages Loop list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(chatLogs) { log ->
                    val isUser = log.sender == "user"
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
                        Text(
                            text = if (isUser) "DESARROLLADOR" else "IA LOCAL",
                            style = labelCapsStyle.copy(
                                fontSize = 8.sp,
                                color = if (isUser) ElectricBlue else CyberLime
                            )
                        )
                        Box(
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .clip(
                                    RoundedCornerShape(
                                        topStart = 8.dp,
                                        topEnd = 8.dp,
                                        bottomStart = if (isUser) 8.dp else 0.dp,
                                        bottomEnd = if (isUser) 0.dp else 8.dp
                                    )
                                )
                                .background(if (isUser) SurfaceContainerHigh else SurfaceContainer)
                                .padding(10.dp)
                        ) {
                            MarkdownChatMessage(
                                text = log.message,
                                viewModel = if (isUser) null else viewModel
                            )
                        }
                    }
                }

                if (isChatLoading) {
                    item {
                        Text(
                            text = "La IA está pensando...",
                            style = labelCapsStyle.copy(color = CyberLime),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // Input panel
            val isAgentModeActive by viewModel.isAgentModeActive.collectAsState()
            
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { viewModel.toggleAgentMode() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "MODO AGENTE AUTÓNOMO", style = labelCapsStyle.copy(color = if (isAgentModeActive) CyberLime else OnSurfaceMuted))
                    androidx.compose.material3.Switch(
                        checked = isAgentModeActive,
                        onCheckedChange = { viewModel.toggleAgentMode() },
                        colors = androidx.compose.material3.SwitchDefaults.colors(
                            checkedThumbColor = DeepBlack,
                            checkedTrackColor = CyberLime,
                            uncheckedThumbColor = OnSurfaceMuted,
                            uncheckedTrackColor = SurfaceContainerHigh
                        )
                    )
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        placeholder = { Text(if (isAgentModeActive) "Crear carpeta o archivo..." else "Preguntar a la IA...", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                        textStyle = Typography.bodyMedium.copy(color = OnSurfaceWhite),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input"),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricBlue,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = DeepBlack,
                            unfocusedContainerColor = DeepBlack
                        ),
                        singleLine = true
                    )
                    IconButton(
                        onClick = { viewModel.clearChat(viewModel.activeProjectId.value) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerHigh)
                            .testTag("clear_chat_button_drawer")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Limpiar Chat",
                            tint = OnSurfaceMuted
                        )
                    }
                    IconButton(
                        onClick = {
                            val txt = chatInput.text
                            if (txt.isNotBlank()) {
                                viewModel.askAi(txt)
                                chatInput = TextFieldValue("")
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerHigh)
                            .testTag("send_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Enviar",
                            tint = CyberLime
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TerminalScreen(
    viewModel: EditorViewModel
) {
    val activeTerminal by viewModel.activeTerminalTab.collectAsState()
    val logs by viewModel.terminalLogs.collectAsState()
    val cursorVisible by viewModel.showLogBlinkingCursor.collectAsState()
    var commandInput by remember { mutableStateOf("") }

    val localCyberLime = CyberLime
    val termTabs = listOf("alpine-01", "node-server", "py-processor")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        // Alpine tabs nav row selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(SurfaceContainerLowest),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Start
            ) {
                termTabs.forEach { tab ->
                    val isSelected = tab == activeTerminal
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(if (isSelected) SurfaceContainerHigh else SurfaceContainerLowest)
                            .drawBehind {
                                if (isSelected) {
                                    drawLine(
                                        color = localCyberLime,
                                        start = Offset(0f, 0f),
                                        end = Offset(size.width, 0f),
                                        strokeWidth = 4f
                                    )
                                }
                            }
                            .clickable { viewModel.selectTerminalTab(tab) }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = if (isSelected) CyberLime else OnSurfaceMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = tab,
                                style = labelCapsStyle.copy(color = if (isSelected) OnSurfaceWhite else OnSurfaceMuted)
                            )
                        }
                    }
                }
            }

            // Right utility actions clear
            IconButton(
                onClick = { viewModel.clearActiveTerminal() },
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("clear_terminal_button")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Clear Terminal",
                    tint = OnSurfaceMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Output logger box screen
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("terminal_screen_area"),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Ascii art header printed inside logs
            item {
                Text(
                    text = """
  ____          _      _    ___ 
 / ___|___   __| | ___/ \  |_ _|
| |   / _ \ / _` |/ _ \ _ \  | | 
| |__| (_) | (_| |  __/ ___ \ | | 
 \____\___/ \__,_|\___/_/   \_\___|
                    """.trimIndent(),
                    style = TerminalStyle.copy(color = CyberLime.copy(alpha = 0.7f))
                )
                Text(
                    text = "Bienvenido a CodeAI (Edición Aislada)\nSistema de archivos: proot-overlay | Memoria: NPU de 8GB Optimizada\n",
                    style = TerminalStyle.copy(color = OnSurfaceMuted)
                )
            }

            items(logs) { log ->
                when (log.type) {
                    "cmd" -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "➜", style = TerminalStyle.copy(color = SecurityGreen))
                            Text(text = "~/workspace/project-alpha", style = TerminalStyle.copy(color = CyberLime))
                            Text(text = "git:(main)", style = TerminalStyle.copy(color = ElectricBlue))
                            Text(text = log.text, style = TerminalStyle.copy(color = OnSurfaceWhite))
                        }
                    }
                    "success" -> {
                        Text(text = log.text, style = TerminalStyle.copy(color = SecurityGreen))
                    }
                    "warn" -> {
                        Text(text = log.text, style = TerminalStyle.copy(color = WarningAmber))
                    }
                    "err" -> {
                        Text(text = log.text, style = TerminalStyle.copy(color = ErrorRed))
                    }
                    "info" -> {
                        Text(text = log.text, style = TerminalStyle.copy(color = ElectricBlueContainer))
                    }
                    else -> {
                        Text(text = log.text, style = TerminalStyle.copy(color = OnSurfaceMuted))
                    }
                }
            }

            // Input command prompt row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "➜", style = TerminalStyle.copy(color = SecurityGreen))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "~/workspace/project-alpha", style = TerminalStyle.copy(color = CyberLime))
                    Spacer(modifier = Modifier.width(4.dp))
                    BasicTextField(
                        value = commandInput,
                        onValueChange = { commandInput = it },
                        textStyle = TerminalStyle.copy(color = OnSurfaceWhite),
                        cursorBrush = SolidColor(CyberLime),
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 6.dp)
                            .testTag("terminal_input_field"),
                        singleLine = true
                    )
                    // Custom flashing prompt
                    if (cursorVisible && commandInput.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(width = 6.dp, height = 14.dp)
                                .background(CyberLime)
                        )
                    }

                    // Simulated Enter Button for Touch optimization
                    IconButton(
                        onClick = {
                            if (commandInput.isNotBlank()) {
                                viewModel.executeConsoleCommand(commandInput)
                                commandInput = ""
                            }
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Execute",
                            tint = CyberLime,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Console utility tool keyboard dock above Bottom Navigation
        SymbolsKeyboardDock(
            onKeyPress = { key ->
                if (key == "TAB") {
                    commandInput += "    "
                } else if (key == "CTRL") {
                    // Sim Ctrl modifier
                } else {
                    commandInput += key
                }
            }
        )
    }
}

@Composable
fun SymbolsKeyboardDock(
    onKeyPress: (String) -> Unit
) {
    val localGlassBorder = GlassBorder
    val keys = listOf("TAB", "CTRL", "/", "-", "_", "|", "$", "{", "}", "[", "]")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(SurfaceContainerLowest)
            .drawBehind {
                drawLine(
                    color = localGlassBorder,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 2f
                )
            }
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        keys.forEach { key ->
            Box(
                modifier = Modifier
                    .wrapContentWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SurfaceContainerHigh)
                    .clickable { onKeyPress(key) }
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = key,
                    style = TerminalStyle.copy(color = CyberLime, fontSize = 12.sp)
                )
            }
        }
    }
}

@Composable
fun ModelsScreen(
    viewModel: EditorViewModel
) {
    val isQwenLoaded by viewModel.isQwenLoaded.collectAsState()
    val isGemmaLoaded by viewModel.isGemmaLoaded.collectAsState()
    val npuUse by viewModel.npuLoad.collectAsState()
    val ramUse by viewModel.localRamUsedGb.collectAsState()
    val modelList by viewModel.modelList.collectAsState()
    val npuLogs by viewModel.npuLogs.collectAsState()

    val context = androidx.compose.ui.platform.LocalContext.current
    val totalRamGb = remember(context) {
        val activityManager = context.getSystemService(android.content.Context.ACTIVITY_SERVICE) as android.app.ActivityManager
        val memoryInfo = android.app.ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)
        memoryInfo.totalMem.toDouble() / (1024 * 1024 * 1024)
    }
    val hardwareChip = remember {
        val model = android.os.Build.MODEL
        val board = android.os.Build.BOARD
        val hardware = android.os.Build.HARDWARE
        if (hardware.isNotBlank() && hardware != "unknown") hardware.uppercase()
        else if (board.isNotBlank() && board != "unknown") board.uppercase()
        else model.uppercase()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundObsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Recursos de Modelos",
                    style = Typography.headlineMedium.copy(color = Color.White)
                )
                Text(
                    text = "Gestione modelos de lenguaje pequeños (SLM) locales para inferencia offline con latencia cero.",
                    style = Typography.bodyMedium.copy(color = OnSurfaceMuted)
                )
            }
        }

        // Live stats cards
        item {
            val telemetryState by viewModel.telemetryState.collectAsState()
            LiveTelemetryDashboard(
                telemetryState = telemetryState,
                totalRamGb = totalRamGb,
                hardwareChip = hardwareChip,
                onExportLogsClick = { viewModel.exportTelemetryLogs() }
            )
        }

        // Configuration card for active model parameters
        item {
            var temperature by remember { mutableStateOf(0.7f) }
            var topK by remember { mutableStateOf(40f) }
            var maxTokens by remember { mutableStateOf(2048f) }
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceContainer)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = "PARÁMETROS DEL MODELO ACTIVO", style = labelCapsStyle.copy(color = OnSurfaceWhite))
                
                // Temperature
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Temperatura", style = Typography.bodyMedium.copy(color = OnSurfaceMuted))
                        Text(text = String.format(java.util.Locale.US, "%.2f", temperature), style = Typography.bodyMedium.copy(color = CyberLime))
                    }
                    androidx.compose.material3.Slider(
                        value = temperature,
                        onValueChange = { temperature = it },
                        valueRange = 0f..2f,
                        colors = androidx.compose.material3.SliderDefaults.colors(
                            thumbColor = CyberLime,
                            activeTrackColor = CyberLime,
                            inactiveTrackColor = SurfaceContainerHighest
                        )
                    )
                }

                // Top K
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Top-K", style = Typography.bodyMedium.copy(color = OnSurfaceMuted))
                        Text(text = topK.toInt().toString(), style = Typography.bodyMedium.copy(color = ElectricBlue))
                    }
                    androidx.compose.material3.Slider(
                        value = topK,
                        onValueChange = { topK = it },
                        valueRange = 1f..100f,
                        colors = androidx.compose.material3.SliderDefaults.colors(
                            thumbColor = ElectricBlue,
                            activeTrackColor = ElectricBlue,
                            inactiveTrackColor = SurfaceContainerHighest
                        )
                    )
                }

                // Max Tokens
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "Max Tokens", style = Typography.bodyMedium.copy(color = OnSurfaceMuted))
                        Text(text = maxTokens.toInt().toString(), style = Typography.bodyMedium.copy(color = Color(0xFFD0BCFF)))
                    }
                    androidx.compose.material3.Slider(
                        value = maxTokens,
                        onValueChange = { maxTokens = it },
                        valueRange = 256f..8192f,
                        colors = androidx.compose.material3.SliderDefaults.colors(
                            thumbColor = Color(0xFFD0BCFF),
                            activeTrackColor = Color(0xFFD0BCFF),
                            inactiveTrackColor = SurfaceContainerHighest
                        )
                    )
                }
            }
        }

        item {
            Text(
                text = "Modelos Locales (Descargados)",
                style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 11.sp),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Active models currently downloaded
        val downloadedModels = modelList.filter { it.isDownloaded && it.source != "Cloud API" }
        if (downloadedModels.isNotEmpty()) {
            downloadedModels.forEach { model ->
                item {
                    ModelInstanceCard(
                        name = model.name,
                        params = model.params,
                        optType = model.optType,
                        vramSize = model.vramSize,
                        isLoaded = model.isLoaded,
                        onToggle = { viewModel.toggleModelLoaded(model.id) }
                    )
                }
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Sin modelos instalados localmente.", style = Typography.bodyMedium.copy(color = OnSurfaceMuted))
                }
            }
        }

        item {
            Text(
                text = "Modelos en la Nube",
                style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 11.sp),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        val cloudModels = modelList.filter { it.source == "Cloud API" }
        if (cloudModels.isNotEmpty()) {
            cloudModels.forEach { model ->
                item {
                    ModelInstanceCard(
                        name = model.name,
                        params = model.params,
                        optType = model.optType,
                        vramSize = model.vramSize,
                        isLoaded = model.isLoaded,
                        onToggle = { viewModel.toggleModelLoaded(model.id) }
                    )
                }
            }
        }

        // Models currently downloading
        val downloadingModels = modelList.filter { it.isDownloading && it.source != "Cloud API" }
        
        // Import GGUF button
        item {
            val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                uri?.let { viewModel.importGgufModel(it) }
            }
            Button(
                onClick = { launcher.launch("*/*") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHighest)
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("IMPORTAR MODELO GGUF")
            }
        }
        if (downloadingModels.isNotEmpty()) {
            downloadingModels.forEach { model ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
                        border = BorderStroke(1.dp, CyberLime.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CloudDownload,
                                        contentDescription = null,
                                        tint = CyberLime,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column {
                                        Text(text = model.name, style = Typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                                        Text(text = "Descargando desde ${model.source}... ${model.downloadProgress.toInt()}%", style = Typography.bodyMedium.copy(color = OnSurfaceMuted))
                                    }
                                }
                                Text(text = "${model.downloadProgress.toInt()}%", style = labelCapsStyle.copy(color = CyberLime))
                            }
                            
                            LinearProgressIndicator(
                                progress = model.downloadProgress / 100f,
                                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                color = CyberLime,
                                trackColor = SurfaceContainerHighest
                            )
                        }
                    }
                }
            }
        }

        // Google Model Hub Tab / Accordion section
        val googleModels = modelList.filter { it.source == "Google Model Hub" && !it.isDownloaded && !it.isDownloading }
        if (googleModels.isNotEmpty()) {
            item {
                Text(
                    text = "Centro de Descargas de Google (Google Model Hub)",
                    style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 11.sp),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            googleModels.forEach { model ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("google_hub_${model.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
                        border = BorderStroke(1.dp, GlassBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = CyberLime,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Column {
                                        Text(text = model.name, style = Typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                                        Text(text = "${model.params} | ${model.optType}", style = Typography.bodyMedium.copy(color = OnSurfaceMuted))
                                    }
                                }
                                
                                Button(
                                    onClick = { viewModel.downloadModel(model.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CyberLime,
                                        contentColor = OnCyberLime
                                    ),
                                    shape = RoundedCornerShape(6.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(12.dp), tint = OnCyberLime)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "DESCARGAR", style = labelCapsStyle.copy(fontSize = 9.sp, color = OnCyberLime))
                                }
                            }
                            
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Peso local: ${model.vramSize}", style = Typography.bodySmall.copy(color = OnSurfaceMuted))
                                Text(text = "Repositorio Oficial Google AI", style = Typography.bodySmall.copy(color = ElectricBlue, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Hugging Face Importer
        item {
            Text(
                text = "Importar Modelo de Hugging Face",
                style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 11.sp),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            var hfRepoId by remember { mutableStateOf("") }
            var hfCustomName by remember { mutableStateOf("") }
            var hfFileName by remember { mutableStateOf("") }
            var hfVramEstimate by remember { mutableStateOf("1.8 GB") }
            var hfSelectedQuant by remember { mutableStateOf("Q4_K_M") }
            val quants = listOf("Q2_K", "Q4_K_M", "Q5_K_M", "Q8_0", "FP16")
            
            Card(
                modifier = Modifier.fillMaxWidth().testTag("hf_importer_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
                border = BorderStroke(1.dp, GlassBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "IMPORTADOR HUGGING FACE GGUF / CHECKPOINT", style = labelCapsStyle.copy(color = OnSurfaceWhite))
                    Text(
                        text = "Ingrese un repositorio de HF para simular la descompresión, adaptación de capas y despliegue directo en la NPU local.",
                        style = Typography.bodyMedium.copy(color = OnSurfaceMuted)
                    )
                    
                    OutlinedTextField(
                        value = hfRepoId,
                        onValueChange = { hfRepoId = it },
                        placeholder = { Text("ej. microsoft/Phi-3-mini-4k-instruct", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                        label = { Text("Repositorio Hugging Face (ID)", style = labelCapsStyle.copy(fontSize = 9.sp, color = OnSurfaceMuted)) },
                        textStyle = Typography.bodyLarge.copy(color = OnSurfaceWhite),
                        modifier = Modifier.fillMaxWidth().testTag("hf_repo_input"),
                        shape = RoundedCornerShape(6.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberLime,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = DeepBlack,
                            unfocusedContainerColor = DeepBlack
                        ),
                        singleLine = true
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = hfCustomName,
                            onValueChange = { hfCustomName = it },
                            placeholder = { Text("ej. Phi 3 Mini", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                            label = { Text("Nombre Local", style = labelCapsStyle.copy(fontSize = 9.sp, color = OnSurfaceMuted)) },
                            textStyle = Typography.bodyLarge.copy(color = OnSurfaceWhite),
                            modifier = Modifier.weight(1f).testTag("hf_name_input"),
                            shape = RoundedCornerShape(6.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberLime,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = DeepBlack,
                                unfocusedContainerColor = DeepBlack
                            ),
                            singleLine = true
                        )
                        
                        OutlinedTextField(
                            value = hfVramEstimate,
                            onValueChange = { hfVramEstimate = it },
                            placeholder = { Text("ej. 2.2 GB", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                            label = { Text("Peso Estimado VRAM", style = labelCapsStyle.copy(fontSize = 9.sp, color = OnSurfaceMuted)) },
                            textStyle = Typography.bodyLarge.copy(color = OnSurfaceWhite),
                            modifier = Modifier.weight(1f).testTag("hf_vram_input"),
                            shape = RoundedCornerShape(6.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberLime,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = DeepBlack,
                                unfocusedContainerColor = DeepBlack
                            ),
                            singleLine = true
                        )
                    }

                    OutlinedTextField(
                        value = hfFileName,
                        onValueChange = { hfFileName = it },
                        placeholder = { Text("ej. phi3-mini-q4.gguf (opcional)", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                        label = { Text("Archivo GGUF del Repositorio", style = labelCapsStyle.copy(fontSize = 9.sp, color = OnSurfaceMuted)) },
                        textStyle = Typography.bodyLarge.copy(color = OnSurfaceWhite),
                        modifier = Modifier.fillMaxWidth().testTag("hf_filename_input"),
                        shape = RoundedCornerShape(6.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberLime,
                            unfocusedBorderColor = GlassBorder,
                            focusedContainerColor = DeepBlack,
                            unfocusedContainerColor = DeepBlack
                        ),
                        singleLine = true
                    )
                    
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = "ESTABLECER NIVEL DE CUANTIZACIÓN", style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 8.sp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quants.forEach { q ->
                                val isSelected = q == hfSelectedQuant
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(30.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isSelected) CyberLime.copy(alpha = 0.2f) else SurfaceContainerHighest)
                                        .border(0.5.dp, if (isSelected) CyberLime else GlassBorder, RoundedCornerShape(4.dp))
                                        .clickable { hfSelectedQuant = q }
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = q, style = labelCapsStyle.copy(fontSize = 8.sp, color = if (isSelected) CyberLime else OnSurfaceMuted))
                                }
                            }
                        }
                    }
                    
                    Button(
                        onClick = {
                            if (hfRepoId.isNotBlank()) {
                                viewModel.importFromHuggingFace(
                                    repoId = hfRepoId,
                                    name = hfCustomName,
                                    fileSelection = if (hfFileName.isBlank()) "auto_detect_q4.gguf" else hfFileName,
                                    quant = hfSelectedQuant,
                                    vram = hfVramEstimate
                                )
                                // Reset inputs
                                hfRepoId = ""
                                hfCustomName = ""
                                hfFileName = ""
                            } else {
                                android.widget.Toast.makeText(viewModel.getApplication(), "Por favor, ingrese un ID de repositorio de Hugging Face.", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyberLime,
                            contentColor = OnCyberLime
                        ),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.fillMaxWidth().testTag("hf_import_submit_button")
                    ) {
                        Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, tint = OnCyberLime, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "IMPORTAR DESDE HUGGING FACE", style = labelCapsStyle.copy(color = OnCyberLime, fontSize = 11.sp))
                    }
                }
            }
        }

        // NPU hardware execution log buffer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DeepBlack)
                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Logs de Ejecución del Núcleo de la NPU Local", style = labelCapsStyle.copy(color = OnSurfaceWhite))
                    Text(
                        text = "LIMPIAR BUFFER",
                        style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 8.sp),
                        modifier = Modifier.clickable { viewModel.clearNpuLogs() }
                    )
                }
                
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    npuLogs.forEach { log ->
                        Text(
                            text = log,
                            style = TerminalStyle.copy(color = OnSurfaceMuted)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModelInstanceCard(
    name: String,
    params: String,
    optType: String,
    vramSize: String,
    isLoaded: Boolean,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("model_card_$name"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer),
        border = BorderStroke(1.dp, if (isLoaded) CyberLime.copy(alpha = 0.5f) else GlassBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = if (isLoaded) CyberLime else OnSurfaceMuted,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(text = name, style = Typography.bodyLarge.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isLoaded) Color(0x1AC3F400) else SurfaceContainerHighest)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isLoaded) "ACTIVO" else "EN ESPERA",
                                    style = labelCapsStyle.copy(fontSize = 8.sp, color = if (isLoaded) CyberLime else OnSurfaceMuted)
                                )
                            }
                        }
                        Text(text = "$params | $optType", style = Typography.bodyMedium.copy(color = OnSurfaceMuted))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "CARGA DE VRAM:", style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 8.sp))
                    Text(text = vramSize, style = labelCapsStyle.copy(color = OnSurfaceWhite))
                }

                Button(
                    onClick = onToggle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLoaded) SurfaceContainerHighest else CyberLime,
                        contentColor = if (isLoaded) OnSurfaceWhite else OnCyberLime
                    ),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(
                        text = if (isLoaded) "DESCARGAR" else "CARGAR MODELO",
                        style = labelCapsStyle.copy(color = if (isLoaded) OnSurfaceWhite else OnCyberLime)
                    )
                }
            }
        }
    }
}

@Composable
fun ImportProjectDialog(
    onDismiss: () -> Unit,
    onImport: (String, String, String) -> Unit,
    onImportUri: (android.net.Uri, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var selectedTech by remember { mutableStateOf("Python") }
    val techs = listOf("Python", "TypeScript", "Rust")

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            onImportUri(uri, false)
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            onImportUri(uri, true)
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .width(320.dp)
                .wrapContentHeight()
                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            color = SurfaceContainer
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Importar Repositorio",
                    style = Typography.headlineMedium.copy(color = Color.White)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del Repositorio", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                    textStyle = Typography.bodyLarge.copy(color = OnSurfaceWhite),
                    modifier = Modifier.fillMaxWidth().testTag("repository_name_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Descripción Corta", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                    textStyle = Typography.bodyLarge.copy(color = OnSurfaceWhite),
                    modifier = Modifier.fillMaxWidth().testTag("repository_desc_input"),
                    shape = RoundedCornerShape(8.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = "SELECCIONAR MOTOR DE LENGUAJE", style = labelCapsStyle.copy(color = OnSurfaceMuted))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        techs.forEach { tech ->
                            val isSel = tech == selectedTech
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) CyberLime else SurfaceContainerHigh)
                                    .clickable { selectedTech = tech },
                                contentAlignment = Alignment.Center
                            ) {
                                  Text(
                                    text = tech,
                                    style = labelCapsStyle.copy(
                                        fontSize = 10.sp,
                                        color = if (isSel) OnCyberLime else OnSurfaceWhite
                                    )
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceContainerHigh),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(text = "Cancelar", style = labelCapsStyle.copy(color = OnSurfaceWhite))
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onImport(name, desc, selectedTech)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberLime),
                        modifier = Modifier.weight(1f).testTag("confirm_import_button"),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(text = "Importar", style = labelCapsStyle.copy(color = OnCyberLime))
                    }
                }

                Divider(color = GlassBorder)

                Text(
                    text = "O IMPORTAR DESDE EL DISPOSITIVO",
                    style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 9.sp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(86.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerHigh)
                            .border(
                                width = 1.dp,
                                color = GlassBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { filePickerLauncher.launch("*/*") }
                            .testTag("device_import_zip_zone"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderZip,
                                contentDescription = "ZIP",
                                tint = OnSurfaceWhite.copy(alpha = 0.8f),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "ARCHIVO ZIP",
                                style = labelCapsStyle.copy(color = OnSurfaceWhite, fontSize = 8.sp),
                                maxLines = 1
                            )
                            Text(
                                text = "Soporta .zip",
                                style = Typography.bodyMedium.copy(color = OnSurfaceMuted, fontSize = 7.sp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(86.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceContainerHigh)
                            .border(
                                width = 1.dp,
                                color = CyberLime.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { folderPickerLauncher.launch(null) }
                            .testTag("device_import_folder_zone"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = "Carpeta",
                                tint = CyberLime,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "SELECCIONAR CARPETA",
                                style = labelCapsStyle.copy(color = CyberLime, fontSize = 8.sp),
                                maxLines = 1
                            )
                            Text(
                                text = "Trae código local",
                                style = Typography.bodyMedium.copy(color = OnSurfaceMuted, fontSize = 7.sp)
                            )
                        }
                    }
                }
            }
        }
    }
}

val labelCapsStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Bold,
    fontSize = 10.sp,
    lineHeight = 12.sp,
    letterSpacing = 1.sp
)

fun highlightCode(code: String, language: String): AnnotatedString {
    return buildAnnotatedString {
        append(code)
        
        val keywordColor = Color(0xFF00F0FF)      // Electric Blue
        val annotationColor = Color(0xFFC3F400)   // Cyber Lime
        val stringColor = Color(0xFFFFB300)       // Warm Amber
        val commentColor = Color(0xFF8A9A86)      // Muted Sage Green
        val numberColor = Color(0xFFBD93F9)       // Violet Purple
        val classFunColor = Color(0xFFF92672)     // Neon Pink
        
        val lang = language.lowercase().trim()
        
        // 1. Comments
        val commentPatterns = if (lang == "python" || lang == "py" || lang == "bash" || lang == "sh") {
            listOf(Regex("#.*"))
        } else {
            listOf(Regex("//.*"), Regex("/\\*[\\s\\S]*?\\*/"))
        }
        commentPatterns.forEach { regex ->
            regex.findAll(code).forEach { match ->
                addStyle(SpanStyle(color = commentColor), match.range.first, match.range.last + 1)
            }
        }
        
        // 2. String literals
        listOf(
            Regex("\"[^\"\\\\]*(?:\\\\.[^\"\\\\]*)*\""),
            Regex("'[^'\\\\]*(?:\\\\.[^'\\\\]*)*'")
        ).forEach { regex ->
            regex.findAll(code).forEach { match ->
                addStyle(SpanStyle(color = stringColor), match.range.first, match.range.last + 1)
            }
        }
        
        // 3. Keywords
        val keywordsList = when (lang) {
            "python", "py" -> listOf(
                "def", "class", "import", "from", "as", "return", "if", "elif", "else", 
                "for", "while", "in", "and", "or", "not", "is", "try", "except", "lambda", 
                "global", "with", "pass", "True", "False", "None"
            )
            "kotlin", "kt" -> listOf(
                "val", "var", "fun", "class", "interface", "object", "import", "package", 
                "return", "if", "else", "when", "for", "while", "in", "as", "is", "true", 
                "false", "null", "typeof", "suspend", "private", "public", "internal", "override"
            )
            "typescript", "ts", "javascript", "js" -> listOf(
                "let", "const", "var", "function", "class", "interface", "import", "export", 
                "from", "default", "return", "if", "else", "for", "while", "true", "false", 
                "null", "undefined", "typeof", "async", "await", "try", "catch"
            )
            "rust", "rs" -> listOf(
                "fn", "pub", "mut", "struct", "impl", "match", "use", "mod", "let", "if", 
                "else", "return", "true", "false", "type", "enum", "const"
            )
            else -> listOf(
                "def", "fun", "fn", "let", "const", "class", "import", "return", "if", "else", 
                "for", "while", "true", "false", "var", "val"
            )
        }
        
        keywordsList.forEach { keyword ->
            Regex("\\b$keyword\\b").findAll(code).forEach { match ->
                addStyle(SpanStyle(color = keywordColor, fontWeight = FontWeight.Bold), match.range.first, match.range.last + 1)
            }
        }
        
        // 4. Numbers
        Regex("\\b\\d+(\\.\\d+)?\\b").findAll(code).forEach { match ->
            addStyle(SpanStyle(color = numberColor), match.range.first, match.range.last + 1)
        }
        
        // 5. Annotations
        Regex("@[a-zA-Z0-9_\\.]+").findAll(code).forEach { match ->
            addStyle(SpanStyle(color = annotationColor), match.range.first, match.range.last + 1)
        }
        
        // 6. Function/Class name definitions
        Regex("\\b(def|fun|fn|class)\\s+([a-zA-Z0-9_]+)").findAll(code).forEach { match ->
            val groups = match.groups
            if (groups.size >= 3) {
                val nameGroup = groups[2]
                if (nameGroup != null) {
                    addStyle(SpanStyle(color = classFunColor, fontWeight = FontWeight.Bold), nameGroup.range.first, nameGroup.range.last + 1)
                }
            }
        }
    }
}

@Composable
fun CodeSnippetCard(
    code: String,
    language: String,
    viewModel: EditorViewModel? = null
) {
    val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
    var isCopied by remember { mutableStateOf(false) }

    LaunchedEffect(isCopied) {
        if (isCopied) {
            kotlinx.coroutines.delay(2000)
            isCopied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceContainerLow)
            .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DeepBlack)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(CyberLime)
                )
                Text(
                    text = language.uppercase(),
                    style = labelCapsStyle.copy(color = CyberLime, fontSize = 9.sp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isCopied) SecurityGreen.copy(alpha = 0.15f) else SurfaceContainerHigh)
                        .border(1.dp, if (isCopied) SecurityGreen else GlassBorder, RoundedCornerShape(4.dp))
                        .clickable {
                            clipboardManager.setText(AnnotatedString(code))
                            isCopied = true
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isCopied) "¡COPIADO!" else "COPIAR",
                        style = labelCapsStyle.copy(
                            fontSize = 8.sp,
                            color = if (isCopied) SecurityGreen else OnSurfaceWhite
                        )
                    )
                }

                if (viewModel != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0x1AC3F400))
                            .border(1.dp, CyberLime.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .clickable {
                                viewModel.applyRefactorCode(code)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "APLICAR",
                            style = labelCapsStyle.copy(fontSize = 8.sp, color = CyberLime)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Text(
                text = highlightCode(code, language),
                style = CodeBlockStyle.copy(lineHeight = 16.sp),
                modifier = Modifier.wrapContentSize()
            )
        }
    }
}

@Composable
fun MarkdownChatMessage(
    text: String,
    modifier: Modifier = Modifier,
    viewModel: EditorViewModel? = null
) {
    if (!text.contains("```")) {
        Text(
            text = text,
            style = Typography.bodyMedium.copy(color = OnSurfaceWhite),
            modifier = modifier
        )
        return
    }

    val parts = text.split("```")
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        parts.forEachIndexed { index, part ->
            if (index % 2 == 1) {
                val lines = part.split("\n", limit = 2)
                val detectedLanguage = if (lines.isNotEmpty() && lines[0].trim().isNotEmpty()) {
                    lines[0].trim()
                } else {
                    "code"
                }
                val codeContent = if (lines.size > 1) lines[1].trimEnd() else ""
                
                if (codeContent.isNotEmpty()) {
                    CodeSnippetCard(
                        code = codeContent,
                        language = detectedLanguage,
                        viewModel = viewModel
                    )
                }
            } else {
                val cleanPart = part.trim()
                if (cleanPart.isNotEmpty()) {
                    Text(
                        text = cleanPart,
                        style = Typography.bodyMedium.copy(color = OnSurfaceWhite)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatScreen(
    viewModel: EditorViewModel
) {
    val chatLogs by viewModel.chatLogs.collectAsState()
    val isChatLoading by viewModel.isChatLoading.collectAsState()
    val activeProject by viewModel.activeProject.collectAsState()
    val activeFile by viewModel.activeFile.collectAsState()
    val proposedRefactor by viewModel.proposedRefactor.collectAsState()
    
    var chatInput by remember { mutableStateOf(TextFieldValue("")) }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Auto-scroll to end on new messages
    LaunchedEffect(chatLogs.size, isChatLoading) {
        if (chatLogs.isNotEmpty()) {
            listState.animateScrollToItem(chatLogs.size)
        }
    }

    // Prompts suggestions helper list (Spanish)
    val promptSuggestions = listOf(
        "Optimizar para NPU Hexagon",
        "Refactorizar caché de hilos",
        "Explicar lógica del archivo",
        "Escribir pruebas unitarias"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundObsidian)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Banner
        Column {
            Text(
                text = "Copilot Gemini",
                style = Typography.headlineMedium.copy(color = Color.White)
            )
            Text(
                text = "Escriba instrucciones en lenguaje natural para generar, refactorizar o optimizar el código de su repositorio.",
                style = Typography.bodyMedium.copy(color = OnSurfaceMuted)
            )
        }

        // Active Context Panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceContainer)
                .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val isAgentModeActive by viewModel.isAgentModeActive.collectAsState()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                androidx.compose.material3.Switch(
                    checked = isAgentModeActive,
                    onCheckedChange = { viewModel.toggleAgentMode() },
                    modifier = Modifier.testTag("autonomous_agent_toggle"),
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = DeepBlack,
                        checkedTrackColor = CyberLime,
                        uncheckedThumbColor = OnSurfaceMuted,
                        uncheckedTrackColor = SurfaceContainerHigh
                    )
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0x1A00F0FF))
                    .border(1.dp, Color(0x3300F0FF), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "GEMINI-3.5-FLASH",
                    style = labelCapsStyle.copy(color = ElectricBlue, fontSize = 8.sp)
                )
            }
        }

        // Chat logs List Window
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DeepBlack)
                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            if (chatLogs.isEmpty()) {
                // Empty state greeting
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = "AI",
                        tint = OnSurfaceMuted,
                        modifier = Modifier
                            .size(64.dp)
                            .padding(bottom = 12.dp)
                    )
                    Text(
                        text = "Iniciar Sesión de Copilot",
                        style = Typography.titleLarge.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Haga preguntas, solicite ajustes de código o seleccione una de las sugerencias directas de abajo.",
                        style = Typography.bodyMedium.copy(color = OnSurfaceMuted),
                        modifier = Modifier.padding(horizontal = 24.dp).padding(top = 4.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(chatLogs) { log ->
                        val isUser = log.sender == "user"
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 2.dp)
                            ) {
                                if (!isUser) {
                                    Icon(
                                        imageVector = Icons.Default.Psychology,
                                        contentDescription = null,
                                        tint = CyberLime,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = if (isUser) "DESARROLLADOR" else "COPILOT GEMINI",
                                    style = labelCapsStyle.copy(
                                        fontSize = 8.sp,
                                        color = if (isUser) ElectricBlue else CyberLime
                                    )
                                )
                            }
                            
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 2.dp,
                                            bottomEnd = if (isUser) 2.dp else 12.dp
                                        )
                                    )
                                    .background(if (isUser) SurfaceContainerHigh else SurfaceContainer)
                                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    MarkdownChatMessage(
                                        text = log.message,
                                        viewModel = if (isUser) null else viewModel
                                    )
                                    if (!isUser) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(top = 8.dp)
                                        ) {
                                            Button(
                                                onClick = { viewModel.applyRefactorCode(log.message) },
                                                colors = ButtonDefaults.buttonColors(containerColor = CyberLime),
                                                modifier = Modifier.height(28.dp)
                                            ) {
                                                Text("Aplicar", style = labelCapsStyle.copy(fontSize = 9.sp, color = OnCyberLime))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (isChatLoading) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = CyberLime,
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp
                                )
                                Text(
                                    text = "Gemini está construyendo el código de solución...",
                                    style = labelCapsStyle.copy(color = CyberLime)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Suggestions row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            promptSuggestions.forEach { suggestion ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceContainerLow)
                        .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
                        .clickable {
                            viewModel.askAi(suggestion)
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = suggestion,
                        style = Typography.bodyMedium.copy(color = CyberLime, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }

            // Input Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = chatInput,
                onValueChange = { chatInput = it },
                placeholder = { Text("Pregunte a Gemini para generar o refactorizar...", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                textStyle = Typography.bodyMedium.copy(color = OnSurfaceWhite),
                modifier = Modifier
                    .weight(1f)
                    .testTag("main_chat_input"),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = GlassBorder,
                    focusedContainerColor = DeepBlack,
                    unfocusedContainerColor = DeepBlack
                ),
                singleLine = true
            )
            IconButton(
                onClick = { viewModel.clearChat(viewModel.activeProjectId.value) },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                    .background(DeepBlack)
                    .testTag("clear_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Limpiar Chat",
                    tint = OnSurfaceMuted
                )
            }
            IconButton(
                onClick = {
                    val textToSend = chatInput.text
                    if (textToSend.isNotBlank()) {
                        viewModel.askAi(textToSend)
                        chatInput = TextFieldValue("")
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CyberLime)
                    .testTag("main_chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Enviar Instrucción",
                    tint = OnCyberLime
                )
            }
        }
    }
}
