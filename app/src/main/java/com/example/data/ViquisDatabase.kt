package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val modeId: String = ViquisMode.GENERAL.id,
    val toneId: String = ViquisTone.BALANCED.id,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("conversationId")],
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: Long,
    val role: String, // "user" or "model"
    val text: String,
    val imageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Dao
interface ViquisDao {
    @Query("SELECT * FROM conversations ORDER BY updatedAt DESC")
    fun observeConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC, id ASC")
    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY createdAt ASC, id ASC")
    suspend fun getMessagesOnce(conversationId: Long): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity): Long

    @Query("UPDATE conversations SET title = :title, modeId = :modeId, toneId = :toneId, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateConversation(id: Long, title: String, modeId: String, toneId: String, updatedAt: Long)

    @Query("UPDATE conversations SET updatedAt = :updatedAt WHERE id = :id")
    suspend fun touchConversation(id: Long, updatedAt: Long)

    @Query("UPDATE conversations SET modeId = :modeId, toneId = :toneId WHERE id = :id")
    suspend fun updateConversationStyle(id: Long, modeId: String, toneId: String)

    @Query("DELETE FROM conversations WHERE id = :id")
    suspend fun deleteConversation(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long
}

@Database(
    entities = [ConversationEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ViquisDatabase : RoomDatabase() {
    abstract fun viquisDao(): ViquisDao

    companion object {
        @Volatile
        private var instance: ViquisDatabase? = null

        fun getInstance(context: Context): ViquisDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ViquisDatabase::class.java,
                    "viquis_local.db",
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { instance = it }
            }
        }
    }
}

class ViquisHistoryRepository(private val dao: ViquisDao) {
    fun observeConversations(): Flow<List<ConversationEntity>> = dao.observeConversations()

    fun observeMessages(conversationId: Long): Flow<List<MessageEntity>> =
        dao.observeMessages(conversationId)

    suspend fun getMessagesOnce(conversationId: Long): List<MessageEntity> =
        dao.getMessagesOnce(conversationId)

    suspend fun createConversation(title: String, mode: ViquisMode, tone: ViquisTone): Long {
        return dao.insertConversation(
            ConversationEntity(
                title = title.trim().ifEmpty { "Nueva conversación" },
                modeId = mode.id,
                toneId = tone.id,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun saveMessage(
        conversationId: Long,
        role: String,
        text: String,
        imageUri: String? = null,
    ): Long {
        val id = dao.insertMessage(
            MessageEntity(
                conversationId = conversationId,
                role = role,
                text = text,
                imageUri = imageUri,
                createdAt = System.currentTimeMillis(),
            )
        )
        dao.touchConversation(conversationId, System.currentTimeMillis())
        return id
    }

    suspend fun updateStyle(conversationId: Long, mode: ViquisMode, tone: ViquisTone) {
        dao.updateConversationStyle(conversationId, mode.id, tone.id)
    }

    suspend fun deleteConversation(conversationId: Long) {
        dao.deleteConversation(conversationId)
    }
}
