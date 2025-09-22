package fm.mrc.themeforge.data.repository

import fm.mrc.themeforge.data.dao.RootBackupDao
import fm.mrc.themeforge.data.model.RootBackup
import fm.mrc.themeforge.data.model.BackupType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RootBackupRepository @Inject constructor(
    private val rootBackupDao: RootBackupDao
) {
    
    fun getAllBackups(): Flow<List<RootBackup>> {
        return rootBackupDao.getAllBackups()
    }
    
    fun getBackupsByType(type: BackupType): Flow<List<RootBackup>> {
        return rootBackupDao.getBackupsByType(type)
    }
    
    fun getActiveBackups(): Flow<List<RootBackup>> {
        return rootBackupDao.getActiveBackups()
    }
    
    suspend fun getBackupsByOriginalPath(originalPath: String): List<RootBackup> {
        return rootBackupDao.getBackupsByOriginalPath(originalPath)
    }
    
    suspend fun getBackupById(id: String): RootBackup? {
        return rootBackupDao.getBackupById(id)
    }
    
    suspend fun markAsRestored(id: String) {
        rootBackupDao.markAsRestored(id, System.currentTimeMillis())
    }
    
    suspend fun insertBackup(backup: RootBackup) {
        rootBackupDao.insertBackup(backup)
    }
    
    suspend fun insertBackups(backups: List<RootBackup>) {
        rootBackupDao.insertBackups(backups)
    }
    
    suspend fun updateBackup(backup: RootBackup) {
        rootBackupDao.updateBackup(backup)
    }
    
    suspend fun deleteBackup(backup: RootBackup) {
        rootBackupDao.deleteBackup(backup)
    }
    
    suspend fun deleteBackupById(id: String) {
        rootBackupDao.deleteBackupById(id)
    }
    
    suspend fun deleteOldRestoredBackups(daysOld: Int = 30) {
        val timestamp = System.currentTimeMillis() - (daysOld * 24 * 60 * 60 * 1000L)
        rootBackupDao.deleteOldRestoredBackups(timestamp)
    }
}