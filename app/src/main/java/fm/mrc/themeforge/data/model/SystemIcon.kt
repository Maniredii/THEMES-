package fm.mrc.themeforge.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "system_icons",
    foreignKeys = [
        ForeignKey(
            entity = ThemePack::class,
            parentColumns = ["id"],
            childColumns = ["themePackId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["themePackId"])
    ]
)
data class SystemIcon(
    @PrimaryKey
    val id: String,
    val themePackId: String,
    val iconName: String,
    val iconPath: String,
    val originalPath: String? = null,
    val backupPath: String? = null,
    val iconType: SystemIconType,
    val isApplied: Boolean = false,
    val requiresRoot: Boolean = true,
    val systemPath: String, // Path in /system/
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class SystemIconType {
    WIFI,
    MOBILE_DATA,
    BATTERY,
    BLUETOOTH,
    LOCATION,
    AIRPLANE_MODE,
    DO_NOT_DISTURB,
    RINGER_SILENT,
    RINGER_VIBRATE,
    RINGER_NORMAL,
    NOTIFICATION,
    QUICK_SETTINGS,
    STATUS_BAR_CLOCK,
    NAVIGATION_BAR,
    OTHER
}