package fm.mrc.themeforge.data.dao

import androidx.room.*
import fm.mrc.themeforge.data.model.WallpaperData
import fm.mrc.themeforge.data.model.WallpaperType
import kotlinx.coroutines.flow.Flow

@Dao
interface WallpaperDao {
    
    @Query("SELECT * FROM wallpapers WHERE themePackId = :themePackId")
    fun getWallpapersByThemePack(themePackId: String): Flow<List<WallpaperData>>
    
    @Query("SELECT * FROM wallpapers WHERE wallpaperType = :type")
    fun getWallpapersByType(type: WallpaperType): Flow<List<WallpaperData>>
    
    @Query("SELECT * FROM wallpapers WHERE category = :category")
    fun getWallpapersByCategory(category: String): Flow<List<WallpaperData>>
    
    @Query("SELECT * FROM wallpapers WHERE isApplied = 1")
    fun getAppliedWallpapers(): Flow<List<WallpaperData>>
    
    @Query("SELECT * FROM wallpapers WHERE name LIKE '%' || :searchQuery || '%'")
    fun searchWallpapers(searchQuery: String): Flow<List<WallpaperData>>
    
    @Query("SELECT DISTINCT category FROM wallpapers WHERE category IS NOT NULL")
    suspend fun getAllCategories(): List<String>
    
    @Query("UPDATE wallpapers SET isApplied = 0")
    suspend fun resetAllWallpapers()
    
    @Query("UPDATE wallpapers SET isApplied = 1 WHERE id = :id")
    suspend fun applyWallpaper(id: String)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpaper(wallpaper: WallpaperData)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallpapers(wallpapers: List<WallpaperData>)
    
    @Update
    suspend fun updateWallpaper(wallpaper: WallpaperData)
    
    @Delete
    suspend fun deleteWallpaper(wallpaper: WallpaperData)
    
    @Query("DELETE FROM wallpapers WHERE themePackId = :themePackId")
    suspend fun deleteWallpapersByThemePack(themePackId: String)
}