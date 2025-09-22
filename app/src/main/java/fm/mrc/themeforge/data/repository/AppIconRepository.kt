package fm.mrc.themeforge.data.repository

import fm.mrc.themeforge.data.dao.AppIconDao
import fm.mrc.themeforge.data.model.AppIcon
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppIconRepository @Inject constructor(
    private val appIconDao: AppIconDao
) {
    
    fun getAppIconsByThemePack(themePackId: String): Flow<List<AppIcon>> {
        return appIconDao.getAppIconsByThemePack(themePackId)
    }
    
    suspend fun getAppIcon(packageName: String, themePackId: String): AppIcon? {
        return appIconDao.getAppIcon(packageName, themePackId)
    }
    
    suspend fun getAppIconsByPackage(packageName: String): List<AppIcon> {
        return appIconDao.getAppIconsByPackage(packageName)
    }
    
    fun getCustomAppIcons(): Flow<List<AppIcon>> {
        return appIconDao.getCustomAppIcons()
    }
    
    fun getAppIconsByCategory(category: String): Flow<List<AppIcon>> {
        return appIconDao.getAppIconsByCategory(category)
    }
    
    suspend fun getAllCategories(): List<String> {
        return appIconDao.getAllCategories()
    }
    
    fun searchAppIcons(searchQuery: String): Flow<List<AppIcon>> {
        return appIconDao.searchAppIcons(searchQuery)
    }
    
    suspend fun updateAppIcon(packageName: String, themePackId: String, iconPath: String) {
        appIconDao.updateAppIcon(packageName, themePackId, iconPath)
    }
    
    suspend fun removeCustomIcon(packageName: String) {
        appIconDao.removeCustomIcon(packageName)
    }
    
    suspend fun insertAppIcon(appIcon: AppIcon) {
        appIconDao.insertAppIcon(appIcon)
    }
    
    suspend fun insertAppIcons(appIcons: List<AppIcon>) {
        appIconDao.insertAppIcons(appIcons)
    }
    
    suspend fun updateAppIcon(appIcon: AppIcon) {
        appIconDao.updateAppIcon(appIcon)
    }
    
    suspend fun deleteAppIcon(appIcon: AppIcon) {
        appIconDao.deleteAppIcon(appIcon)
    }
    
    suspend fun deleteAppIconsByThemePack(themePackId: String) {
        appIconDao.deleteAppIconsByThemePack(themePackId)
    }
    
    suspend fun deleteAppIconsByPackage(packageName: String) {
        appIconDao.deleteAppIconsByPackage(packageName)
    }
}