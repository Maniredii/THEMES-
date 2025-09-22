package fm.mrc.themeforge.data.database

import androidx.room.TypeConverter
import fm.mrc.themeforge.data.model.*
import java.util.Date

class Converters {
    
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
    
    @TypeConverter
    fun fromIconType(iconType: IconType): String {
        return iconType.name
    }
    
    @TypeConverter
    fun toIconType(iconType: String): IconType {
        return IconType.valueOf(iconType)
    }
    
    @TypeConverter
    fun fromSystemIconType(systemIconType: SystemIconType): String {
        return systemIconType.name
    }
    
    @TypeConverter
    fun toSystemIconType(systemIconType: String): SystemIconType {
        return SystemIconType.valueOf(systemIconType)
    }
    
    @TypeConverter
    fun fromWallpaperType(wallpaperType: WallpaperType): String {
        return wallpaperType.name
    }
    
    @TypeConverter
    fun toWallpaperType(wallpaperType: String): WallpaperType {
        return WallpaperType.valueOf(wallpaperType)
    }
    
    @TypeConverter
    fun fromWallpaperApplyType(applyType: WallpaperApplyType): String {
        return applyType.name
    }
    
    @TypeConverter
    fun toWallpaperApplyType(applyType: String): WallpaperApplyType {
        return WallpaperApplyType.valueOf(applyType)
    }
    
    @TypeConverter
    fun fromBackupType(backupType: BackupType): String {
        return backupType.name
    }
    
    @TypeConverter
    fun toBackupType(backupType: String): BackupType {
        return BackupType.valueOf(backupType)
    }
}