package fm.mrc.themeforge.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "wallpapers",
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
data class WallpaperData(
    @PrimaryKey
    val id: String,
    val themePackId: String,
    val name: String,
    val filePath: String,
    val thumbnailPath: String? = null,
    val wallpaperType: WallpaperType,
    val resolution: String, // e.g., "1080x1920"
    val fileSize: Long, // Size in bytes
    val isDefault: Boolean = false,
    val isApplied: Boolean = false,
    val applyType: WallpaperApplyType = WallpaperApplyType.BOTH,
    val category: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class WallpaperType {
    STATIC,
    LIVE,
    VIDEO
}

enum class WallpaperApplyType {
    HOME_SCREEN,
    LOCK_SCREEN,
    BOTH
}