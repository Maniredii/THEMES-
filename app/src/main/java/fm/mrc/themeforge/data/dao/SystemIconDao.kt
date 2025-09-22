package fm.mrc.themeforge.data.dao

import androidx.room.*
import fm.mrc.themeforge.data.model.SystemIcon
import fm.mrc.themeforge.data.model.SystemIconType
import kotlinx.coroutines.flow.Flow

@Dao
interface SystemIconDao {
    
    @Query("SELECT * FROM system_icons WHERE themePackId = :themePackId")
    fun getSystemIconsByThemePack(themePackId: String): Flow<List<SystemIcon>>
    
    @Query("SELECT * FROM system_icons WHERE iconType = :iconType")
    fun getSystemIconsByType(iconType: SystemIconType): Flow<List<SystemIcon>>
    
    @Query("SELECT * FROM system_icons WHERE isApplied = 1")
    fun getAppliedSystemIcons(): Flow<List<SystemIcon>>
    
    @Query("SELECT * FROM system_icons WHERE requiresRoot = 0")
    fun getNonRootSystemIcons(): Flow<List<SystemIcon>>
    
    @Query("SELECT * FROM system_icons WHERE iconName = :iconName AND themePackId = :themePackId")
    suspend fun getSystemIcon(iconName: String, themePackId: String): SystemIcon?
    
    @Query("UPDATE system_icons SET isApplied = 0")
    suspend fun resetAllSystemIcons()
    
    @Query("UPDATE system_icons SET isApplied = 1 WHERE id = :id")
    suspend fun applySystemIcon(id: String)
    
    @Query("UPDATE system_icons SET backupPath = :backupPath WHERE id = :id")
    suspend fun updateBackupPath(id: String, backupPath: String)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSystemIcon(systemIcon: SystemIcon)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSystemIcons(systemIcons: List<SystemIcon>)
    
    @Update
    suspend fun updateSystemIcon(systemIcon: SystemIcon)
    
    @Delete
    suspend fun deleteSystemIcon(systemIcon: SystemIcon)
    
    @Query("DELETE FROM system_icons WHERE themePackId = :themePackId")
    suspend fun deleteSystemIconsByThemePack(themePackId: String)
    
    @Query("DELETE FROM system_icons WHERE isApplied = 0")
    suspend fun deleteUnappliedSystemIcons()
}