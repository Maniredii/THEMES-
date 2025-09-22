package fm.mrc.themeforge.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import coil.ImageLoader
import coil.request.ImageRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import fm.mrc.themeforge.data.model.AppIcon
import fm.mrc.themeforge.data.model.IconType
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IconManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val imageLoader = ImageLoader(context)
    
    companion object {
        private const val ICON_SIZE = 192 // Default Android icon size
        private const val QUALITY = 90
    }
    
    /**
     * Get icon directory for theme pack
     */
    fun getIconDirectory(themePackId: String): File {
        val iconsDir = File(context.filesDir, "icons/$themePackId")
        if (!iconsDir.exists()) {
            iconsDir.mkdirs()
        }
        return iconsDir
    }
    
    /**
     * Save custom icon for app
     */
    suspend fun saveCustomIcon(
        drawable: Drawable,
        packageName: String,
        themePackId: String
    ): Result<String> {
        return try {
            val bitmap = drawableToBitmap(drawable)
            val processedBitmap = processIcon(bitmap)
            
            val iconDir = getIconDirectory(themePackId)
            val iconFile = File(iconDir, "$packageName.png")
            
            FileOutputStream(iconFile).use { outputStream ->
                processedBitmap.compress(Bitmap.CompressFormat.PNG, QUALITY, outputStream)
            }
            
            Result.success(iconFile.absolutePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Load icon from file path
     */
    suspend fun loadIconFromPath(iconPath: String): Drawable? {
        return try {
            val request = ImageRequest.Builder(context)
                .data(iconPath)
                .build()
            
            val result = imageLoader.execute(request)
            result.drawable
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Create app icon entry
     */
    fun createAppIcon(
        themePackId: String,
        packageName: String,
        appName: String,
        iconPath: String,
        isCustom: Boolean = true
    ): AppIcon {
        return AppIcon(
            id = "${themePackId}_${packageName}_${System.currentTimeMillis()}",
            themePackId = themePackId,
            packageName = packageName,
            appName = appName,
            iconPath = iconPath,
            iconType = IconType.PNG,
            isCustom = isCustom
        )
    }
    
    /**
     * Process icon bitmap - resize and apply effects
     */
    private fun processIcon(bitmap: Bitmap): Bitmap {
        val processed = Bitmap.createScaledBitmap(bitmap, ICON_SIZE, ICON_SIZE, true)
        return applyRoundedCorners(processed, 24f)
    }
    
    /**
     * Convert drawable to bitmap
     */
    private fun drawableToBitmap(drawable: Drawable): Bitmap {
        if (drawable is BitmapDrawable) {
            return drawable.bitmap
        }
        
        val bitmap = Bitmap.createBitmap(
            drawable.intrinsicWidth.takeIf { it > 0 } ?: ICON_SIZE,
            drawable.intrinsicHeight.takeIf { it > 0 } ?: ICON_SIZE,
            Bitmap.Config.ARGB_8888
        )
        
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        
        return bitmap
    }
    
    /**
     * Apply rounded corners to bitmap
     */
    private fun applyRoundedCorners(bitmap: Bitmap, cornerRadius: Float): Bitmap {
        val output = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        
        val paint = Paint().apply {
            isAntiAlias = true
            color = 0xFF000000.toInt()
        }
        
        val rect = Rect(0, 0, bitmap.width, bitmap.height)
        val rectF = RectF(rect)
        
        canvas.drawRoundRect(rectF, cornerRadius, cornerRadius, paint)
        
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(bitmap, rect, rect, paint)
        
        return output
    }
    
    /**
     * Delete icon file
     */
    fun deleteIcon(iconPath: String): Boolean {
        return try {
            val file = File(iconPath)
            file.delete()
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Clear all icons for theme pack
     */
    fun clearThemePackIcons(themePackId: String): Boolean {
        return try {
            val iconDir = getIconDirectory(themePackId)
            iconDir.deleteRecursively()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Get icon file size
     */
    fun getIconFileSize(iconPath: String): Long {
        return try {
            File(iconPath).length()
        } catch (e: Exception) {
            0L
        }
    }
    
    /**
     * Check if icon file exists
     */
    fun iconExists(iconPath: String): Boolean {
        return File(iconPath).exists()
    }
}