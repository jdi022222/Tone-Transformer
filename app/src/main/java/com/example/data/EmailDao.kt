package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmailDao {
    @Query("SELECT * FROM email_conversions ORDER BY timestamp DESC")
    fun getAllConversions(): Flow<List<EmailConversion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversion(conversion: EmailConversion)

    @Query("DELETE FROM email_conversions WHERE id = :id")
    suspend fun deleteConversionById(id: Long)

    @Query("DELETE FROM email_conversions")
    suspend fun clearAllConversions()
}
