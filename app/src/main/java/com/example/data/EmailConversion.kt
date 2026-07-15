package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "email_conversions")
data class EmailConversion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val originalText: String,
    val convertedSubject: String,
    val convertedBody: String,
    val relationship: String,
    val tone: String,
    val profanityDetected: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
