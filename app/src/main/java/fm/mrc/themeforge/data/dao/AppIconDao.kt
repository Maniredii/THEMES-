package fm.mrc.themeforge.data.dao

import androidx.room.*
import fm.mrc.themeforge.data.model.AppIcon
import kotlinx.coroutines.flow.Flow

@Dao
interface AppIconDao {
    
    @Query("SELECT * FROM app_icons WHERE themePackId = :themePackId")
    fun getAppIconsByThemePack(themePackId: String): Flow<List<AppIcon>>
    
    @Query("SELECT * FROM app_icons WHERE packageName = :packageName AND themePackId = :themePackId")
    suspend fun getAppIcon(packageName: String, themePackId: String): AppIcon?
    
    @Query("SELECT * FROM app_icons WHERE packageName = :packageName")
    suspend fun getAppIconsByPackage(packageName: String): List<AppIcon>
    
    @Query("SELECT * FROM app_icons WHERE isCustom = 1")
    fun getCustomAppIcons(): Flow<List<AppIcon>>
    
    @Query("SELECT * FROM app_icons WHERE category = :category")
    fun getAppIconsByCategory(category: String): Flow<List<AppIcon>>
    
    @Query("SELECT DISTINCT category FROM app_icons WHERE category IS NOT NULL")
    suspend fun getAllCategories(): List<String>
    
    @Query("SELECT * FROM app_icons WHERE appName LIKE '%' || :searchQuery || '%' OR packageName LIKE '%' || :searchQuery || '%'")
    fun searchAppIcons(searchQuery: String): Flow<List<AppIcon>>
    
    @Query("UPDATE app_icons SET iconPath = :iconPath, isCustom = 1 WHERE packageName = :packageName AND themePackId = :themePackId")
    suspend fun updateAppIcon(packageName: String, themePackId: String, iconPath: String)
    
    @Query("DELETE FROM app_icons WHERE packageName = :packageName AND isCustom = 1")
    suspend fun removeCustomIcon(packageName: String)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppIcon(appIcon: AppIcon)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppIcons(appIcons: List<AppIcon>)
    
    @Update
    suspend fun updateAppIcon(appIcon: AppIcon)
    
    @Delete
    suspend fun deleteAppIcon(appIcon: AppIcon)
    
    @Query("DELETE FROM app_icons WHERE themePackId = :themePackId")
    suspend fun deleteAppIconsByThemePack(themePackId: String)
    
    @Query("DELETE FROM app_icons WHERE packageName = :packageName")
    suspend fun deleteAppIconsByPackage(packageName: String)
}