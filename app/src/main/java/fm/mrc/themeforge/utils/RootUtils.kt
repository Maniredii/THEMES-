package fm.mrc.themeforge.utils

import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

object RootUtils {
    
    /**
     * Check if device has root access
     */
    fun isRootAvailable(): Boolean {
        return checkRootMethod1() || checkRootMethod2() || checkRootMethod3()
    }
    
    /**
     * Check if root access is granted by attempting to run a simple command
     */
    fun isRootAccessGranted(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("su -c 'id'")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = reader.readLine()
            reader.close()
            process.waitFor()
            output?.contains("uid=0") == true
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Execute root command
     */
    fun executeRootCommand(command: String): Result<String> {
        return try {
            val process = Runtime.getRuntime().exec("su -c '$command'")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val errorReader = BufferedReader(InputStreamReader(process.errorStream))
            
            val output = StringBuilder()
            var line: String?
            
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }
            
            val errorOutput = StringBuilder()
            while (errorReader.readLine().also { line = it } != null) {
                errorOutput.append(line).append("\n")
            }
            
            val exitCode = process.waitFor()
            reader.close()
            errorReader.close()
            
            if (exitCode == 0) {
                Result.success(output.toString())
            } else {
                Result.failure(Exception("Command failed with exit code $exitCode: $errorOutput"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Copy file with root permissions
     */
    fun copyFileWithRoot(sourcePath: String, destinationPath: String): Result<String> {
        val command = "cp '$sourcePath' '$destinationPath'"
        return executeRootCommand(command)
    }
    
    /**
     * Create backup of system file
     */
    fun createBackup(originalPath: String, backupPath: String): Result<String> {
        return copyFileWithRoot(originalPath, backupPath)
    }
    
    /**
     * Restore backup file
     */
    fun restoreBackup(backupPath: String, originalPath: String): Result<String> {
        return copyFileWithRoot(backupPath, originalPath)
    }
    
    /**
     * Check if Magisk is installed
     */
    fun isMagiskInstalled(): Boolean {
        val magiskPaths = arrayOf(
            "/sbin/magisk",
            "/system/bin/magisk",
            "/system/xbin/magisk",
            "/data/adb/magisk",
            "/cache/magisk",
            "/data/magisk"
        )
        
        return magiskPaths.any { File(it).exists() }
    }
    
    /**
     * Get Magisk version
     */
    fun getMagiskVersion(): String? {
        return try {
            val result = executeRootCommand("magisk -v")
            if (result.isSuccess) {
                result.getOrNull()?.trim()
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    private fun checkRootMethod1(): Boolean {
        val buildTags = android.os.Build.TAGS
        return buildTags != null && buildTags.contains("test-keys")
    }
    
    private fun checkRootMethod2(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su"
        )
        return paths.any { File(it).exists() }
    }
    
    private fun checkRootMethod3(): Boolean {
        return try {
            val process = Runtime.getRuntime().exec("which su")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = reader.readLine()
            reader.close()
            !output.isNullOrEmpty()
        } catch (e: Exception) {
            false
        }
    }
}