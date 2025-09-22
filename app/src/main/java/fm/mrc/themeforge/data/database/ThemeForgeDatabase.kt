package fm.mrc.themeforge.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import fm.mrc.themeforge.data.model.*
import fm.mrc.themeforge.data.dao.*

@Database(
    entities = [
        ThemePack::class,
        AppIcon::class,
        SystemIcon::class,
        WallpaperData::class,
        InstalledApp::class,
        RootBackup::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ThemeForgeDatabase : RoomDatabase() {
    
    abstract fun themePackDao(): ThemePackDao
    abstract fun appIconDao(): AppIconDao
    abstract fun systemIconDao(): SystemIconDao
    abstract fun wallpaperDao(): WallpaperDao
    abstract fun installedAppDao(): InstalledAppDao
    abstract fun rootBackupDao(): RootBackupDao
    
    companion object {
        @Volatile
        private var INSTANCE: ThemeForgeDatabase? = null
        
        fun getDatabase(context: Context): ThemeForgeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ThemeForgeDatabase::class.java,
                    "theme_forge_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}