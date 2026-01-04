package com.traillink.ble.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    fun getAllMessages(): Flow<List<Message>>
    
    @Query("SELECT * FROM messages WHERE direction = :direction ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestMessage(direction: MessageDirection): Message?
    
    @Query("SELECT COUNT(*) FROM messages")
    fun getMessageCount(): Flow<Int>
    
    @Insert
    suspend fun insertMessage(message: Message): Long
    
    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()
    
    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessage(messageId: Long)
}






