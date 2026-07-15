package com.example.service

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    @Json(name = "responseMimeType") val responseMimeType: String? = null,
    @Json(name = "temperature") val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

class GeminiTextTransformer : TextTransformer {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val api = retrofit.create(GeminiApi::class.java)

    override suspend fun transform(
        text: String,
        relationship: String,
        tone: String
    ): TransformationResult {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return TransformationResult(
                subject = "[대체] 이메일 작성 안내",
                body = "안녕하세요,\n\n현재 Gemini API 키가 설정되지 않았습니다. AI Studio의 'Secrets' 패널에서 'GEMINI_API_KEY'를 추가해 주세요.\n\n[입력된 초안]\n$text\n\n감사합니다.",
                profanityDetected = false,
                explanation = "Gemini API 키가 유효하지 않습니다. AI Studio에서 Secrets 키 설정을 완료하면 실시간 AI 변환 기능을 제공합니다.",
                isSuccess = false,
                errorMessage = "API key is empty"
            )
        }

        val systemPrompt = """
            You are a professional Email Tone Transformer (이메일 톤 변환기) that strictly adheres to the SOLID principles in communication.
            Your task is to transform a casual, rough, or inappropriately phrased Korean draft into a professionally structured email.

            The email MUST consist of:
            1. Subject (제목): A concise, professional subject line.
            2. Body (본문): Structured with a Greeting (인사말), Main Context (본문), and Professional Closing (맺음말). It should include line breaks ("\n") for premium readability.

            Instructions based on Sender-Receiver relationship:
            - "상사" (Senior / Manager): Use extreme politeness and respectful honorifics (존칭, 하십시오체). Sound professional and formal.
            - "동료" (Peer / Colleague): Use a friendly but polite business language (해요체/하십시오체, 정중하고 깔끔함).
            - "외부 파트너" (External Partner / Client): Use standard, highly respectful business-class email language (격식과 공손함을 극대화).

            Instructions based on Tone:
            - "기본 (Standard)": Standard professional translation.
            - "사과 (Apologetic)": Sincerely apologetic and polite.
            - "단호 (Firm)": Firm, polite, but assertive.
            - "감사 (Grateful)": Warm and full of professional gratitude.

            Instructions for Slang/Profanity Filtering (비속어 필터링 및 순화):
            - If the original text contains aggressive slang, profanity, or rude phrases (e.g. 존나, 빡치네, 귀찮아, 개꿀, 개사기, 쓰레기, etc.), you must automatically filter them, soften them to polite business phrases, set "profanityDetected" to true, and explain what inappropriate expressions were softened in "explanation".
            - If no slang/profanity is detected, "profanityDetected" must be false, and "explanation" should contain a helpful professional writing tip.

            You MUST respond strictly in JSON format matching this schema. Do not include markdown block fences like ```json ... ```. Output raw JSON only:
            {
              "subject": "String (Email Subject in Korean)",
              "body": "String (Email Body in Korean with appropriate line breaks \n)",
              "profanityDetected": Boolean,
              "explanation": "String (Brief explanation or writing tip in Korean)"
            }
        """.trimIndent()

        val userPrompt = """
            Original Text: "$text"
            Relationship: "$relationship"
            Tone: "$tone"
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = userPrompt)))
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt))),
            generationConfig = GeminiGenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.5f
            )
        )

        return try {
            val response = api.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                // Remove potential markdown code fences if present
                val cleanedJson = jsonText.trim()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                val jsonObject = JSONObject(cleanedJson)
                TransformationResult(
                    subject = jsonObject.optString("subject", "[제목 없음]"),
                    body = jsonObject.optString("body", cleanedJson),
                    profanityDetected = jsonObject.optBoolean("profanityDetected", false),
                    explanation = jsonObject.optString("explanation", "변환 완료되었습니다."),
                    isSuccess = true
                )
            } else {
                throw Exception("Received empty response from Gemini")
            }
        } catch (e: Exception) {
            Log.e("GeminiTransformer", "Error transforming text", e)
            TransformationResult(
                subject = "[오류] 톤 변환 실패",
                body = "죄송합니다, 이메일 변환 처리 중 오류가 발생했습니다.\n\n[원본 텍스트]\n$text",
                profanityDetected = false,
                explanation = "네트워크 상태 또는 API 할당량을 확인해 주세요: ${e.message}",
                isSuccess = false,
                errorMessage = e.message
            )
        }
    }
}
