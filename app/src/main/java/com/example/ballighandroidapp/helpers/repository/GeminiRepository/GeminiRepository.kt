package com.example.ballighandroidapp.helpers.repository.GeminiRepository


import android.graphics.Bitmap
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content

class GeminiRepository(private val apiKey: String) {

    private val model = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    suspend fun analyzeSeverity(bitmap: Bitmap): Int {
        val prompt = """
            انظر إلى هذه الصورة لمشكلة في حي سكني.
            حدد مستوى خطورتها برقم واحد فقط:
            1 = بسيطة
            2 = متوسطة  
            3 = حرجة
            
            أجب برقم واحد فقط بدون أي كلام إضافي.
        """.trimIndent()

        val response = model.generateContent(
            content {
                image(bitmap)
                text(prompt)
            }
        )
        return response.text?.trim()?.toIntOrNull()?.coerceIn(1, 3) ?: 2
    }
}