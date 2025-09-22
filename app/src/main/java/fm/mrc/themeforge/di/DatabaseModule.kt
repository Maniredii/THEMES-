package fm.mrc.themeforge.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import fm.mrc.themeforge.data.database.ThemeForgeDatabase
import fm.mrc.themeforge.data.dao.*
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideThemeForgeDatabase(@ApplicationContext context: Context): ThemeForgeDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            ThemeForgeDatabase::class.java,
            "theme_forge_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }
    
    @Provides
    fun provideThemePackDao(database: ThemeForgeDatabase): ThemePackDao {
        return database.themePackDao()
    }
    
    @Provides
    fun provideAppIconDao(database: ThemeForgeDatabase): AppIconDao {
        return database.appIconDao()
    }
    
    @Provides
    fun provideSystemIconDao(database: ThemeForgeDatabase): SystemIconDao {
        return database.systemIconDao()
    }
    
    @Provides
    fun provideWallpaperDao(database: ThemeForgeDatabase): WallpaperDao {
        return database.wallpaperDao()
    }
    
    @Provides
    fun provideInstalledAppDao(database: ThemeForgeDatabase): InstalledAppDao {
        return database.installedAppDao()
    }
    
    @Provides
    fun provideRootBackupDao(database: ThemeForgeDatabase): RootBackupDao {
        return database.rootBackupDao()
    }
}