package fm.mrc.themeforge.data.dao

import androidx.room.*
import fm.mrc.themeforge.data.model.InstalledApp
import kotlinx.coroutines.flow.Flow

@Dao
interface InstalledAppDao {
    
    @Query("SELECT * FROM installed_apps WHERE isLaunchable = 1 AND isHidden = 0 ORDER BY appName ASC")
    fun getAllLaunchableApps(): Flow<List<InstalledApp>>
    
    @Query("SELECT * FROM installed_apps WHERE packageName = :packageName")
    suspend fun getAppByPackageName(packageName: String): InstalledApp?
    
    @Query("SELECT * FROM installed_apps WHERE isSystemApp = 0 AND isLaunchable = 1 ORDER BY appName ASC")
    fun getUserApps(): Flow<List<InstalledApp>>
    
    @Query("SELECT * FROM installed_apps WHERE isSystemApp = 1 AND isLaunchable = 1 ORDER BY appName ASC")
    fun getSystemApps(): Flow<List<InstalledApp>>
    
    @Query("SELECT * FROM installed_apps WHERE appName LIKE '%' || :searchQuery || '%' AND isLaunchable = 1 AND isHidden = 0")
    fun searchApps(searchQuery: String): Flow<List<InstalledApp>>
    
    @Query("SELECT * FROM installed_apps WHERE category = :category AND isLaunchable = 1 ORDER BY appName ASC")
    fun getAppsByCategory(category: String): Flow<List<InstalledApp>>
    
    @Query("SELECT * FROM installed_apps WHERE hasCustomIcon = 1")
    fun getAppsWithCustomIcons(): Flow<List<InstalledApp>>
    
    @Query("SELECT * FROM installed_apps ORDER BY launchCount DESC LIMIT :limit")
    fun getMostUsedApps(limit: Int): Flow<List<InstalledApp>>
    
    @Query("SELECT * FROM installed_apps WHERE lastLaunchTime > 0 ORDER BY lastLaunchTime DESC LIMIT :limit")
    fun getRecentlyUsedApps(limit: Int): Flow<List<InstalledApp>>
    
    @Query("UPDATE installed_apps SET launchCount = launchCount + 1, lastLaunchTime = :timestamp WHERE packageName = :packageName")
    suspend fun updateLaunchCount(packageName: String, timestamp: Long)
    
    @Query("UPDATE installed_apps SET hasCustomIcon = :hasCustomIcon, customIconPath = :iconPath WHERE packageName = :packageName")
    suspend fun updateCustomIcon(packageName: String, hasCustomIcon: Boolean, iconPath: String?)
    
    @Query("UPDATE installed_apps SET isHidden = :isHidden WHERE packageName = :packageName")
    suspend fun updateVisibility(packageName: String, isHidden: Boolean)
    
    @Query("UPDATE installed_apps SET category = :category WHERE packageName = :packageName")
    suspend fun updateCategory(packageName: String, category: String?)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: InstalledApp)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<InstalledApp>)
    
    @Update
    suspend fun updateApp(app: InstalledApp)
    
    @Delete
    suspend fun deleteApp(app: InstalledApp)
    
    @Query("DELETE FROM installed_apps WHERE packageName = :packageName")
    suspend fun deleteAppByPackageName(packageName: String)
    
    @Query("DELETE FROM installed_apps")
    suspend fun deleteAllApps()
}