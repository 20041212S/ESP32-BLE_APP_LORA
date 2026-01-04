package com.traillink.ble.data

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepository @Inject constructor(
    private val messageDao: MessageDao
) {
    fun getAllMessages(): Flow<List<Message>> = messageDao.getAllMessages()
    
    fun getMessageCount(): Flow<Int> = messageDao.getMessageCount()
    
    suspend fun getLatestSentMessage(): Message? = messageDao.getLatestMessage(MessageDirection.SENT)
    
    suspend fun getLatestReceivedMessage(): Message? = messageDao.getLatestMessage(MessageDirection.RECEIVED)
    
    suspend fun insertMessage(message: Message): Long = messageDao.insertMessage(message)
    
    suspend fun deleteAllMessages() = messageDao.deleteAllMessages()
    
    suspend fun deleteMessage(messageId: Long) = messageDao.deleteMessage(messageId)
}






