package com.langx.app.data.service

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranslationService @Inject constructor() {
    
    private val translators = mutableMapOf<Pair<String, String>, com.google.mlkit.nl.translate.Translator>()
    
    suspend fun translateText(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): Result<String> {
        return try {
            android.util.Log.d("TranslationService", "translateText called: $text from $sourceLanguage to $targetLanguage")
            
            val sourceLang = mapLanguageCode(sourceLanguage)
            val targetLang = mapLanguageCode(targetLanguage)
            
            android.util.Log.d("TranslationService", "Mapped languages: $sourceLang to $targetLang")
            
            if (sourceLang == targetLang) {
                android.util.Log.d("TranslationService", "Same language, returning original text")
                return Result.success(text)
            }
            
            val translator = getOrCreateTranslator(sourceLang, targetLang)
            
            android.util.Log.d("TranslationService", "Downloading model if needed...")
            // Descargar modelo si es necesario (no requiere WiFi)
            val conditions = DownloadConditions.Builder().build()
            
            translator.downloadModelIfNeeded(conditions).await()
            
            android.util.Log.d("TranslationService", "Model ready, translating...")
            // Traducir
            val translatedText = translator.translate(text).await()
            android.util.Log.d("TranslationService", "Translation successful: $translatedText")
            Result.success(translatedText)
        } catch (e: Exception) {
            android.util.Log.e("TranslationService", "Translation error", e)
            Result.failure(e)
        }
    }
    
    private fun getOrCreateTranslator(
        sourceLanguage: String,
        targetLanguage: String
    ): com.google.mlkit.nl.translate.Translator {
        val key = Pair(sourceLanguage, targetLanguage)
        
        return translators.getOrPut(key) {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(sourceLanguage)
                .setTargetLanguage(targetLanguage)
                .build()
            Translation.getClient(options)
        }
    }
    
    fun closeTranslators() {
        translators.values.forEach { it.close() }
        translators.clear()
    }
    
    private fun mapLanguageCode(code: String): String {
        return when (code.lowercase()) {
            "es" -> TranslateLanguage.SPANISH
            "en" -> TranslateLanguage.ENGLISH
            "fr" -> TranslateLanguage.FRENCH
            "de" -> TranslateLanguage.GERMAN
            "it" -> TranslateLanguage.ITALIAN
            "pt" -> TranslateLanguage.PORTUGUESE
            "ru" -> TranslateLanguage.RUSSIAN
            "zh" -> TranslateLanguage.CHINESE
            "ja" -> TranslateLanguage.JAPANESE
            "ko" -> TranslateLanguage.KOREAN
            "ar" -> TranslateLanguage.ARABIC
            else -> TranslateLanguage.ENGLISH
        }
    }
    
    fun getSupportedLanguages(): List<String> {
        return listOf("es", "en", "fr", "de", "it", "pt", "ru", "zh", "ja", "ko", "ar")
    }
}
