package fm.mrc.themeforge.services

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import fm.mrc.themeforge.data.model.ThemePack
import fm.mrc.themeforge.data.model.WallpaperData
import fm.mrc.themeforge.data.repository.ThemeRepository
import fm.mrc.themeforge.data.repository.WallpaperRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_preferences")

@Singleton
class ThemeManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val themeRepository: ThemeRepository,
    private val wallpaperRepository: WallpaperRepository
) {
    private val wallpaperManager = WallpaperManager.getInstance(context)
    
    companion object {
        private val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        private val APPLIED_WALLPAPER_ID = stringPreferencesKey("applied_wallpaper_id")
        private val CURRENT_PRIMARY_COLOR = stringPreferencesKey("current_primary_color")
        private val CURRENT_SECONDARY_COLOR = stringPreferencesKey("current_secondary_color")
        private val CURRENT_ACCENT_COLOR = stringPreferencesKey("current_accent_color")
        private val CURRENT_BACKGROUND_COLOR = stringPreferencesKey("current_background_color")
        private val CURRENT_TEXT_COLOR = stringPreferencesKey("current_text_color")
    }
    
    /**
     * Apply a theme pack completely - colors, wallpaper, icons
     */
    suspend fun applyThemePack(themePack: ThemePack): Result<String> {
        try {
            // 1. Deactivate current theme
            themeRepository.activateThemePack(themePack.id)
            
            // 2. Save theme colors to preferences
            saveThemeColors(themePack)
            
            // 3. Apply wallpaper if available
            if (!themePack.wallpaperPath.isNullOrEmpty()) {
                applyWallpaperFromPath(themePack.wallpaperPath)
            }
            
            // 4. Notify theme change (for UI updates)
            notifyThemeChanged(themePack.id)
            
            return Result.success("Theme applied successfully")
        } catch (e: Exception) {
            return Result.failure(e)
        }
    }
    
    /**
     * Apply wallpaper from file path
     */
    suspend fun applyWallpaperFromPath(wallpaperPath: String): Result<String> {
        return try {
            val file = File(wallpaperPath)
            if (!file.exists()) {
                return Result.failure(IOException("Wallpaper file not found"))
            }
            
            val bitmap = BitmapFactory.decodeFile(wallpaperPath)
            if (bitmap != null) {
                wallpaperManager.setBitmap(bitmap)
                
                // Save to preferences
                context.dataStore.edit { preferences ->
                    preferences[APPLIED_WALLPAPER_ID] = wallpaperPath
                }
                
                Result.success("Wallpaper applied successfully")
            } else {
                Result.failure(IOException("Failed to decode wallpaper"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Apply wallpaper from WallpaperData
     */
    suspend fun applyWallpaper(wallpaperData: WallpaperData): Result<String> {
        val result = applyWallpaperFromPath(wallpaperData.filePath)
        if (result.isSuccess) {
            wallpaperRepository.applyWallpaper(wallpaperData.id)
        }
        return result
    }
    
    /**
     * Get current active theme
     */
    suspend fun getCurrentTheme(): ThemePack? {
        return themeRepository.getActiveThemePack()
    }
    
    /**
     * Get current theme colors from preferences
     */
    fun getCurrentThemeColors(): Flow<ThemeColors> {
        return context.dataStore.data.map { preferences ->
            ThemeColors(
                primaryColor = parseColor(preferences[CURRENT_PRIMARY_COLOR] ?: "#6200EE"),
                secondaryColor = parseColor(preferences[CURRENT_SECONDARY_COLOR] ?: "#03DAC6"),
                accentColor = parseColor(preferences[CURRENT_ACCENT_COLOR] ?: "#FF6200EE"),
                backgroundColor = parseColor(preferences[CURRENT_BACKGROUND_COLOR] ?: "#FFFFFF"),
                textColor = parseColor(preferences[CURRENT_TEXT_COLOR] ?: "#000000")
            )
        }
    }
    
    /**
     * Reset to default theme
     */
    suspend fun resetToDefaultTheme(): Result<String> {
        val defaultTheme = themeRepository.getDefaultThemePack()
        return if (defaultTheme != null) {
            applyThemePack(defaultTheme)
        } else {
            Result.failure(Exception("Default theme not found"))
        }
    }
    
    /**
     * Check if wallpaper permission is available
     */
    fun canSetWallpaper(): Boolean {
        return try {
            wallpaperManager.isSetWallpaperAllowed
        } catch (e: Exception) {
            false
        }
    }
    
    private suspend fun saveThemeColors(themePack: ThemePack) {
        context.dataStore.edit { preferences ->
            preferences[ACTIVE_THEME_ID] = themePack.id
            preferences[CURRENT_PRIMARY_COLOR] = themePack.primaryColor
            preferences[CURRENT_SECONDARY_COLOR] = themePack.secondaryColor
            preferences[CURRENT_ACCENT_COLOR] = themePack.accentColor
            preferences[CURRENT_BACKGROUND_COLOR] = themePack.backgroundColor
            preferences[CURRENT_TEXT_COLOR] = themePack.textColor
        }
    }
    
    private fun parseColor(colorString: String): Int {
        return try {
            Color.parseColor(colorString)
        } catch (e: Exception) {
            Color.BLACK
        }
    }
    
    private fun notifyThemeChanged(themeId: String) {
        // This could broadcast to any listeners or trigger UI updates
        // For now, we'll just store it
    }
}

data class ThemeColors(
    val primaryColor: Int,
    val secondaryColor: Int,
    val accentColor: Int,
    val backgroundColor: Int,
    val textColor: Int
)