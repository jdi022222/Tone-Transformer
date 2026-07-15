package com.example.data

import kotlinx.coroutines.flow.Flow

class EmailRepository(private val emailDao: EmailDao) {
    val allConversions: Flow<List<EmailConversion>> = emailDao.getAllConversions()

    suspend fun insert(conversion: EmailConversion) {
        emailDao.insertConversion(conversion)
    }

    suspend fun delete(id: Long) {
        emailDao.deleteConversionById(id)
    }

    suspend fun clearAll() {
        emailDao.clearAllConversions()
    }
}
