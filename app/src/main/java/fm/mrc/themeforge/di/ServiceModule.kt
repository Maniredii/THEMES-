package fm.mrc.themeforge.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import fm.mrc.themeforge.services.IconPackExporter
import fm.mrc.themeforge.services.IconPackImporter
import fm.mrc.themeforge.services.IconPackManager
import fm.mrc.themeforge.services.ThemeManager
import fm.mrc.themeforge.utils.IconManager
import fm.mrc.themeforge.utils.FileManager
import fm.mrc.themeforge.data.repository.ThemeRepository
import fm.mrc.themeforge.data.repository.WallpaperRepository
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {
    
    @Provides
    @Singleton
    fun provideThemeManager(
        @ApplicationContext context: Context,
        themeRepository: ThemeRepository,
        wallpaperRepository: WallpaperRepository
    ): ThemeManager {
        return ThemeManager(context, themeRepository, wallpaperRepository)
    }
    
    @Provides
    @Singleton
    fun provideIconManager(@ApplicationContext context: Context): IconManager {
        return IconManager(context)
    }
    
    @Provides
    @Singleton
    fun provideFileManager(@ApplicationContext context: Context): FileManager {
        return FileManager(context)
    }
    
    @Provides
    @Singleton
    fun provideIconPackExporter(
        @ApplicationContext context: Context
    ): IconPackExporter {
        return IconPackExporter(context)
    }
    
    @Provides
    @Singleton
    fun provideIconPackImporter(
        @ApplicationContext context: Context
    ): IconPackImporter {
        return IconPackImporter(context)
    }
    
    @Provides
    @Singleton
    fun provideIconPackManager(
        @ApplicationContext context: Context,
        iconPackExporter: IconPackExporter,
        iconPackImporter: IconPackImporter
    ): IconPackManager {
        return IconPackManager(context, iconPackExporter, iconPackImporter)
    }
}