package fm.mrc.themeforge.services

import android.content.Context
import android.net.Uri
import android.util.Log
import fm.mrc.themeforge.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.*
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IconPackExporter @Inject constructor(
    private val context: Context
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportIconPack(
        iconPack: IconPack,
        iconFiles: Map<String, ByteArray>, // packageName -> icon data
        wallpaperFiles: Map<String, ByteArray>, // wallpaper name -> wallpaper data
        outputUri: Uri
    ): IconPackExportResult = withContext(Dispatchers.IO) {
        try {
            val outputStream = context.contentResolver.openOutputStream(outputUri)
                ?: return@withContext IconPackExportResult(
                    success = false,
                    errorMessage = "Failed to open output stream"
                )

            var exportedIconCount = 0
            var exportedWallpaperCount = 0
            var totalSize = 0L

            ZipOutputStream(BufferedOutputStream(outputStream)).use { zipOut ->
                // Export theme.json
                val themeJson = json.encodeToString(IconPack.serializer(), iconPack)
                val themeJsonBytes = themeJson.toByteArray(Charsets.UTF_8)
                zipOut.putNextEntry(ZipEntry("theme.json"))
                zipOut.write(themeJsonBytes)
                zipOut.closeEntry()
                totalSize += themeJsonBytes.size

                // Export icons
                iconFiles.forEach { (packageName, iconData) ->
                    val normalizedPackageName = normalizePackageName(packageName)
                    val iconPath = "icons/$normalizedPackageName.png"
                    
                    zipOut.putNextEntry(ZipEntry(iconPath))
                    zipOut.write(iconData)
                    zipOut.closeEntry()
                    
                    exportedIconCount++
                    totalSize += iconData.size
                }

                // Export default icon if available
                iconFiles["default"]?.let { defaultIconData ->
                    zipOut.putNextEntry(ZipEntry("icons/default.png"))
                    zipOut.write(defaultIconData)
                    zipOut.closeEntry()
                    totalSize += defaultIconData.size
                }

                // Export wallpapers
                if (wallpaperFiles.isNotEmpty()) {
                    wallpaperFiles.forEach { (wallpaperName, wallpaperData) ->
                        val wallpaperPath = "wallpapers/$wallpaperName"
                        
                        zipOut.putNextEntry(ZipEntry(wallpaperPath))
                        zipOut.write(wallpaperData)
                        zipOut.closeEntry()
                        
                        exportedWallpaperCount++
                        totalSize += wallpaperData.size
                    }
                }
            }

            Log.d("IconPackExporter", "Successfully exported icon pack: $exportedIconCount icons, $exportedWallpaperCount wallpapers")

            IconPackExportResult(
                success = true,
                exportPath = outputUri.toString(),
                exportedIconCount = exportedIconCount,
                exportedWallpaperCount = exportedWallpaperCount,
                fileSizeBytes = totalSize
            )

        } catch (e: Exception) {
            Log.e("IconPackExporter", "Failed to export icon pack", e)
            IconPackExportResult(
                success = false,
                errorMessage = e.message ?: "Unknown error occurred during export"
            )
        }
    }

    suspend fun exportThemePackAsIconPack(
        themePack: ThemePack,
        outputUri: Uri
    ): IconPackExportResult = withContext(Dispatchers.IO) {
        try {
            // Convert ThemePack to IconPack format
            val iconPackMetadata = IconPackMetadata(
                name = themePack.name,
                version = "1.0",
                author = "ThemeForge User",
                description = themePack.description,
                packageName = "themeforge.${themePack.id}",
                iconCount = 0, // Will be updated when we count actual icons
                hasWallpapers = false // Will be updated if wallpapers exist
            )

            // TODO: Load actual icon files from theme pack
            // This would require integration with your existing theme storage system
            val iconFiles = emptyMap<String, ByteArray>()
            val wallpaperFiles = emptyMap<String, ByteArray>()

            val iconPack = IconPack(
                metadata = iconPackMetadata.copy(
                    iconCount = iconFiles.size,
                    hasWallpapers = wallpaperFiles.isNotEmpty()
                ),
                icons = iconFiles.keys.associateWith { "$it.png" },
                wallpapers = wallpaperFiles.keys.toList()
            )

            exportIconPack(iconPack, iconFiles, wallpaperFiles, outputUri)

        } catch (e: Exception) {
            Log.e("IconPackExporter", "Failed to export theme pack as icon pack", e)
            IconPackExportResult(
                success = false,
                errorMessage = e.message ?: "Unknown error occurred during theme pack export"
            )
        }
    }

    private fun normalizePackageName(packageName: String): String {
        return packageName.replace(Regex("[^a-zA-Z0-9._]"), "_")
    }

    private fun getFileExtension(fileName: String): String {
        return fileName.substringAfterLast('.', "")
    }

    private fun isValidImageExtension(extension: String): Boolean {
        return extension.lowercase() in listOf("png", "jpg", "jpeg", "webp")
    }
}