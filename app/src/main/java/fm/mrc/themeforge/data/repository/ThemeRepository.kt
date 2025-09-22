package fm.mrc.themeforge.data.repository

import fm.mrc.themeforge.data.dao.ThemePackDao
import fm.mrc.themeforge.data.model.ThemePack
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeRepository @Inject constructor(
    private val themePackDao: ThemePackDao
) {
    
    fun getAllThemePacks(): Flow<List<ThemePack>> {
        return themePackDao.getAllThemePacks()
    }
    
    suspend fun getThemePackById(id: String): ThemePack? {
        return themePackDao.getThemePackById(id)
    }
    
    suspend fun getActiveThemePack(): ThemePack? {
        return themePackDao.getActiveThemePack()
    }
    
    suspend fun getDefaultThemePack(): ThemePack? {
        return themePackDao.getDefaultThemePack()
    }
    
    fun searchThemePacks(searchQuery: String): Flow<List<ThemePack>> {
        return themePackDao.searchThemePacks(searchQuery)
    }
    
    fun getThemePacksByTag(tag: String): Flow<List<ThemePack>> {
        return themePackDao.getThemePacksByTag(tag)
    }
    
    suspend fun activateThemePack(id: String) {
        themePackDao.deactivateAllThemePacks()
        themePackDao.activateThemePack(id)
    }
    
    suspend fun updateRating(id: String, rating: Float) {
        themePackDao.updateRating(id, rating)
    }
    
    suspend fun incrementDownloadCount(id: String) {
        themePackDao.incrementDownloadCount(id)
    }
    
    suspend fun insertThemePack(themePack: ThemePack) {
        themePackDao.insertThemePack(themePack)
    }
    
    suspend fun insertThemePacks(themePacks: List<ThemePack>) {
        themePackDao.insertThemePacks(themePacks)
    }
    
    suspend fun updateThemePack(themePack: ThemePack) {
        themePackDao.updateThemePack(themePack)
    }
    
    suspend fun deleteThemePack(themePack: ThemePack) {
        themePackDao.deleteThemePack(themePack)
    }
    
    suspend fun deleteThemePackById(id: String) {
        themePackDao.deleteThemePackById(id)
    }
    
    suspend fun deleteAllNonDefaultThemePacks() {
        themePackDao.deleteAllNonDefaultThemePacks()
    }
    
    suspend fun createDefaultThemePackIfNeeded() {
        val existingDefault = getDefaultThemePack()
        if (existingDefault == null) {
            val defaultTheme = ThemePack(
                id = "default_theme",
                name = "Default Theme",
                description = "Default ThemeForge theme",
                author = "ThemeForge",
                version = "1.0",
                createdAt = java.util.Date(),
                updatedAt = java.util.Date(),
                isDefault = true,
                isActive = true,
                primaryColor = "#6200EE",
                secondaryColor = "#03DAC6",
                accentColor = "#FF6200EE",
                backgroundColor = "#FFFFFF",
                textColor = "#000000"
            )
            insertThemePack(defaultTheme)
        }
    }
}