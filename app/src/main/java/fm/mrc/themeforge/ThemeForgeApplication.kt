package fm.mrc.themeforge

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ThemeForgeApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        // Initialize any global configurations here
    }
}