package fm.mrc.themeforge.data.repository

import fm.mrc.themeforge.data.dao.WallpaperDao
import fm.mrc.themeforge.data.model.WallpaperData
import fm.mrc.themeforge.data.model.WallpaperType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WallpaperRepository @Inject constructor(
    private val wallpaperDao: WallpaperDao
) {
    
    fun getWallpapersByThemePack(themePackId: String): Flow<List<WallpaperData>> {
        return wallpaperDao.getWallpapersByThemePack(themePackId)
    }
    
    fun getWallpapersByType(type: WallpaperType): Flow<List<WallpaperData>> {
        return wallpaperDao.getWallpapersByType(type)
    }
    
    fun getWallpapersByCategory(category: String): Flow<List<WallpaperData>> {
        return wallpaperDao.getWallpapersByCategory(category)
    }
    
    fun getAppliedWallpapers(): Flow<List<WallpaperData>> {
        return wallpaperDao.getAppliedWallpapers()
    }
    
    fun searchWallpapers(searchQuery: String): Flow<List<WallpaperData>> {
        return wallpaperDao.searchWallpapers(searchQuery)
    }
    
    suspend fun getAllCategories(): List<String> {
        return wallpaperDao.getAllCategories()
    }
    
    suspend fun resetAllWallpapers() {
        wallpaperDao.resetAllWallpapers()
    }
    
    suspend fun applyWallpaper(id: String) {
        wallpaperDao.resetAllWallpapers()
        wallpaperDao.applyWallpaper(id)
    }
    
    suspend fun insertWallpaper(wallpaper: WallpaperData) {
        wallpaperDao.insertWallpaper(wallpaper)
    }
    
    suspend fun insertWallpapers(wallpapers: List<WallpaperData>) {
        wallpaperDao.insertWallpapers(wallpapers)
    }
    
    suspend fun updateWallpaper(wallpaper: WallpaperData) {
        wallpaperDao.updateWallpaper(wallpaper)
    }
    
    suspend fun deleteWallpaper(wallpaper: WallpaperData) {
        wallpaperDao.deleteWallpaper(wallpaper)
    }
    
    suspend fun deleteWallpapersByThemePack(themePackId: String) {
        wallpaperDao.deleteWallpapersByThemePack(themePackId)
    }
}