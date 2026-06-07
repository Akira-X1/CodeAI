package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.EditorViewModel
import com.example.data.CodeFile
import com.example.ui.theme.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileExplorerSidebar(
    modifier: Modifier = Modifier,
    viewModel: EditorViewModel,
    projectFiles: List<CodeFile>,
    openFileName: String,
    onFileSelected: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var expandedFolders by remember { mutableStateOf<Set<String>>(setOf("src/", "components/", "assets/")) }
    var selectedFolder by remember { mutableStateOf<String?>(null) }
    
    var showNewFileDialog by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFileNameInput by remember { mutableStateOf("") }
    var newFolderNameInput by remember { mutableStateOf("") }
    
    val localGlassBorder = GlassBorder
    val localCyberLime = CyberLime
    val localElectricBlue = ElectricBlue

    val context = LocalContext.current
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.importProjectFromUri(
                uri = uri,
                onSuccess = {
                    Toast.makeText(context, "¡Proyecto importado con éxito!", Toast.LENGTH_SHORT).show()
                },
                onError = { err ->
                    Toast.makeText(context, "Error al importar: $err", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            viewModel.importProjectFromDirectoryUri(
                treeUri = uri,
                onSuccess = {
                    Toast.makeText(context, "¡Carpeta importada con éxito!", Toast.LENGTH_SHORT).show()
                },
                onError = { err ->
                    Toast.makeText(context, "Error al importar carpeta: $err", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(SurfaceContainerLowest)
    ) {
        // 1. Sleek Explorer Title Head
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 10.dp, end = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = null,
                tint = localCyberLime,
                modifier = Modifier.size(13.dp).padding(end = 4.dp)
            )
            Text(
                text = "EXPLORADOR DE PROYECTO",
                style = labelCapsStyle.copy(color = OnSurfaceWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            )
        }

        // 2. High Density Action Toolbar - Row 1: File & Folder Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // New File Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .background(SurfaceContainerLow, RoundedCornerShape(4.dp))
                    .border(0.5.dp, localGlassBorder, RoundedCornerShape(4.dp))
                    .clickable { showNewFileDialog = true }
                    .testTag("create_file_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NoteAdd,
                        contentDescription = "Nuevo Archivo",
                        tint = OnSurfaceWhite,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "+ ARCH",
                        style = labelCapsStyle.copy(fontSize = 7.sp, color = OnSurfaceWhite)
                    )
                }
            }

            // New Folder Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .background(SurfaceContainerLow, RoundedCornerShape(4.dp))
                    .border(0.5.dp, localGlassBorder, RoundedCornerShape(4.dp))
                    .clickable { showNewFolderDialog = true }
                    .testTag("create_folder_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CreateNewFolder,
                        contentDescription = "Nueva Carpeta",
                        tint = OnSurfaceWhite,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "+ CARP",
                        style = labelCapsStyle.copy(fontSize = 7.sp, color = OnSurfaceWhite)
                    )
                }
            }
        }

        // Row 2: Import & Structure Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Import ZIP
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .background(SurfaceContainerLow, RoundedCornerShape(4.dp))
                    .border(0.5.dp, localGlassBorder, RoundedCornerShape(4.dp))
                    .clickable { filePickerLauncher.launch("*/*") }
                    .testTag("import_project_sidebar_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderZip,
                        contentDescription = "Importar ZIP",
                        tint = localCyberLime,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "ZIP",
                        style = labelCapsStyle.copy(fontSize = 7.sp, color = localCyberLime)
                    )
                }
            }

            // Import Folder
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .background(SurfaceContainerLow, RoundedCornerShape(4.dp))
                    .border(0.5.dp, localGlassBorder, RoundedCornerShape(4.dp))
                    .clickable { folderPickerLauncher.launch(null) }
                    .testTag("import_folder_sidebar_btn"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Importar Carpeta",
                        tint = localCyberLime,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = "CARPETA",
                        style = labelCapsStyle.copy(fontSize = 7.sp, color = localCyberLime)
                    )
                }
            }

            // Toggle Expand/Collapse Button
            Box(
                modifier = Modifier
                    .weight(0.5f)
                    .height(30.dp)
                    .background(SurfaceContainerLow, RoundedCornerShape(4.dp))
                    .border(0.5.dp, localGlassBorder, RoundedCornerShape(4.dp))
                    .clickable {
                        if (expandedFolders.isEmpty()) {
                            expandedFolders = setOf("src/", "components/", "assets/", "data/", "api/")
                        } else {
                            expandedFolders = emptySet()
                        }
                    }
                    .testTag("toggle_expand_all"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (expandedFolders.isEmpty()) Icons.Default.UnfoldMore else Icons.Default.UnfoldLess,
                    contentDescription = "Contraer/Expandir Todos",
                    tint = OnSurfaceWhite,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Divider(color = localGlassBorder)

        // Custom Search Input Box which filters files instantly in tree
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { 
                Text(
                    text = "Buscar archivos...", 
                    style = Typography.bodyMedium.copy(color = OnSurfaceMuted, fontSize = 11.sp)
                ) 
            },
            textStyle = Typography.bodyMedium.copy(color = OnSurfaceWhite, fontSize = 11.sp),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                    tint = OnSurfaceMuted,
                    modifier = Modifier.size(14.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.size(18.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar búsqueda",
                            tint = OnSurfaceMuted,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = localCyberLime,
                unfocusedBorderColor = localGlassBorder,
                focusedContainerColor = DeepBlack,
                unfocusedContainerColor = DeepBlack
            ),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .height(38.dp),
            maxLines = 1
        )

        Divider(color = localGlassBorder)

        // List Tree Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (projectFiles.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderZip,
                        contentDescription = null,
                        tint = OnSurfaceMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Proyecto vacío",
                        style = Typography.bodyMedium.copy(color = OnSurfaceMuted, fontSize = 11.sp),
                    )
                }
            } else {
                val rows = remember(projectFiles, expandedFolders, searchQuery) {
                    getFilteredTreeRows(projectFiles, expandedFolders, searchQuery)
                }

                if (rows.isEmpty()) {
                    Text(
                        text = "No se encontraron coincidencias.",
                        style = Typography.bodyMedium.copy(color = OnSurfaceMuted, fontSize = 11.sp),
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(rows, key = { it.fullPath + "_" + it.isFolder }) { row ->
                            val isSelected = !row.isFolder && row.fullPath == openFileName

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(36.dp)
                                    .clickable {
                                        if (row.isFolder) {
                                            selectedFolder = row.fullPath
                                            if (expandedFolders.contains(row.fullPath)) {
                                                expandedFolders = expandedFolders - row.fullPath
                                            } else {
                                                expandedFolders = expandedFolders + row.fullPath
                                            }
                                        } else {
                                            onFileSelected(row.fullPath)
                                        }
                                    }
                                    .background(if (isSelected) Color(0x13C3F400) else Color.Transparent),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Depth guide lines
                                Row(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .padding(start = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    for (levelIdx in 0 until row.level) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .width(10.dp)
                                                .drawBehind {
                                                    // Draw slim hierarchy guides
                                                    drawLine(
                                                        color = localGlassBorder.copy(alpha = 0.5f),
                                                        start = Offset(size.width / 2, 0f),
                                                        end = Offset(size.width / 2, size.height),
                                                        strokeWidth = 1.dp.toPx()
                                                    )
                                                }
                                        )
                                    }
                                }

                                // Interactive collapse state indicator
                                if (row.isFolder) {
                                    Icon(
                                        imageVector = if (expandedFolders.contains(row.fullPath)) {
                                            Icons.Default.KeyboardArrowDown
                                        } else {
                                            Icons.Default.KeyboardArrowRight
                                        },
                                        contentDescription = "Expand",
                                        tint = OnSurfaceMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Spacer(modifier = Modifier.width(16.dp))
                                }

                                // Icons mapping based on file types
                                val fileIcon = when {
                                    row.isFolder -> {
                                        if (expandedFolders.contains(row.fullPath)) Icons.Default.FolderOpen else Icons.Default.Folder
                                    }
                                    row.fullPath.endsWith(".md") || row.fullPath.endsWith(".txt") -> {
                                        Icons.Default.Description
                                    }
                                    row.fullPath.endsWith(".ts") || row.fullPath.endsWith(".js") -> {
                                        Icons.Default.Code
                                    }
                                    else -> {
                                        Icons.Default.Code
                                    }
                                }

                                Icon(
                                    imageVector = fileIcon,
                                    contentDescription = null,
                                    tint = if (isSelected) localCyberLime else if (row.isFolder) localElectricBlue else OnSurfaceMuted,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(end = 4.dp)
                                )

                                Text(
                                    text = row.name,
                                    style = Typography.bodyMedium.copy(
                                        color = if (isSelected) OnSurfaceWhite else OnSurfaceMuted,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    ),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                if (!row.isFolder && row.file != null) {
                                    IconButton(
                                        onClick = { viewModel.deleteFileInActiveProject(row.file) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Eliminar archivo",
                                            tint = OnSurfaceMuted.copy(alpha = 0.5f),
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // New File Creation Dial
        if (showNewFileDialog) {
            Dialog(onDismissRequest = { showNewFileDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceContainerHigh,
                    border = BorderStroke(1.dp, localGlassBorder),
                    modifier = Modifier.width(280.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "CREAR NUEVO ARCHIVO",
                            style = labelCapsStyle.copy(color = localCyberLime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        )
                        OutlinedTextField(
                            value = newFileNameInput,
                            onValueChange = { newFileNameInput = it },
                            placeholder = { Text("ej. utils/api.py", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = localCyberLime,
                                unfocusedBorderColor = localGlassBorder,
                                focusedContainerColor = DeepBlack,
                                unfocusedContainerColor = DeepBlack
                            ),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { showNewFileDialog = false }) {
                                Text("Cancelar", style = labelCapsStyle.copy(color = OnSurfaceWhite))
                            }
                            Button(
                                onClick = {
                                    if (newFileNameInput.isNotBlank()) {
                                        val path = if (selectedFolder != null) "$selectedFolder$newFileNameInput" else newFileNameInput
                                        viewModel.createFileInActiveProject(path)
                                        newFileNameInput = ""
                                        showNewFileDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = localCyberLime, contentColor = OnCyberLime),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text("Crear", style = labelCapsStyle.copy(color = OnCyberLime))
                            }
                        }
                    }
                }
            }
        }

        // New Folder Creation Dial
        if (showNewFolderDialog) {
            Dialog(onDismissRequest = { showNewFolderDialog = false }) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SurfaceContainerHigh,
                    border = BorderStroke(1.dp, localGlassBorder),
                    modifier = Modifier.width(280.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "CREAR NUEVA CARPETA",
                            style = labelCapsStyle.copy(color = localCyberLime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        )
                        OutlinedTextField(
                            value = newFolderNameInput,
                            onValueChange = { newFolderNameInput = it },
                            placeholder = { Text("ej. services/", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = localCyberLime,
                                unfocusedBorderColor = localGlassBorder,
                                focusedContainerColor = DeepBlack,
                                unfocusedContainerColor = DeepBlack
                            ),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { showNewFolderDialog = false }) {
                                Text("Cancelar", style = labelCapsStyle.copy(color = OnSurfaceWhite))
                            }
                            Button(
                                onClick = {
                                    if (newFolderNameInput.isNotBlank()) {
                                        val path = if (selectedFolder != null) "$selectedFolder$newFolderNameInput" else newFolderNameInput
                                        viewModel.createFolderInActiveProject(path)
                                        newFolderNameInput = ""
                                        showNewFolderDialog = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = localCyberLime, contentColor = OnCyberLime),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text("Crear", style = labelCapsStyle.copy(color = OnCyberLime))
                            }
                        }
                    }
                }
            }
        }
    }
}

// Hierarchy-aware filtering and expansion matching logic
private fun getFilteredTreeRows(
    files: List<CodeFile>,
    expandedFolders: Set<String>,
    searchQuery: String
): List<TreeRow> {
    val rows = mutableListOf<TreeRow>()
    val folders = mutableSetOf<String>()

    // Determine matched files
    val filteredFiles = if (searchQuery.isBlank()) {
        files
    } else {
        files.filter { it.fileName.contains(searchQuery, ignoreCase = true) }
    }

    // Temporary set to expand folders holding results
    val effectiveExpandedFolders = expandedFolders.toMutableSet()
    if (searchQuery.isNotBlank()) {
        filteredFiles.forEach { file ->
            val parts = file.fileName.split("/")
            var tempPath = ""
            for (i in 0 until parts.size - 1) {
                tempPath += parts[i] + "/"
                effectiveExpandedFolders.add(tempPath)
            }
        }
    }

    // Capture standard folders structure
    files.forEach { file ->
        val parts = file.fileName.split("/")
        var currentPath = ""
        for (i in 0 until parts.size - 1) {
            currentPath += parts[i] + "/"
            folders.add(currentPath)
        }
    }

    // We filter visible directories depending on whether they contain matching files
    val visibleFolders = if (searchQuery.isBlank()) {
        folders
    } else {
        folders.filter { folderPath ->
            filteredFiles.any { it.fileName.startsWith(folderPath) }
        }
    }

    // Assemble unified path lines sorted alphabetically
    val allPaths = (visibleFolders.map { it to true } + filteredFiles.map { it.fileName to false })
        .distinctBy { it.first }
        .sortedBy { it.first }

    allPaths.forEach { (path, isDir) ->
        val parts = path.trim('/').split("/")
        val level = parts.size - 1
        val name = parts.lastOrNull().orEmpty()

        var shouldShow = true
        if (searchQuery.isBlank()) {
            var parentPath = ""
            for (i in 0 until parts.size - 1) {
                parentPath += parts[i] + "/"
                if (!effectiveExpandedFolders.contains(parentPath)) {
                    shouldShow = false
                    break
                }
            }
        }

        if (shouldShow && name.isNotEmpty() && !name.startsWith(".")) {
            if (isDir) {
                rows.add(TreeRow(name, path, isFolder = true, level = level))
            } else {
                val codeFile = files.find { it.fileName == path }
                rows.add(TreeRow(name, path, isFolder = false, level = level, file = codeFile))
            }
        }
    }

    return rows
}
