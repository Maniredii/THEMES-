package fm.mrc.themeforge.data.dao

import androidx.room.*
import fm.mrc.themeforge.data.model.RootBackup
import fm.mrc.themeforge.data.model.BackupType
import kotlinx.coroutines.flow.Flow

@Dao
interface RootBackupDao {
    
    @Query("SELECT * FROM root_backups ORDER BY createdAt DESC")
    fun getAllBackups(): Flow<List<RootBackup>>
    
    @Query("SELECT * FROM root_backups WHERE backupType = :type ORDER BY createdAt DESC")
    fun getBackupsByType(type: BackupType): Flow<List<RootBackup>>
    
    @Query("SELECT * FROM root_backups WHERE isRestored = 0 ORDER BY createdAt DESC")
    fun getActiveBackups(): Flow<List<RootBackup>>
    
    @Query("SELECT * FROM root_backups WHERE originalPath = :originalPath ORDER BY createdAt DESC")
    suspend fun getBackupsByOriginalPath(originalPath: String): List<RootBackup>
    
    @Query("SELECT * FROM root_backups WHERE id = :id")
    suspend fun getBackupById(id: String): RootBackup?
    
    @Query("UPDATE root_backups SET isRestored = 1, restoredAt = :timestamp WHERE id = :id")
    suspend fun markAsRestored(id: String, timestamp: Long)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackup(backup: RootBackup)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackups(backups: List<RootBackup>)
    
    @Update
    suspend fun updateBackup(backup: RootBackup)
    
    @Delete
    suspend fun deleteBackup(backup: RootBackup)
    
    @Query("DELETE FROM root_backups WHERE id = :id")
    suspend fun deleteBackupById(id: String)
    
    @Query("DELETE FROM root_backups WHERE isRestored = 1 AND createdAt < :timestamp")
    suspend fun deleteOldRestoredBackups(timestamp: Long)
}