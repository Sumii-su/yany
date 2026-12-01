package com.xinyu.companion.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCompanion(companion: CompanionEntity)

    @Update
    suspend fun updateCompanion(companion: CompanionEntity)

    @Query("SELECT * FROM companions ORDER BY updatedAt DESC, name COLLATE NOCASE ASC")
    fun observeCompanions(): Flow<List<CompanionEntity>>

    @Query("SELECT * FROM companions ORDER BY updatedAt DESC, name COLLATE NOCASE ASC")
    suspend fun getCompanions(): List<CompanionEntity>

    @Query("SELECT * FROM companions WHERE id = :companionId LIMIT 1")
    fun observeCompanion(companionId: String): Flow<CompanionEntity?>

    @Query("SELECT * FROM companions WHERE id = :companionId LIMIT 1")
    suspend fun getCompanion(companionId: String): CompanionEntity?

    @Query("DELETE FROM companions WHERE id = :companionId")
    suspend fun deleteCompanion(companionId: String)

    @Query("DELETE FROM conversations WHERE companionId = :companionId")
    suspend fun deleteConversationsForCompanion(companionId: String)

    @Query(
        """
        SELECT * FROM conversations
        WHERE companionId = :companionId
        ORDER BY updatedAt DESC, createdAt DESC
        """,
    )
    fun observeConversations(companionId: String): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :conversationId LIMIT 1")
    suspend fun getConversation(conversationId: String): ConversationEntity?

    @Query("SELECT id FROM conversations WHERE companionId = :companionId")
    suspend fun getConversationIdsForCompanion(companionId: String): List<String>

    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversation(conversationId: String)

    @Query("UPDATE conversations SET title = :title, updatedAt = :updatedAt WHERE id = :id")
    suspend fun renameConversation(id: String, title: String, updatedAt: Long)
}
