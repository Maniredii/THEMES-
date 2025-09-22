package fm.mrc.themeforge.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import android.graphics.drawable.Drawable

@Entity(tableName = "installed_apps")
data class InstalledApp(
    @PrimaryKey
    val packageName: String,
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val isSystemApp: Boolean,
    val isLaunchable: Boolean,
    val firstInstallTime: Long,
    val lastUpdateTime: Long,
    val targetSdk: Int,
    val hasCustomIcon: Boolean = false,
    val customIconPath: String? = null,
    val category: String? = null,
    val launchCount: Int = 0,
    val lastLaunchTime: Long = 0L,
    val isHidden: Boolean = false,
    val iconCacheKey: String? = null
) {
    // Non-Room properties
    @androidx.room.Ignore
    var icon: Drawable? = null
    
    @androidx.room.Ignore
    var isSelected: Boolean = false
}