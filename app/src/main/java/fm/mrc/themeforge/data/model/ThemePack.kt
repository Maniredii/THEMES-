package fm.mrc.themeforge.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "theme_packs")
data class ThemePack(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val author: String,
    val version: String,
    val createdAt: Date,
    val updatedAt: Date,
    val isDefault: Boolean = false,
    val isActive: Boolean = false,
    val primaryColor: String,
    val secondaryColor: String,
    val accentColor: String,
    val backgroundColor: String,
    val textColor: String,
    val wallpaperPath: String? = null,
    val iconPackPath: String? = null,
    val systemIconsPath: String? = null,
    val previewImagePath: String? = null,
    val downloadUrl: String? = null,
    val rating: Float = 0f,
    val downloadCount: Int = 0,
    val size: Long = 0L, // Size in bytes
    val tags: String = "", // Comma-separated tags
    val isShared: Boolean = false,
    val shareCode: String? = null
)