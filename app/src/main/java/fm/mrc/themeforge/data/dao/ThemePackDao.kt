package fm.mrc.themeforge.data.dao

import androidx.room.*
import fm.mrc.themeforge.data.model.ThemePack
import kotlinx.coroutines.flow.Flow

@Dao
interface ThemePackDao {
    
    @Query("SELECT * FROM theme_packs ORDER BY createdAt DESC")
    fun getAllThemePacks(): Flow<List<ThemePack>>
    
    @Query("SELECT * FROM theme_packs WHERE id = :id")
    suspend fun getThemePackById(id: String): ThemePack?
    
    @Query("SELECT * FROM theme_packs WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveThemePack(): ThemePack?
    
    @Query("SELECT * FROM theme_packs WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultThemePack(): ThemePack?
    
    @Query("SELECT * FROM theme_packs WHERE name LIKE '%' || :searchQuery || '%'")
    fun searchThemePacks(searchQuery: String): Flow<List<ThemePack>>
    
    @Query("SELECT * FROM theme_packs WHERE tags LIKE '%' || :tag || '%'")
    fun getThemePacksByTag(tag: String): Flow<List<ThemePack>>
    
    @Query("UPDATE theme_packs SET isActive = 0")
    suspend fun deactivateAllThemePacks()
    
    @Query("UPDATE theme_packs SET isActive = 1 WHERE id = :id")
    suspend fun activateThemePack(id: String)
    
    @Query("UPDATE theme_packs SET rating = :rating WHERE id = :id")
    suspend fun updateRating(id: String, rating: Float)
    
    @Query("UPDATE theme_packs SET downloadCount = downloadCount + 1 WHERE id = :id")
    suspend fun incrementDownloadCount(id: String)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThemePack(themePack: ThemePack)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThemePacks(themePacks: List<ThemePack>)
    
    @Update
    suspend fun updateThemePack(themePack: ThemePack)
    
    @Delete
    suspend fun deleteThemePack(themePack: ThemePack)
    
    @Query("DELETE FROM theme_packs WHERE id = :id")
    suspend fun deleteThemePackById(id: String)
    
    @Query("DELETE FROM theme_packs WHERE isDefault = 0")
    suspend fun deleteAllNonDefaultThemePacks()
}