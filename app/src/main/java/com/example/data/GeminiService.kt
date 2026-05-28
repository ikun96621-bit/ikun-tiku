package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val MODEL = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /**
     * Checks if the API key is configured and not the placeholder.
     */
    fun isApiKeyConfigured(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return key.isNotEmpty() && key != "MY_GEMINI_API_KEY" && !key.startsWith("placeholder")
    }

    suspend fun explainQuestion(
        category: String,
        questionText: String,
        options: List<String>,
        userAnswer: String,
        correctAnswer: String,
        explanation: String
    ): String = withContext(Dispatchers.IO) {
        if (!isApiKeyConfigured()) {
            return@withContext "API_KEY_NOT_CONFIGURED"
        }

        val prompt = """
            你是一个专业的AI技术刷题导师。请针对以下用户的回答详情给出通俗易懂、生动、有洞察力的分析和拓展讲解。
            
            【题目分类】：$category
            【题目详情】：$questionText
            【备选选项】：
            A. ${options.getOrElse(0) { "" }}
            B. ${options.getOrElse(1) { "" }}
            C. ${options.getOrElse(2) { "" }}
            D. ${options.getOrElse(3) { "" }}
            
            【用户的选择】：$userAnswer
            【标准正确答案】：$correctAnswer
            【默认简短解析】：$explanation
            
            请按如下三个部分生动解答（字数在300字左右）：
            1. 💡 【对错趣味点评】：点评用户的回答（对/错），幽默剖析。
            2. 🔍 【核心原理解析】：用通俗易懂的例子深度剖析背后的核心机制和设计理念。
            3. 🚀 【避坑与开发指南】：结合实际项目经历，说明遇到此类编程场景应牢记什么规范？
            
            请用中文Markdown优雅排版，字字珠玑，重点词加粗。
        """.trimIndent()

        try {
            val key = BuildConfig.GEMINI_API_KEY
            val url = "$BASE_URL?key=$key"

            val requestJson = JSONObject().apply {
                val contentsArray = org.json.JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = org.json.JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)
                
                val systemInstructionObj = JSONObject().apply {
                    val sysPartsArray = org.json.JSONArray().apply {
                        val sysPartObj = JSONObject().apply {
                            put("text", "你是一个专业、幽默风趣的高级技术专家和面试高频主考官。")
                        }
                        put(sysPartObj)
                    }
                    put("parts", sysPartsArray)
                }
                put("systemInstruction", systemInstructionObj)
            }

            val requestBody = requestJson.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext "网络请求失败，错误码：${response.code}。请确认您的 API Key 额度或账户计费功能正常。"
            }

            val responseBodyString = response.body?.string() ?: return@withContext "网络返回空内容"
            val jsonResponse = JSONObject(responseBodyString)
            val candidates = jsonResponse.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text")

            text ?: "AI 提议未成功返回，请重新尝试。"
        } catch (e: Exception) {
            Log.e("GeminiService", "Error calling Gemini API", e)
            "解析服务异常: ${e.localizedMessage ?: "未知网络错误"}。请检查您的网络连接并重试。"
        }
    }
}
