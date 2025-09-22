package fm.mrc.themeforge.data.model

import kotlinx.serialization.Serializable

@Serializable
data class IconPack(
    val metadata: IconPackMetadata,
    val icons: Map<String, String>, // packageName -> iconFileName
    val wallpapers: List<String> = emptyList() // wallpaper file names
)

@Serializable
data class IconPackMetadata(
    val name: String,
    val version: String,
    val author: String,
    val description: String? = null,
    val packageName: String, // Icon pack package identifier
    val iconCount: Int,
    val hasWallpapers: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val minSdkVersion: Int = 21,
    val targetSdkVersion: Int = 34
)

data class IconPackFile(
    val path: String,
    val type: IconPackFileType,
    val data: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as IconPackFile

        if (path != other.path) return false
        if (type != other.type) return false
        if (!data.contentEquals(other.data)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = path.hashCode()
        result = 31 * result + type.hashCode()
        result = 31 * result + data.contentHashCode()
        return result
    }
}

enum class IconPackFileType {
    METADATA, // theme.json
    ICON,     // .png files in /icons/
    WALLPAPER // .png/.jpg files in /wallpapers/
}

data class IconPackImportResult(
    val success: Boolean,
    val iconPack: IconPack? = null,
    val errorMessage: String? = null,
    val importedIconCount: Int = 0,
    val importedWallpaperCount: Int = 0
)

data class IconPackExportResult(
    val success: Boolean,
    val exportPath: String? = null,
    val errorMessage: String? = null,
    val exportedIconCount: Int = 0,
    val exportedWallpaperCount: Int = 0,
    val fileSizeBytes: Long = 0
)