package fm.mrc.themeforge.ui.launcher

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.rememberAsyncImagePainter
import fm.mrc.themeforge.data.model.InstalledApp
import fm.mrc.themeforge.services.ThemeColors

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    onAppLaunch: (String) -> Unit,
    onOpenThemeForge: () -> Unit
) {
    val context = LocalContext.current
    val filteredApps by viewModel.filteredApps.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val themeColors by viewModel.themeColors.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    
    var showSearch by remember { mutableStateOf(false) }
    var viewMode by remember { mutableStateOf(ViewMode.GRID) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Color(themeColors?.backgroundColor ?: 0xFF000000.toInt())
            )
    ) {
        Column {
            // Top bar with search and menu
            TopAppBar(
                title = { 
                    if (showSearch) {
                        SearchField(
                            query = searchQuery,
                            onQueryChange = viewModel::updateSearchQuery,
                            onSearchClose = { 
                                showSearch = false
                                viewModel.updateSearchQuery("")
                            }
                        )
                    } else {
                        Text(
                            text = "ThemeForge Launcher",
                            color = Color(themeColors?.textColor ?: 0xFFFFFFFF.toInt())
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onOpenThemeForge) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Open ThemeForge",
                            tint = Color(themeColors?.primaryColor ?: 0xFF6200EE.toInt())
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(
                            if (showSearch) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = if (showSearch) "Close search" else "Search",
                            tint = Color(themeColors?.primaryColor ?: 0xFF6200EE.toInt())
                        )
                    }
                    
                    @Suppress("DEPRECATION")
                    IconButton(onClick = { 
                        viewMode = if (viewMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID 
                    }) {
                        Icon(
                            if (viewMode == ViewMode.GRID) Icons.Default.List else Icons.Default.GridView,
                            contentDescription = "Change view mode",
                            tint = Color(themeColors?.primaryColor ?: 0xFF6200EE.toInt())
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(themeColors?.backgroundColor ?: 0xFF000000.toInt())
                )
            )
            
            // Apps grid/list
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(themeColors?.primaryColor ?: 0xFF6200EE.toInt())
                    )
                }
            } else {
                when (viewMode) {
                    ViewMode.GRID -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(80.dp),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredApps) { app ->
                                AppGridItem(
                                    app = app,
                                    themeColors = themeColors,
                                    onClick = { onAppLaunch(app.packageName) }
                                )
                            }
                        }
                    }
                    ViewMode.LIST -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filteredApps) { app ->
                                AppListItem(
                                    app = app,
                                    themeColors = themeColors,
                                    onClick = { onAppLaunch(app.packageName) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearchClose: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search apps...") },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search")
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(
            onSearch = { onSearchClose() }
        ),
        singleLine = true
    )
}

@Composable
fun AppGridItem(
    app: InstalledApp,
    themeColors: ThemeColors?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App icon
        val appIcon = remember {
            try {
                context.packageManager.getApplicationIcon(app.packageName)
            } catch (e: Exception) {
                null
            }
        }
        
        if (appIcon != null) {
            val bitmap = remember { appIcon.toBitmap(192, 192) }
            Image(
                painter = BitmapPainter(bitmap.asImageBitmap()),
                contentDescription = app.appName,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(themeColors?.primaryColor ?: 0xFF6200EE.toInt())),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = app.appName.take(1).uppercase(),
                    color = Color.White,
                    fontSize = 24.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // App name
        Text(
            text = app.appName,
            color = Color(themeColors?.textColor ?: 0xFFFFFFFF.toInt()),
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AppListItem(
    app: InstalledApp,
    themeColors: ThemeColors?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color(themeColors?.backgroundColor ?: 0xFF1E1E1E.toInt())
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App icon
            val appIcon = remember {
                try {
                    context.packageManager.getApplicationIcon(app.packageName)
                } catch (e: Exception) {
                    null
                }
            }
            
            if (appIcon != null) {
                val bitmap = remember { appIcon.toBitmap(96, 96) }
                Image(
                    painter = BitmapPainter(bitmap.asImageBitmap()),
                    contentDescription = app.appName,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(themeColors?.primaryColor ?: 0xFF6200EE.toInt())),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = app.appName.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 18.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = app.appName,
                    color = Color(themeColors?.textColor ?: 0xFFFFFFFF.toInt()),
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    color = Color(themeColors?.textColor ?: 0xFFFFFFFF.toInt()).copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            if (app.isSystemApp) {
                Icon(
                    Icons.Default.Shield,
                    contentDescription = "System app",
                    tint = Color(themeColors?.secondaryColor ?: 0xFF03DAC6.toInt()),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

enum class ViewMode {
    GRID, LIST
}