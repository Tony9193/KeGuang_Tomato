package com.yl.focus.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "focus_session")
data class FocusSessionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "subject_id") val subjectId: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "ended_at") val endedAt: Long,
    @ColumnInfo(name = "active_ms") val activeMs: Long,
    @ColumnInfo(name = "end_reason") val endReason: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "focus_segment",
    primaryKeys = ["session_id", "sequence_no"],
    foreignKeys = [ForeignKey(
        entity = FocusSessionEntity::class,
        parentColumns = ["id"],
        childColumns = ["session_id"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("session_id"), Index("start_at")],
)
data class FocusSegmentEntity(
    @ColumnInfo(name = "session_id") val sessionId: String,
    @ColumnInfo(name = "sequence_no") val sequenceNo: Int,
    @ColumnInfo(name = "start_at") val startAt: Long,
    @ColumnInfo(name = "end_at") val endAt: Long,
)

data class SessionWithSegments(
    @Embedded val session: FocusSessionEntity,
    @Relation(parentColumn = "id", entityColumn = "session_id")
    val segments: List<FocusSegmentEntity>,
)

@Dao
interface FocusDao {
    @Transaction
    @Query("SELECT * FROM focus_session ORDER BY started_at DESC")
    fun observeSessions(): Flow<List<SessionWithSegments>>

    @Transaction
    @Query("SELECT * FROM focus_session ORDER BY started_at DESC")
    suspend fun getAllSessions(): List<SessionWithSegments>

    @Query("SELECT EXISTS(SELECT 1 FROM focus_session WHERE id = :id)")
    suspend fun exists(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSession(session: FocusSessionEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSegments(segments: List<FocusSegmentEntity>)

    @Transaction
    suspend fun insertSessionWithSegments(session: FocusSessionEntity, segments: List<FocusSegmentEntity>) {
        if (!exists(session.id)) {
            insertSession(session)
            insertSegments(segments)
        }
    }
}

@Database(entities = [FocusSessionEntity::class, FocusSegmentEntity::class], version = 1, exportSchema = false)
abstract class FocusDatabase : RoomDatabase() {
    abstract fun focusDao(): FocusDao

    companion object {
        @Volatile private var instance: FocusDatabase? = null
        fun get(context: android.content.Context): FocusDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, FocusDatabase::class.java, "yl_app.db")
                .fallbackToDestructiveMigration()
                .build().also { instance = it }
        }
    }
}
