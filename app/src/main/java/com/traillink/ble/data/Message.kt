package com.traillink.ble.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val direction: MessageDirection,
    val timestamp: Long = System.currentTimeMillis(),
    val nodeId: String? = null
)

enum class MessageDirection {
    SENT,
    RECEIVED
}






