package com.example.service

interface TextTransformer {
    suspend fun transform(
        text: String,
        relationship: String,
        tone: String
    ): TransformationResult
}

data class TransformationResult(
    val subject: String,
    val body: String,
    val profanityDetected: Boolean,
    val explanation: String,
    val isSuccess: Boolean = true,
    val errorMessage: String? = null
)
