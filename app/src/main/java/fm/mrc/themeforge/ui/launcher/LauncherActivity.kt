package fm.mrc.themeforge.ui.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import fm.mrc.themeforge.ui.MainActivity
import fm.mrc.themeforge.ui.theme.ThemeForgeTheme

@AndroidEntryPoint
class LauncherActivity : ComponentActivity() {
    
    private val viewModel: LauncherViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Handle back press for launcher
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // For a launcher, we usually don't want to close on back press
                // Do nothing or implement custom behavior
            }
        })
        
        setContent {
            ThemeForgeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LauncherScreen(
                        viewModel = viewModel,
                        onAppLaunch = { packageName ->
                            launchApp(packageName)
                        },
                        onOpenThemeForge = {
                            openThemeForgeApp()
                        }
                    )
                }
            }
        }
    }
    
    private fun launchApp(packageName: String) {
        try {
            val intent = packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                viewModel.launchApp(packageName)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Cannot launch this app", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error launching app: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun openThemeForgeApp() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
    }
}