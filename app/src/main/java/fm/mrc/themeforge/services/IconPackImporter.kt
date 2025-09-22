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
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IconPackImporter @Inject constructor(
    private val context: Context
) {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    suspend fun importIconPack(inputUri: Uri): IconPackImportResult = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(inputUri)
                ?: return@withContext IconPackImportResult(
                    success = false,
                    errorMessage = "Failed to open input stream"
                )

            val iconPackFiles = mutableListOf<IconPackFile>()
            var iconPack: IconPack? = null

            ZipInputStream(BufferedInputStream(inputStream)).use { zipIn ->
                var entry: ZipEntry? = zipIn.nextEntry
                
                while (entry != null) {
                    if (!entry.isDirectory) {
                        val entryName = entry.name
                        val entryData = zipIn.readBytes()

                        when {
                            entryName == "theme.json" -> {
                                try {
                                    val themeJsonString = String(entryData, Charsets.UTF_8)
                                    iconPack = json.decodeFromString(IconPack.serializer(), themeJsonString)
                                    iconPackFiles.add(
                                        IconPackFile(
                                            path = entryName,
                                            type = IconPackFileType.METADATA,
                                            data = entryData
                                        )
                                    )
                                } catch (e: Exception) {
                                    Log.e("IconPackImporter", "Failed to parse theme.json", e)
                                    return@withContext IconPackImportResult(
                                        success = false,
                                        errorMessage = "Invalid theme.json format: ${e.message}"
                                    )
                                }
                            }
                            
                            entryName.startsWith("icons/") && isValidImageFile(entryName) -> {
                                iconPackFiles.add(
                                    IconPackFile(
                                        path = entryName,
                                        type = IconPackFileType.ICON,
                                        data = entryData
                                    )
                                )
                            }
                            
                            entryName.startsWith("wallpapers/") && isValidImageFile(entryName) -> {
                                iconPackFiles.add(
                                    IconPackFile(
                                        path = entryName,
                                        type = IconPackFileType.WALLPAPER,
                                        data = entryData
                                    )
                                )
                            }
                        }
                    }
                    
                    zipIn.closeEntry()
                    entry = zipIn.nextEntry
                }
            }

            if (iconPack == null) {
                return@withContext IconPackImportResult(
                    success = false,
                    errorMessage = "theme.json not found in icon pack"
                )
            }

            val iconFiles = iconPackFiles.filter { it.type == IconPackFileType.ICON }
            val wallpaperFiles = iconPackFiles.filter { it.type == IconPackFileType.WALLPAPER }

            // Validate icon pack structure
            val validationResult = validateIconPack(iconPack!!, iconFiles, wallpaperFiles)
            if (!validationResult.first) {
                return@withContext IconPackImportResult(
                    success = false,
                    errorMessage = validationResult.second
                )
            }

            // Process and store the icon pack
            val processResult = processImportedIconPack(iconPack!!, iconFiles, wallpaperFiles)
            
            Log.d("IconPackImporter", "Successfully imported icon pack: ${iconFiles.size} icons, ${wallpaperFiles.size} wallpapers")

            IconPackImportResult(
                success = processResult,
                iconPack = iconPack,
                importedIconCount = iconFiles.size,
                importedWallpaperCount = wallpaperFiles.size,
                errorMessage = if (!processResult) "Failed to process imported files" else null
            )

        } catch (e: Exception) {
            Log.e("IconPackImporter", "Failed to import icon pack", e)
            IconPackImportResult(
                success = false,
                errorMessage = e.message ?: "Unknown error occurred during import"
            )
        }
    }

    suspend fun validateIconPackUri(inputUri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(inputUri) ?: return@withContext false
            
            ZipInputStream(BufferedInputStream(inputStream)).use { zipIn ->
                var hasThemeJson = false
                var hasIcons = false
                
                var entry: ZipEntry? = zipIn.nextEntry
                while (entry != null) {
                    when {
                        entry.name == "theme.json" -> hasThemeJson = true
                        entry.name.startsWith("icons/") && isValidImageFile(entry.name) -> hasIcons = true
                    }
                    
                    zipIn.closeEntry()
                    entry = zipIn.nextEntry
                }
                
                hasThemeJson && hasIcons
            }
        } catch (e: Exception) {
            Log.e("IconPackImporter", "Failed to validate icon pack URI", e)
            false
        }
    }

    private fun validateIconPack(
        iconPack: IconPack,
        iconFiles: List<IconPackFile>,
        wallpaperFiles: List<IconPackFile>
    ): Pair<Boolean, String> {
        // Check if metadata is valid
        if (iconPack.metadata.name.isBlank()) {
            return Pair(false, "Icon pack name cannot be empty")
        }

        if (iconPack.metadata.packageName.isBlank()) {
            return Pair(false, "Icon pack package name cannot be empty")
        }

        // Check if at least some icons exist
        if (iconFiles.isEmpty()) {
            return Pair(false, "Icon pack must contain at least one icon")
        }

        // Check if default.png exists (recommended)
        val hasDefaultIcon = iconFiles.any { it.path == "icons/default.png" }
        if (!hasDefaultIcon) {
            Log.w("IconPackImporter", "Icon pack does not contain default.png - some apps may not have custom icons")
        }

        // Validate icon file names match declared icons
        val declaredIcons = iconPack.icons.values.toSet()
        val actualIconFiles = iconFiles.map { it.path.substringAfterLast("/") }.toSet()
        
        val missingIcons = declaredIcons - actualIconFiles
        if (missingIcons.isNotEmpty()) {
            Log.w("IconPackImporter", "Some declared icons are missing: $missingIcons")
        }

        // Check wallpaper consistency
        if (iconPack.metadata.hasWallpapers && wallpaperFiles.isEmpty()) {
            Log.w("IconPackImporter", "Icon pack claims to have wallpapers but none were found")
        }

        return Pair(true, "")
    }

    private suspend fun processImportedIconPack(
        iconPack: IconPack,
        iconFiles: List<IconPackFile>,
        wallpaperFiles: List<IconPackFile>
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            // TODO: Integrate with your existing storage system
            // This would save the icon pack to your app's internal storage
            // and register it with your theme management system
            
            // Example implementation:
            // 1. Create directory structure for the icon pack
            val iconPackDir = File(context.filesDir, "iconpacks/${iconPack.metadata.packageName}")
            if (!iconPackDir.exists()) {
                iconPackDir.mkdirs()
            }

            // 2. Save icons
            val iconsDir = File(iconPackDir, "icons")
            if (!iconsDir.exists()) {
                iconsDir.mkdirs()
            }

            iconFiles.forEach { iconFile ->
                val iconFileName = iconFile.path.substringAfterLast("/")
                val iconFileOutput = File(iconsDir, iconFileName)
                iconFileOutput.writeBytes(iconFile.data)
            }

            // 3. Save wallpapers if any
            if (wallpaperFiles.isNotEmpty()) {
                val wallpapersDir = File(iconPackDir, "wallpapers")
                if (!wallpapersDir.exists()) {
                    wallpapersDir.mkdirs()
                }

                wallpaperFiles.forEach { wallpaperFile ->
                    val wallpaperFileName = wallpaperFile.path.substringAfterLast("/")
                    val wallpaperFileOutput = File(wallpapersDir, wallpaperFileName)
                    wallpaperFileOutput.writeBytes(wallpaperFile.data)
                }
            }

            // 4. Save metadata
            val metadataFile = File(iconPackDir, "theme.json")
            val metadataJson = json.encodeToString(IconPack.serializer(), iconPack)
            metadataFile.writeText(metadataJson, Charsets.UTF_8)

            Log.d("IconPackImporter", "Successfully processed icon pack to: ${iconPackDir.absolutePath}")
            true

        } catch (e: Exception) {
            Log.e("IconPackImporter", "Failed to process imported icon pack", e)
            false
        }
    }

    private fun isValidImageFile(fileName: String): Boolean {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        return extension in listOf("png", "jpg", "jpeg", "webp")
    }

    private fun getPackageNameFromIconFile(iconFileName: String): String {
        // Remove .png extension and denormalize
        return iconFileName.substringBeforeLast('.')
            .replace('_', '.')
    }
}