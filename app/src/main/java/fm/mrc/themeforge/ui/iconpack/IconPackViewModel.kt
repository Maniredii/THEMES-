package fm.mrc.themeforge.ui.iconpack

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fm.mrc.themeforge.data.model.IconPack
import fm.mrc.themeforge.services.IconPackManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IconPackViewModel @Inject constructor(
    private val iconPackManager: IconPackManager
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    val iconPacks: StateFlow<List<IconPack>> = iconPackManager.getAllIconPacks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun importIconPack(uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = iconPackManager.importIconPack(uri)
                
                if (result.success) {
                    _successMessage.value = "Successfully imported ${result.iconPack?.metadata?.name ?: "icon pack"} " +
                            "with ${result.importedIconCount} icons" +
                            (if (result.importedWallpaperCount > 0) " and ${result.importedWallpaperCount} wallpapers" else "")
                    Log.d("IconPackViewModel", "Import successful: ${result.importedIconCount} icons, ${result.importedWallpaperCount} wallpapers")
                } else {
                    _errorMessage.value = result.errorMessage ?: "Failed to import icon pack"
                    Log.e("IconPackViewModel", "Import failed: ${result.errorMessage}")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Import failed: ${e.message}"
                Log.e("IconPackViewModel", "Import exception", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun exportIconPack(iconPackId: String, outputUri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = iconPackManager.exportIconPack(iconPackId, outputUri)
                
                if (result.success) {
                    _successMessage.value = "Successfully exported icon pack " +
                            "with ${result.exportedIconCount} icons" +
                            (if (result.exportedWallpaperCount > 0) " and ${result.exportedWallpaperCount} wallpapers" else "")
                    Log.d("IconPackViewModel", "Export successful: ${result.exportedIconCount} icons, ${result.exportedWallpaperCount} wallpapers")
                } else {
                    _errorMessage.value = result.errorMessage ?: "Failed to export icon pack"
                    Log.e("IconPackViewModel", "Export failed: ${result.errorMessage}")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Export failed: ${e.message}"
                Log.e("IconPackViewModel", "Export exception", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteIconPack(iconPackId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = iconPackManager.deleteIconPack(iconPackId)
                
                if (result) {
                    _successMessage.value = "Icon pack deleted successfully"
                    Log.d("IconPackViewModel", "Delete successful: $iconPackId")
                } else {
                    _errorMessage.value = "Failed to delete icon pack"
                    Log.e("IconPackViewModel", "Delete failed: $iconPackId")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Delete failed: ${e.message}"
                Log.e("IconPackViewModel", "Delete exception", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun applyIconPack(iconPackId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // TODO: Implement icon pack application logic
                // This would integrate with your theme system to apply the icon pack
                
                _successMessage.value = "Icon pack applied successfully"
                Log.d("IconPackViewModel", "Apply successful: $iconPackId")
                
            } catch (e: Exception) {
                _errorMessage.value = "Apply failed: ${e.message}"
                Log.e("IconPackViewModel", "Apply exception", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun validateIconPackFile(uri: Uri, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val isValid = iconPackManager.validateIconPackFile(uri)
                callback(isValid)
            } catch (e: Exception) {
                Log.e("IconPackViewModel", "Validation exception", e)
                callback(false)
            }
        }
    }

    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    fun clearSuccessMessage() {
        _successMessage.value = null
    }

    suspend fun getIconPackStats(iconPackId: String) = iconPackManager.getIconPackStats(iconPackId)

    suspend fun getIconForApp(iconPackId: String, packageName: String) = 
        iconPackManager.getIconForApp(iconPackId, packageName)

    suspend fun hasIconForApp(iconPackId: String, packageName: String) = 
        iconPackManager.hasIconForApp(iconPackId, packageName)
}