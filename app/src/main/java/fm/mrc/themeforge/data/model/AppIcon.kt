package fm.mrc.themeforge.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "app_icons",
    foreignKeys = [
        ForeignKey(
            entity = ThemePack::class,
            parentColumns = ["id"],
            childColumns = ["themePackId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["themePackId", "packageName"], unique = true)]
)
data class AppIcon(
    @PrimaryKey
    val id: String,
    val themePackId: String,
    val packageName: String,
    val appName: String,
    val iconPath: String,
    val originalIconPath: String? = null,
    val iconType: IconType = IconType.PNG,
    val isCustom: Boolean = false,
    val isDefault: Boolean = false,
    val category: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class IconType {
    PNG, JPEG, SVG, WEBP, VECTOR_DRAWABLE
}