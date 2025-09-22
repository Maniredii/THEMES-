package fm.mrc.themeforge.services

import android.content.Context
import android.net.Uri
import android.util.Log
import fm.mrc.themeforge.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IconPackManager @Inject constructor(
    private val context: Context,
    private val iconPackExporter: IconPackExporter,
    private val iconPackImporter: IconPackImporter
) {
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    companion object {
        private const val ICON_PACKS_DIR = "iconpacks"
        private const val TAG = "IconPackManager"
    }

    suspend fun importIconPack(inputUri: Uri): IconPackImportResult {
        return iconPackImporter.importIconPack(inputUri)
    }

    suspend fun exportIconPack(
        iconPackId: String,
        outputUri: Uri
    ): IconPackExportResult = withContext(Dispatchers.IO) {
        try {
            val iconPack = getIconPack(iconPackId)
                ?: return@withContext IconPackExportResult(
                    success = false,
                    errorMessage = "Icon pack not found: $iconPackId"
                )

            val iconFiles = loadIconFiles(iconPackId)
            val wallpaperFiles = loadWallpaperFiles(iconPackId)

            iconPackExporter.exportIconPack(iconPack, iconFiles, wallpaperFiles, outputUri)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to export icon pack: $iconPackId", e)
            IconPackExportResult(
                success = false,
                errorMessage = e.message ?: "Unknown error occurred during export"
            )
        }
    }

    suspend fun exportThemeAsIconPack(
        themePack: ThemePack,
        outputUri: Uri
    ): IconPackExportResult {
        return iconPackExporter.exportThemePackAsIconPack(themePack, outputUri)
    }

    suspend fun getIconPack(iconPackId: String): IconPack? = withContext(Dispatchers.IO) {
        try {
            val iconPackDir = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId")
            val metadataFile = File(iconPackDir, "theme.json")
            
            if (!metadataFile.exists()) {
                Log.w(TAG, "Metadata file not found for icon pack: $iconPackId")
                return@withContext null
            }

            val metadataJson = metadataFile.readText(Charsets.UTF_8)
            json.decodeFromString(IconPack.serializer(), metadataJson)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to load icon pack: $iconPackId", e)
            null
        }
    }

    fun getAllIconPacks(): Flow<List<IconPack>> = flow {
        try {
            val iconPacksDir = File(context.filesDir, ICON_PACKS_DIR)
            if (!iconPacksDir.exists()) {
                emit(emptyList())
                return@flow
            }

            val iconPacks = mutableListOf<IconPack>()
            
            iconPacksDir.listFiles()?.forEach { iconPackDir ->
                if (iconPackDir.isDirectory) {
                    getIconPack(iconPackDir.name)?.let { iconPack ->
                        iconPacks.add(iconPack)
                    }
                }
            }
            
            emit(iconPacks.sortedBy { it.metadata.name })

        } catch (e: Exception) {
            Log.e(TAG, "Failed to load icon packs", e)
            emit(emptyList())
        }
    }

    suspend fun deleteIconPack(iconPackId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val iconPackDir = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId")
            if (iconPackDir.exists()) {
                iconPackDir.deleteRecursively()
                Log.d(TAG, "Successfully deleted icon pack: $iconPackId")
                true
            } else {
                Log.w(TAG, "Icon pack directory not found: $iconPackId")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete icon pack: $iconPackId", e)
            false
        }
    }

    suspend fun getIconForApp(iconPackId: String, packageName: String): ByteArray? = withContext(Dispatchers.IO) {
        try {
            val iconPack = getIconPack(iconPackId) ?: return@withContext null
            
            // Check for specific app icon
            val normalizedPackageName = normalizePackageName(packageName)
            val specificIconFile = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId/icons/$normalizedPackageName.png")
            
            if (specificIconFile.exists()) {
                return@withContext specificIconFile.readBytes()
            }

            // Fall back to default icon
            val defaultIconFile = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId/icons/default.png")
            if (defaultIconFile.exists()) {
                return@withContext defaultIconFile.readBytes()
            }

            null
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get icon for app: $packageName in pack: $iconPackId", e)
            null
        }
    }

    suspend fun hasIconForApp(iconPackId: String, packageName: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val normalizedPackageName = normalizePackageName(packageName)
            val iconFile = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId/icons/$normalizedPackageName.png")
            iconFile.exists()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to check icon for app: $packageName in pack: $iconPackId", e)
            false
        }
    }

    suspend fun getIconPackWallpapers(iconPackId: String): List<File> = withContext(Dispatchers.IO) {
        try {
            val wallpapersDir = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId/wallpapers")
            if (wallpapersDir.exists() && wallpapersDir.isDirectory) {
                wallpapersDir.listFiles { file ->
                    file.isFile && isValidImageFile(file.name)
                }?.toList() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get wallpapers for icon pack: $iconPackId", e)
            emptyList()
        }
    }

    suspend fun validateIconPackFile(inputUri: Uri): Boolean {
        return iconPackImporter.validateIconPackUri(inputUri)
    }

    private suspend fun loadIconFiles(iconPackId: String): Map<String, ByteArray> = withContext(Dispatchers.IO) {
        try {
            val iconsDir = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId/icons")
            if (!iconsDir.exists()) return@withContext emptyMap()

            val iconFiles = mutableMapOf<String, ByteArray>()
            
            iconsDir.listFiles { file ->
                file.isFile && file.extension.lowercase() == "png"
            }?.forEach { iconFile ->
                val packageName = iconFile.nameWithoutExtension
                iconFiles[packageName] = iconFile.readBytes()
            }
            
            iconFiles
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load icon files for pack: $iconPackId", e)
            emptyMap()
        }
    }

    private suspend fun loadWallpaperFiles(iconPackId: String): Map<String, ByteArray> = withContext(Dispatchers.IO) {
        try {
            val wallpapersDir = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId/wallpapers")
            if (!wallpapersDir.exists()) return@withContext emptyMap()

            val wallpaperFiles = mutableMapOf<String, ByteArray>()
            
            wallpapersDir.listFiles { file ->
                file.isFile && isValidImageFile(file.name)
            }?.forEach { wallpaperFile ->
                wallpaperFiles[wallpaperFile.name] = wallpaperFile.readBytes()
            }
            
            wallpaperFiles
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load wallpaper files for pack: $iconPackId", e)
            emptyMap()
        }
    }

    private fun normalizePackageName(packageName: String): String {
        return packageName.replace(Regex("[^a-zA-Z0-9._]"), "_")
    }

    private fun isValidImageFile(fileName: String): Boolean {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return extension in listOf("png", "jpg", "jpeg", "webp")
    }

    suspend fun getIconPackStats(iconPackId: String): IconPackStats? = withContext(Dispatchers.IO) {
        try {
            val iconPack = getIconPack(iconPackId) ?: return@withContext null
            val iconsDir = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId/icons")
            val wallpapersDir = File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId/wallpapers")
            
            val iconCount = iconsDir.listFiles { file ->
                file.isFile && file.extension.lowercase() == "png"
            }?.size ?: 0
            
            val wallpaperCount = if (wallpapersDir.exists()) {
                wallpapersDir.listFiles { file ->
                    file.isFile && isValidImageFile(file.name)
                }?.size ?: 0
            } else 0
            
            val totalSize = calculateDirectorySize(File(context.filesDir, "$ICON_PACKS_DIR/$iconPackId"))
            
            IconPackStats(
                iconPackId = iconPackId,
                iconCount = iconCount,
                wallpaperCount = wallpaperCount,
                totalSizeBytes = totalSize,
                hasDefaultIcon = File(iconsDir, "default.png").exists()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get stats for icon pack: $iconPackId", e)
            null
        }
    }

    private fun calculateDirectorySize(directory: File): Long {
        var size = 0L
        if (directory.exists() && directory.isDirectory) {
            directory.walkTopDown().forEach { file ->
                if (file.isFile) {
                    size += file.length()
                }
            }
        }
        return size
    }
}

data class IconPackStats(
    val iconPackId: String,
    val iconCount: Int,
    val wallpaperCount: Int,
    val totalSizeBytes: Long,
    val hasDefaultIcon: Boolean
)