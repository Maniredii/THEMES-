package fm.mrc.themeforge.data.repository

import fm.mrc.themeforge.data.dao.SystemIconDao
import fm.mrc.themeforge.data.model.SystemIcon
import fm.mrc.themeforge.data.model.SystemIconType
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SystemIconRepository @Inject constructor(
    private val systemIconDao: SystemIconDao
) {
    
    fun getSystemIconsByThemePack(themePackId: String): Flow<List<SystemIcon>> {
        return systemIconDao.getSystemIconsByThemePack(themePackId)
    }
    
    fun getSystemIconsByType(iconType: SystemIconType): Flow<List<SystemIcon>> {
        return systemIconDao.getSystemIconsByType(iconType)
    }
    
    fun getAppliedSystemIcons(): Flow<List<SystemIcon>> {
        return systemIconDao.getAppliedSystemIcons()
    }
    
    fun getNonRootSystemIcons(): Flow<List<SystemIcon>> {
        return systemIconDao.getNonRootSystemIcons()
    }
    
    suspend fun getSystemIcon(iconName: String, themePackId: String): SystemIcon? {
        return systemIconDao.getSystemIcon(iconName, themePackId)
    }
    
    suspend fun resetAllSystemIcons() {
        systemIconDao.resetAllSystemIcons()
    }
    
    suspend fun applySystemIcon(id: String) {
        systemIconDao.applySystemIcon(id)
    }
    
    suspend fun updateBackupPath(id: String, backupPath: String) {
        systemIconDao.updateBackupPath(id, backupPath)
    }
    
    suspend fun insertSystemIcon(systemIcon: SystemIcon) {
        systemIconDao.insertSystemIcon(systemIcon)
    }
    
    suspend fun insertSystemIcons(systemIcons: List<SystemIcon>) {
        systemIconDao.insertSystemIcons(systemIcons)
    }
    
    suspend fun updateSystemIcon(systemIcon: SystemIcon) {
        systemIconDao.updateSystemIcon(systemIcon)
    }
    
    suspend fun deleteSystemIcon(systemIcon: SystemIcon) {
        systemIconDao.deleteSystemIcon(systemIcon)
    }
    
    suspend fun deleteSystemIconsByThemePack(themePackId: String) {
        systemIconDao.deleteSystemIconsByThemePack(themePackId)
    }
    
    suspend fun deleteUnappliedSystemIcons() {
        systemIconDao.deleteUnappliedSystemIcons()
    }
}