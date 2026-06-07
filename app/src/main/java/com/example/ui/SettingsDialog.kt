package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.EditorViewModel
import com.example.ui.theme.*

@Composable
fun SettingsDialog(
    viewModel: EditorViewModel,
    onDismiss: () -> Unit
) {
    val isDark by viewModel.isDarkTheme.collectAsState()
    val isFullscreen by viewModel.isFullscreenMode.collectAsState()
    val gitState by viewModel.activeProjectGitState.collectAsState()
    val activeProject by viewModel.activeProject.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .testTag("settings_dialog"),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            tint = CyberLime
                        )
                        Text(
                            text = "Configuración",
                            style = Typography.headlineMedium.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_button")) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = OnSurfaceWhite)
                    }
                }

                Divider(color = GlassBorder, modifier = Modifier.padding(bottom = 16.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // SECCIÓN 1: SELECCIÓN DE TEMA Y PANTALLA
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "TEMA VISUAL DE LA INTERFAZ Y PANTALLA",
                            style = labelCapsStyle.copy(color = CyberLime, fontSize = 11.sp)
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isDark) "Modo Oscuro Activo" else "Tema Claro (Predeterminado)",
                                            style = Typography.bodyLarge.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "Cambia instantáneamente la interfaz entre el tema claro predeterminado y el modo oscuro de alta velocidad.",
                                            style = Typography.bodyMedium.copy(color = OnSurfaceMuted)
                                        )
                                    }
                                    Switch(
                                        checked = isDark,
                                        onCheckedChange = { viewModel.setDarkTheme(it) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = CyberLime,
                                            checkedTrackColor = OnCyberLimeContainer,
                                            uncheckedThumbColor = Color.LightGray,
                                            uncheckedTrackColor = Color.DarkGray
                                        ),
                                        modifier = Modifier.testTag("theme_switch")
                                    )
                                }

                                Divider(color = GlassBorder, modifier = Modifier.padding(horizontal = 12.dp))

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isFullscreen) "Pantalla Completa Activa" else "Modo de Ventana Estándar",
                                            style = Typography.bodyLarge.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "Oculta o muestra la barra de notificaciones del dispositivo en pantalla completa.",
                                            style = Typography.bodyMedium.copy(color = OnSurfaceMuted)
                                        )
                                    }
                                    Switch(
                                        checked = isFullscreen,
                                        onCheckedChange = { viewModel.setFullscreenMode(it) },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = CyberLime,
                                            checkedTrackColor = OnCyberLimeContainer,
                                            uncheckedThumbColor = Color.LightGray,
                                            uncheckedTrackColor = Color.DarkGray
                                        ),
                                        modifier = Modifier.testTag("fullscreen_switch")
                                    )
                                }
                            }
                        }
                    }

                    // SECCIÓN 1.5: CONFIGURACIÓN DE IA (API KEYS)
                    val geminiKey by viewModel.geminiApiKey.collectAsState()
                    val chatGptKey by viewModel.chatGptApiKey.collectAsState()
                    val claudeKey by viewModel.claudeApiKey.collectAsState()
                    val activeProvider by viewModel.activeAiProvider.collectAsState()

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "CONFIGURACIÓN DE IA (API KEYS)",
                            style = labelCapsStyle.copy(color = CyberLime, fontSize = 11.sp)
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Proveedor de IA Activo:", style = Typography.bodyMedium.copy(color = OnSurfaceWhite))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Gemini", "ChatGPT", "Claude").forEach { provider ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            RadioButton(
                                                selected = activeProvider == provider,
                                                onClick = { viewModel.setActiveAiProvider(provider) },
                                                colors = RadioButtonDefaults.colors(selectedColor = CyberLime, unselectedColor = OnSurfaceMuted)
                                            )
                                            Text(text = provider, style = Typography.bodyMedium.copy(color = OnSurfaceWhite))
                                        }
                                    }
                                }
                                
                                Divider(color = GlassBorder)
                                
                                OutlinedTextField(
                                    value = geminiKey,
                                    onValueChange = { viewModel.saveGeminiApiKey(it) },
                                    label = { Text("Gemini API Key", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                                    textStyle = Typography.bodyMedium.copy(color = OnSurfaceWhite),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberLime,
                                        unfocusedBorderColor = GlassBorder
                                    )
                                )
                                OutlinedTextField(
                                    value = chatGptKey,
                                    onValueChange = { viewModel.saveChatGptApiKey(it) },
                                    label = { Text("ChatGPT API Key", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                                    textStyle = Typography.bodyMedium.copy(color = OnSurfaceWhite),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberLime,
                                        unfocusedBorderColor = GlassBorder
                                    )
                                )
                                OutlinedTextField(
                                    value = claudeKey,
                                    onValueChange = { viewModel.saveClaudeApiKey(it) },
                                    label = { Text("Claude API Key", style = Typography.bodyMedium.copy(color = OnSurfaceMuted)) },
                                    textStyle = Typography.bodyMedium.copy(color = OnSurfaceWhite),
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberLime,
                                        unfocusedBorderColor = GlassBorder
                                    )
                                )
                            }
                        }
                    }

                    // SECCIÓN 2: CONTROL DE VERSIONES (GIT)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "INTEGRACIÓN GIT (VCS)",
                            style = labelCapsStyle.copy(color = CyberLime, fontSize = 11.sp)
                        )

                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Creator / Developer Account Details
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "CREDENCIALES DE DESARROLLADOR",
                                        style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 8.sp)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        Column {
                                            Text(text = "Usuario:", style = Typography.bodyMedium.copy(color = OnSurfaceMuted))
                                            Text(text = "Rafael Ayala", style = Typography.bodyMedium.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold))
                                        }
                                        Column {
                                            Text(text = "Email:", style = Typography.bodyMedium.copy(color = OnSurfaceMuted))
                                            Text(text = "rafaelantonioayalapelegrino@gmail.com", style = Typography.bodyMedium.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold))
                                        }
                                    }
                                }

                                Divider(color = GlassBorder)

                                // Active repo info
                                activeProject?.let { project ->
                                    Text(
                                        text = "CONTROL DE REPOSITORIO ACTIVO: ${project.name.uppercase()}",
                                        style = labelCapsStyle.copy(color = OnSurfaceMuted, fontSize = 8.sp)
                                    )

                                    if (gitState?.isInitialized == true) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Source,
                                                    contentDescription = null,
                                                    tint = SecurityGreen,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "Iniciado en '${gitState?.branch}'",
                                                    style = Typography.bodyMedium.copy(color = OnSurfaceWhite, fontWeight = FontWeight.Bold)
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(Color(0x1D00FF41))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(text = "ACTIVO", style = labelCapsStyle.copy(color = SecurityGreen, fontSize = 8.sp))
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { viewModel.pushChangesInActiveProject() },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if ((gitState?.unpushedCommitsCount ?: 0) > 0) CyberLime else SurfaceContainerHighest,
                                                    contentColor = if ((gitState?.unpushedCommitsCount ?: 0) > 0) OnCyberLime else OnSurfaceWhite
                                                ),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.weight(1f).testTag("dialog_git_push")
                                            ) {
                                                Text(
                                                    text = "Push (${gitState?.unpushedCommitsCount ?: 0})",
                                                    style = labelCapsStyle.copy(fontSize = 9.sp)
                                                )
                                            }

                                            Button(
                                                onClick = { viewModel.pullChangesInActiveProject() },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = SurfaceContainerHighest,
                                                    contentColor = OnSurfaceWhite
                                                ),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.weight(1f).testTag("dialog_git_pull")
                                            ) {
                                                Text(
                                                    text = "Pull",
                                                    style = labelCapsStyle.copy(fontSize = 9.sp)
                                                )
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Sin repositorio Git activo",
                                                style = Typography.bodyMedium.copy(color = OnSurfaceMuted)
                                            )

                                            Button(
                                                onClick = { viewModel.initializeGitInActiveProject() },
                                                colors = ButtonDefaults.buttonColors(containerColor = CyberLime, contentColor = OnCyberLime),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.testTag("dialog_git_init")
                                            ) {
                                                Text(text = "Inicializar Git", style = labelCapsStyle.copy(fontSize = 10.sp))
                                            }
                                        }
                                    }
                                } ?: run {
                                    Text(
                                        text = "Abra un proyecto en el explorador para habilitar Git.",
                                        style = Typography.bodyMedium.copy(color = OnSurfaceMuted)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
