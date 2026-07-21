package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "vault_configs")
data class VaultConfig(
    @PrimaryKey val configKey: String,
    val configValue: String
)

@Entity(tableName = "vault_items")
data class VaultItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val filePath: String,
    val fileType: String, // "PHOTO", "VIDEO", "FILE"
    val fileSize: Long,
    val timestamp: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val deletedTimestamp: Long = 0L
)

@Entity(tableName = "secret_notes")
data class SecretNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface VaultDao {
    // Configs
    @Query("SELECT * FROM vault_configs WHERE configKey = :key LIMIT 1")
    suspend fun getConfig(key: String): VaultConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConfig(config: VaultConfig)

    // Items (Photos/Videos)
    @Query("SELECT * FROM vault_items WHERE isDeleted = 0 ORDER BY timestamp DESC")
    fun getAllItems(): Flow<List<VaultItem>>

    @Query("SELECT * FROM vault_items WHERE fileType = :type AND isDeleted = 0 ORDER BY timestamp DESC")
    fun getItemsByType(type: String): Flow<List<VaultItem>>

    @Query("SELECT * FROM vault_items WHERE isDeleted = 1 ORDER BY deletedTimestamp DESC")
    fun getDeletedItems(): Flow<List<VaultItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: VaultItem)

    @Query("DELETE FROM vault_items WHERE id = :id")
    suspend fun deleteItemById(id: Int)

    @Query("SELECT * FROM vault_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Int): VaultItem?

    @Query("SELECT * FROM vault_items WHERE isDeleted = 1")
    suspend fun getAllDeletedItemsRaw(): List<VaultItem>

    // Notes
    @Query("SELECT * FROM secret_notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<SecretNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: SecretNote)

    @Query("DELETE FROM secret_notes WHERE id = :id")
    suspend fun deleteNoteById(id: Int)
}

@Database(entities = [VaultConfig::class, VaultItem::class, SecretNote::class], version = 2, exportSchema = false)
abstract class VaultDatabase : RoomDatabase() {
    abstract fun vaultDao(): VaultDao
}
