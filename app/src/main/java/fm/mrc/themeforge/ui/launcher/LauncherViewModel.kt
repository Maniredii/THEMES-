package fm.mrc.themeforge.ui.launcher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fm.mrc.themeforge.data.model.InstalledApp
import fm.mrc.themeforge.data.model.AppIcon
import fm.mrc.themeforge.data.repository.AppRepository
import fm.mrc.themeforge.data.repository.AppIconRepository
import fm.mrc.themeforge.data.repository.ThemeRepository
import fm.mrc.themeforge.services.ThemeManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LauncherViewModel @Inject constructor(
    private val appRepository: AppRepository,
    private val appIconRepository: AppIconRepository,
    private val themeRepository: ThemeRepository,
    private val themeManager: ThemeManager
) : ViewModel() {
    
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // Get all installed apps
    val installedApps: StateFlow<List<InstalledApp>> = appRepository.getAllLaunchableApps()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    
    // Get filtered apps based on search and category
    val filteredApps: StateFlow<List<InstalledApp>> = combine(
        installedApps,
        searchQuery,
        selectedCategory
    ) { apps, query, category ->
        apps.filter { app ->
            val matchesSearch = if (query.isBlank()) true else 
                app.appName.contains(query, ignoreCase = true) ||
                app.packageName.contains(query, ignoreCase = true)
            
            val matchesCategory = if (category.isNullOrBlank()) true else 
                app.category == category
            
            matchesSearch && matchesCategory
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )
    
    // Get current theme
    val currentTheme = themeRepository.getAllThemePacks()
        .map { themePacks -> themePacks.find { it.isActive } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    
    // Get theme colors
    val themeColors = themeManager.getCurrentThemeColors()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )
    
    init {
        refreshApps()
    }
    
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
    
    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }
    
    fun launchApp(packageName: String) {
        viewModelScope.launch {
            try {
                // Update launch count
                appRepository.updateLaunchCount(packageName)
                
                // Launch the app (this will be handled by the UI)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun refreshApps() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                appRepository.refreshInstalledApps()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun hideApp(packageName: String) {
        viewModelScope.launch {
            appRepository.updateVisibility(packageName, true)
        }
    }
    
    fun showApp(packageName: String) {
        viewModelScope.launch {
            appRepository.updateVisibility(packageName, false)
        }
    }
    
    fun updateAppCategory(packageName: String, category: String?) {
        viewModelScope.launch {
            appRepository.updateCategory(packageName, category)
        }
    }
    
    suspend fun getAppIcon(packageName: String, themeId: String): AppIcon? {
        return appIconRepository.getAppIcon(packageName, themeId)
    }
}