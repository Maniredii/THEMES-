package fm.mrc.themeforge.ui.iconpack

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import fm.mrc.themeforge.data.model.IconPack
import fm.mrc.themeforge.services.IconPackStats

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconPackManagementScreen(
    viewModel: IconPackViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val iconPacks by viewModel.iconPacks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var showImportDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var selectedIconPack by remember { mutableStateOf<IconPack?>(null) }

    // SAF launchers
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                viewModel.importIconPack(uri)
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                selectedIconPack?.let { iconPack ->
                    viewModel.exportIconPack(iconPack.metadata.packageName, uri)
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = { Text("Icon Pack Manager") },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                IconButton(
                    onClick = { showImportDialog = true }
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = "Import")
                }
            }
        )

        // Content
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (iconPacks.isEmpty()) {
            EmptyIconPacksState(
                onImportClick = { showImportDialog = true }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(iconPacks) { iconPack ->
                    IconPackItem(
                        iconPack = iconPack,
                        onExportClick = {
                            selectedIconPack = iconPack
                            showExportDialog = true
                        },
                        onDeleteClick = {
                            viewModel.deleteIconPack(iconPack.metadata.packageName)
                        },
                        onApplyClick = {
                            viewModel.applyIconPack(iconPack.metadata.packageName)
                        }
                    )
                }
            }
        }

        // Error message
        errorMessage?.let { message ->
            LaunchedEffect(message) {
                // Show snackbar or error dialog
            }
        }
    }

    // Import Dialog
    if (showImportDialog) {
        ImportIconPackDialog(
            onDismiss = { showImportDialog = false },
            onImportFromFile = {
                showImportDialog = false
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/zip"
                }
                importLauncher.launch(intent)
            }
        )
    }

    // Export Dialog
    if (showExportDialog && selectedIconPack != null) {
        ExportIconPackDialog(
            iconPack = selectedIconPack!!,
            onDismiss = { 
                showExportDialog = false
                selectedIconPack = null
            },
            onExport = {
                showExportDialog = false
                val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/zip"
                    putExtra(Intent.EXTRA_TITLE, "${selectedIconPack!!.metadata.name}.zip")
                }
                exportLauncher.launch(intent)
            }
        )
    }
}

@Composable
fun EmptyIconPacksState(
    onImportClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Apps,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "No Icon Packs",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Import icon packs to customize your app icons",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onImportClick
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Import Icon Pack")
        }
    }
}

@Composable
fun IconPackItem(
    iconPack: IconPack,
    onExportClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onApplyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = iconPack.metadata.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    
                    Text(
                        text = "v${iconPack.metadata.version} • ${iconPack.metadata.author}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    iconPack.metadata.description?.let { description ->
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Options")
                    }
                    
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Apply") },
                            onClick = {
                                showMenu = false
                                onApplyClick()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.CheckCircle, contentDescription = null)
                            }
                        )
                        
                        DropdownMenuItem(
                            text = { Text("Export") },
                            onClick = {
                                showMenu = false
                                onExportClick()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.FileUpload, contentDescription = null)
                            }
                        )
                        
                        DropdownMenuItem(
                            text = { Text("Delete") },
                            onClick = {
                                showMenu = false
                                onDeleteClick()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconPackStat(
                    icon = Icons.Default.Apps,
                    label = "${iconPack.metadata.iconCount} icons"
                )
                
                if (iconPack.metadata.hasWallpapers) {
                    IconPackStat(
                        icon = Icons.Default.Wallpaper,
                        label = "${iconPack.wallpapers.size} wallpapers"
                    )
                }
            }
        }
    }
}

@Composable
fun IconPackStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ImportIconPackDialog(
    onDismiss: () -> Unit,
    onImportFromFile: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import Icon Pack") },
        text = {
            Column {
                Text("Choose how to import your icon pack:")
                Spacer(modifier = Modifier.height(16.dp))
                
                Card(
                    onClick = onImportFromFile,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Folder, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "From File",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Select a .zip icon pack file",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ExportIconPackDialog(
    iconPack: IconPack,
    onDismiss: () -> Unit,
    onExport: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Export Icon Pack") },
        text = {
            Column {
                Text("Export \"${iconPack.metadata.name}\" as a zip file?")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This will create a portable icon pack that can be shared and imported on other devices.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(onClick = onExport) {
                Text("Export")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}