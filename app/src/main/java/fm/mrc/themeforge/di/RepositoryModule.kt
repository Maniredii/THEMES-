package fm.mrc.themeforge.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import fm.mrc.themeforge.data.repository.*
import fm.mrc.themeforge.data.dao.*
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    
    @Provides
    @Singleton
    fun provideThemeRepository(themePackDao: ThemePackDao): ThemeRepository {
        return ThemeRepository(themePackDao)
    }
    
    @Provides
    @Singleton
    fun provideAppRepository(
        installedAppDao: InstalledAppDao,
        @ApplicationContext context: Context
    ): AppRepository {
        return AppRepository(installedAppDao, context)
    }
    
    @Provides
    @Singleton
    fun provideAppIconRepository(appIconDao: AppIconDao): AppIconRepository {
        return AppIconRepository(appIconDao)
    }
    
    @Provides
    @Singleton
    fun provideSystemIconRepository(systemIconDao: SystemIconDao): SystemIconRepository {
        return SystemIconRepository(systemIconDao)
    }
    
    @Provides
    @Singleton
    fun provideWallpaperRepository(wallpaperDao: WallpaperDao): WallpaperRepository {
        return WallpaperRepository(wallpaperDao)
    }
    
    @Provides
    @Singleton
    fun provideRootBackupRepository(rootBackupDao: RootBackupDao): RootBackupRepository {
        return RootBackupRepository(rootBackupDao)
    }
}