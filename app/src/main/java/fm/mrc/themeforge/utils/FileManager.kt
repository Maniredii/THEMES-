package fm.mrc.themeforge.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import fm.mrc.themeforge.data.model.ThemePack
import com.google.gson.Gson
import java.io.*
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    companion object {
        const val THEMES_DIRECTORY = "themes"
        const val WALLPAPERS_DIRECTORY = "wallpapers"
        const val ICONS_DIRECTORY = "icons"
        const val BACKUPS_DIRECTORY = "backups"
        const val EXPORTS_DIRECTORY = "exports"
        
        const val THEME_PACK_FILE = "theme_pack.json"
        const val WALLPAPER_FILE = "wallpaper.jpg"
        const val ICONS_FOLDER = "icons"
    }
    
    private val gson = Gson()
    
    /**
     * Get themes directory
     */
    fun getThemesDirectory(): File {
        val themesDir = File(context.filesDir, THEMES_DIRECTORY)
        if (!themesDir.exists()) {
            themesDir.mkdirs()
        }
        return themesDir
    }
    
    /**
     * Get wallpapers directory
     */
    fun getWallpapersDirectory(): File {
        val wallpapersDir = File(context.filesDir, WALLPAPERS_DIRECTORY)
        if (!wallpapersDir.exists()) {
            wallpapersDir.mkdirs()
        }
        return wallpapersDir
    }
    
    /**
     * Get backups directory
     */
    fun getBackupsDirectory(): File {
        val backupsDir = File(context.filesDir, BACKUPS_DIRECTORY)
        if (!backupsDir.exists()) {
            backupsDir.mkdirs()
        }
        return backupsDir
    }
    
    /**
     * Get exports directory (for sharing)
     */
    fun getExportsDirectory(): File {
        val exportsDir = File(context.getExternalFilesDir(null), EXPORTS_DIRECTORY)
        if (!exportsDir.exists()) {
            exportsDir.mkdirs()
        }
        return exportsDir
    }
    
    /**
     * Save wallpaper from Uri
     */
    suspend fun saveWallpaperFromUri(uri: Uri, themePackId: String, wallpaperName: String): Result<String> {
        return try {
            val wallpaperDir = File(getWallpapersDirectory(), themePackId)
            if (!wallpaperDir.exists()) {
                wallpaperDir.mkdirs()
            }
            
            val extension = getFileExtension(uri) ?: "jpg"
            val wallpaperFile = File(wallpaperDir, "$wallpaperName.$extension")
            
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                FileOutputStream(wallpaperFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            
            Result.success(wallpaperFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Export theme pack as ZIP file
     */
    suspend fun exportThemePack(themePack: ThemePack, iconPaths: List<String>, wallpaperPath: String?): Result<File> {
        return try {
            val exportDir = getExportsDirectory()
            val zipFile = File(exportDir, "${themePack.name.replace(" ", "_")}_${System.currentTimeMillis()}.zip")
            
            ZipOutputStream(FileOutputStream(zipFile)).use { zipOut ->
                // Add theme pack JSON
                val themeJson = gson.toJson(themePack)
                zipOut.putNextEntry(ZipEntry(THEME_PACK_FILE))
                zipOut.write(themeJson.toByteArray())
                zipOut.closeEntry()
                
                // Add wallpaper if available
                wallpaperPath?.let { path ->
                    val wallpaperFile = File(path)
                    if (wallpaperFile.exists()) {
                        zipOut.putNextEntry(ZipEntry(WALLPAPER_FILE))
                        FileInputStream(wallpaperFile).use { fileInput ->
                            fileInput.copyTo(zipOut)
                        }
                        zipOut.closeEntry()
                    }
                }
                
                // Add icons
                iconPaths.forEach { iconPath ->
                    val iconFile = File(iconPath)
                    if (iconFile.exists()) {
                        val entryName = "$ICONS_FOLDER/${iconFile.name}"
                        zipOut.putNextEntry(ZipEntry(entryName))
                        FileInputStream(iconFile).use { fileInput ->
                            fileInput.copyTo(zipOut)
                        }
                        zipOut.closeEntry()
                    }
                }
            }
            
            Result.success(zipFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Import theme pack from ZIP file
     */
    suspend fun importThemePack(zipUri: Uri): Result<ImportedThemePack> {
        return try {
            var themePack: ThemePack? = null
            var wallpaperPath: String? = null
            val iconPaths = mutableListOf<String>()
            
            context.contentResolver.openInputStream(zipUri)?.use { inputStream ->
                ZipInputStream(inputStream).use { zipIn ->
                    var entry: ZipEntry?
                    
                    while (zipIn.nextEntry.also { entry = it } != null) {
                        val fileName = entry!!.name
                        
                        when {
                            fileName == THEME_PACK_FILE -> {
                                val json = zipIn.readBytes().toString(Charsets.UTF_8)
                                themePack = gson.fromJson(json, ThemePack::class.java)
                            }
                            fileName == WALLPAPER_FILE -> {
                                val tempId = "temp_${System.currentTimeMillis()}"
                                wallpaperPath = saveStreamToWallpaper(zipIn, tempId, "imported_wallpaper")
                            }
                            fileName.startsWith(ICONS_FOLDER) -> {
                                val iconName = fileName.substringAfterLast("/")
                                if (iconName.isNotEmpty()) {
                                    val tempId = "temp_${System.currentTimeMillis()}"
                                    val iconPath = saveStreamToIcon(zipIn, tempId, iconName)
                                    iconPath?.let { iconPaths.add(it) }
                                }
                            }
                        }
                        zipIn.closeEntry()
                    }
                }
            }
            
            if (themePack != null) {
                Result.success(ImportedThemePack(themePack!!, wallpaperPath, iconPaths))
            } else {
                Result.failure(Exception("Invalid theme pack file"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Get file extension from Uri
     */
    private fun getFileExtension(uri: Uri): String? {
        val mimeType = context.contentResolver.getType(uri)
        return MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
    }
    
    /**
     * Save input stream to wallpaper file
     */
    private fun saveStreamToWallpaper(inputStream: InputStream, themePackId: String, fileName: String): String {
        val wallpaperDir = File(getWallpapersDirectory(), themePackId)
        if (!wallpaperDir.exists()) {
            wallpaperDir.mkdirs()
        }
        
        val wallpaperFile = File(wallpaperDir, "$fileName.jpg")
        FileOutputStream(wallpaperFile).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        
        return wallpaperFile.absolutePath
    }
    
    /**
     * Save input stream to icon file
     */
    private fun saveStreamToIcon(inputStream: InputStream, themePackId: String, fileName: String): String? {
        return try {
            val iconDir = File(context.filesDir, "icons/$themePackId")
            if (!iconDir.exists()) {
                iconDir.mkdirs()
            }
            
            val iconFile = File(iconDir, fileName)
            FileOutputStream(iconFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            
            iconFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Get file URI for sharing
     */
    fun getFileUri(file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }
    
    /**
     * Clean up temporary files
     */
    fun cleanupTempFiles() {
        try {
            val tempDirs = listOf(
                File(getWallpapersDirectory(), "temp"),
                File(context.filesDir, "icons/temp")
            )
            
            tempDirs.forEach { dir ->
                if (dir.exists()) {
                    dir.deleteRecursively()
                }
            }
        } catch (e: Exception) {
            // Ignore cleanup errors
        }
    }
    
    /**
     * Get file size in human readable format
     */
    fun formatFileSize(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        
        return when {
            gb >= 1 -> String.format("%.1f GB", gb)
            mb >= 1 -> String.format("%.1f MB", mb)
            kb >= 1 -> String.format("%.1f KB", kb)
            else -> "$bytes B"
        }
    }
}

data class ImportedThemePack(
    val themePack: ThemePack,
    val wallpaperPath: String?,
    val iconPaths: List<String>
)