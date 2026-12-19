package com.example.viewer.core.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.viewer.core.model.DocStatus
import com.example.viewer.core.model.DocumentKind
import kotlinx.coroutines.flow.Flow

class PortoConverters {
    @TypeConverter fun kindTo(value: DocumentKind): String = value.name
    @TypeConverter fun kindFrom(value: String): DocumentKind = DocumentKind.valueOf(value)
    @TypeConverter fun statusTo(value: DocStatus): String = value.name
    @TypeConverter fun statusFrom(value: String): DocStatus = DocStatus.valueOf(value)
}

@Entity(
    tableName = "documents",
    indices = [Index("uri"), Index("lastOpenedAt"), Index("fingerprint")],
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val documentId: Long = 0,
    val uri: String,
    val kind: DocumentKind,
    val status: DocStatus,
    val spoolKey: String?,
    val displayName: String,
    val mimeType: String?,
    val sizeBytes: Long?,
    val sourceLastModified: Long?,
    val fingerprint: String,
    val createdAt: Long,
    val lastOpenedAt: Long,
    val positionJson: String?,
    val progress: Float = 0f,
    val ttlExpiresAt: Long?,
    val pinned: Boolean = false,
    val autoPinned: Boolean = false,
    val detectedFormat: String? = null,
)

@Entity(
    tableName = "metrics",
    primaryKeys = ["name", "dimension", "dayBucket"],
)
data class MetricEntity(
    val name: String,
    val dimension: String,
    val dayBucket: String,
    val value: Long,
)

@Dao
interface DocumentDao {
    @Query("UPDATE documents SET positionJson = :position, progress = :progress, autoPinned = :autoPin WHERE documentId = :id")
    suspend fun updatePosition(id: Long, position: String, progress: Float, autoPin: Boolean)

    @Query("UPDATE documents SET pinned = :pinned WHERE documentId = :id")
    suspend fun updateUserPin(id: Long, pinned: Boolean)

    @Query("UPDATE documents SET autoPinned = :pinned WHERE documentId = :id")
    suspend fun updateAutoPin(id: Long, pinned: Boolean)

    @Query("SELECT * FROM documents WHERE kind = 'LIBRARY' AND uri = :uri ORDER BY createdAt, documentId LIMIT 1")
    suspend fun libraryByUri(uri: String): DocumentEntity?

    @Query("SELECT COUNT(*) FROM documents WHERE spoolKey = :key")
    suspend fun referenceCount(key: String): Int

    @Query("SELECT spoolKey FROM documents WHERE spoolKey IS NOT NULL")
    suspend fun liveKeys(): List<String>

    @Query("SELECT * FROM documents")
    suspend fun all(): List<DocumentEntity>

    @Query("SELECT * FROM documents ORDER BY lastOpenedAt DESC")
    fun observeAll(): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE documentId = :id")
    suspend fun get(id: Long): DocumentEntity?

    @Query("SELECT * FROM documents WHERE fingerprint = :fingerprint ORDER BY createdAt ASC, documentId ASC")
    suspend fun byFingerprint(fingerprint: String): List<DocumentEntity>

    @Query("SELECT * FROM documents WHERE uri = :uri ORDER BY lastOpenedAt DESC LIMIT 1")
    suspend fun byUri(uri: String): DocumentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DocumentEntity): Long

    @Query("DELETE FROM documents WHERE documentId = :id")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM documents WHERE autoPinned = 1 ORDER BY lastOpenedAt ASC, documentId ASC")
    suspend fun autoPinnedOldest(): List<DocumentEntity>

    @Query("SELECT * FROM documents WHERE kind = 'LIBRARY' AND pinned = 0 ORDER BY lastOpenedAt ASC")
    suspend fun libraryLru(): List<DocumentEntity>

    @Query("SELECT * FROM documents WHERE ttlExpiresAt IS NOT NULL AND ttlExpiresAt < :now AND pinned = 0 AND autoPinned = 0")
    suspend fun expired(now: Long): List<DocumentEntity>

    @Query("SELECT COALESCE(SUM(sizeBytes), 0) FROM documents WHERE spoolKey IS NOT NULL")
    suspend fun snapshotBytes(): Long
}

@Dao
interface MetricDao {
    @Query("SELECT * FROM metrics")
    suspend fun all(): List<MetricEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MetricEntity)

    @Query("SELECT * FROM metrics WHERE name = :name AND dimension = :dimension AND dayBucket = :day")
    suspend fun one(name: String, dimension: String, day: String): MetricEntity?
}

@Database(entities = [DocumentEntity::class, MetricEntity::class], version = 1, exportSchema = true)
@TypeConverters(PortoConverters::class)
abstract class PortoDatabase : RoomDatabase() {
    abstract fun documents(): DocumentDao
    abstract fun metrics(): MetricDao
}
