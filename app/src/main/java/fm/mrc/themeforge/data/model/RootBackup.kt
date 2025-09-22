package fm.mrc.themeforge.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "root_backups")
data class RootBackup(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String? = null,
    val backupPath: String,
    val originalPath: String,
    val backupType: BackupType,
    val createdAt: Long = System.currentTimeMillis(),
    val fileSize: Long,
    val isRestored: Boolean = false,
    val restoredAt: Long? = null,
    val checksumMd5: String? = null
)

enum class BackupType {
    SYSTEM_UI,
    FRAMEWORK,
    FONTS,
    BOOTANIMATION,
    RINGTONES,
    SOUNDS,
    OTHER
}