package fm.mrc.themeforge.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import dagger.hilt.android.qualifiers.ApplicationContext
import fm.mrc.themeforge.data.dao.InstalledAppDao
import fm.mrc.themeforge.data.model.InstalledApp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    private val installedAppDao: InstalledAppDao,
    @ApplicationContext private val context: Context
) {
    private val packageManager = context.packageManager
    
    fun getAllLaunchableApps(): Flow<List<InstalledApp>> {
        return installedAppDao.getAllLaunchableApps()
    }
    
    suspend fun getAppByPackageName(packageName: String): InstalledApp? {
        return installedAppDao.getAppByPackageName(packageName)
    }
    
    fun getUserApps(): Flow<List<InstalledApp>> {
        return installedAppDao.getUserApps()
    }
    
    fun getSystemApps(): Flow<List<InstalledApp>> {
        return installedAppDao.getSystemApps()
    }
    
    fun searchApps(searchQuery: String): Flow<List<InstalledApp>> {
        return installedAppDao.searchApps(searchQuery)
    }
    
    fun getAppsByCategory(category: String): Flow<List<InstalledApp>> {
        return installedAppDao.getAppsByCategory(category)
    }
    
    fun getAppsWithCustomIcons(): Flow<List<InstalledApp>> {
        return installedAppDao.getAppsWithCustomIcons()
    }
    
    fun getMostUsedApps(limit: Int): Flow<List<InstalledApp>> {
        return installedAppDao.getMostUsedApps(limit)
    }
    
    fun getRecentlyUsedApps(limit: Int): Flow<List<InstalledApp>> {
        return installedAppDao.getRecentlyUsedApps(limit)
    }
    
    suspend fun updateLaunchCount(packageName: String) {
        installedAppDao.updateLaunchCount(packageName, System.currentTimeMillis())
    }
    
    suspend fun updateCustomIcon(packageName: String, hasCustomIcon: Boolean, iconPath: String?) {
        installedAppDao.updateCustomIcon(packageName, hasCustomIcon, iconPath)
    }
    
    suspend fun updateVisibility(packageName: String, isHidden: Boolean) {
        installedAppDao.updateVisibility(packageName, isHidden)
    }
    
    suspend fun updateCategory(packageName: String, category: String?) {
        installedAppDao.updateCategory(packageName, category)
    }
    
    suspend fun getAppIcon(packageName: String): Drawable? {
        return try {
            packageManager.getApplicationIcon(packageName)
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }
    
    suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        val installedPackages = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
        val apps = mutableListOf<InstalledApp>()
        
        for (appInfo in installedPackages) {
            try {
                val packageInfo = packageManager.getPackageInfo(appInfo.packageName, 0)
                val isLaunchable = packageManager.getLaunchIntentForPackage(appInfo.packageName) != null
                
                val app = InstalledApp(
                    packageName = appInfo.packageName,
                    appName = appInfo.loadLabel(packageManager).toString(),
                    versionName = packageInfo.versionName ?: "Unknown",
                    versionCode = packageInfo.longVersionCode,
                    isSystemApp = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                    isLaunchable = isLaunchable,
                    firstInstallTime = packageInfo.firstInstallTime,
                    lastUpdateTime = packageInfo.lastUpdateTime,
                    targetSdk = appInfo.targetSdkVersion
                )
                
                if (isLaunchable) {
                    apps.add(app)
                }
            } catch (e: Exception) {
                // Skip apps that can't be processed
                continue
            }
        }
        
        installedAppDao.deleteAllApps()
        installedAppDao.insertApps(apps)
    }
    
    suspend fun insertApp(app: InstalledApp) {
        installedAppDao.insertApp(app)
    }
    
    suspend fun updateApp(app: InstalledApp) {
        installedAppDao.updateApp(app)
    }
    
    suspend fun deleteApp(app: InstalledApp) {
        installedAppDao.deleteApp(app)
    }
    
    suspend fun deleteAppByPackageName(packageName: String) {
        installedAppDao.deleteAppByPackageName(packageName)
    }
}