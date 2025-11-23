package com.langx.app.data.service

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranslationService @Inject constructor() {
    
    private val translators = mutableMapOf<Pair<String, String>, com.google.mlkit.nl.translate.Translator>()
    private val languageIdentifier = LanguageIdentification.getClient()
    
    /**
     * Traduce texto detectando automáticamente el idioma de origen
     * @param text Texto a traducir
     * @param targetLanguage Idioma al que traducir (idioma nativo del receptor)
     * @return Texto traducido o texto original si no se pudo traducir
     */
    suspend fun translateTextAuto(
        text: String,
        targetLanguage: String
    ): Result<String> {
        return try {
            android.util.Log.d("TranslationService", "Auto-translate: '$text' to $targetLanguage")
            
            // 1. Detectar idioma del texto
            val detectedLanguageCode = detectLanguage(text)
            android.util.Log.d("TranslationService", "Detected language: $detectedLanguageCode")
            
            if (detectedLanguageCode == null) {
                // No se pudo detectar idioma, retornar texto original
                android.util.Log.d("TranslationService", "Could not detect language, returning original")
                return Result.success(text)
            }
            
            // 2. Mapear códigos de idioma
            val sourceLang = mapLanguageCode(detectedLanguageCode)
            val targetLang = mapLanguageCode(targetLanguage)
            
            android.util.Log.d("TranslationService", "Mapped: $sourceLang to $targetLang")
            
            // 3. Si el idioma detectado es el mismo que el objetivo, no traducir
            if (sourceLang == targetLang) {
                android.util.Log.d("TranslationService", "Same language, returning original")
                return Result.success(text)
            }
            
            // 4. Traducir
            val translator = getOrCreateTranslator(sourceLang, targetLang)
            
            android.util.Log.d("TranslationService", "Downloading model if needed...")
            val conditions = DownloadConditions.Builder().build()
            translator.downloadModelIfNeeded(conditions).await()
            
            android.util.Log.d("TranslationService", "Translating...")
            val translatedText = translator.translate(text).await()
            android.util.Log.d("TranslationService", "Translation successful: $translatedText")
            
            Result.success(translatedText)
        } catch (e: Exception) {
            android.util.Log.e("TranslationService", "Auto-translation error", e)
            // En caso de error, retornar texto original
            Result.success(text)
        }
    }
    
    /**
     * Detecta el idioma de un texto
     * @return Código de idioma (ej: "es", "en", "fr") o null si no se pudo detectar
     */
    private suspend fun detectLanguage(text: String): String? {
        return try {
            val languageCode = languageIdentifier.identifyLanguage(text).await()
            
            // ML Kit retorna "und" (undetermined) si no puede detectar
            if (languageCode == "und") {
                android.util.Log.d("TranslationService", "Language undetermined")
                null
            } else {
                android.util.Log.d("TranslationService", "Detected language code: $languageCode")
                languageCode
            }
        } catch (e: Exception) {
            android.util.Log.e("TranslationService", "Language detection error", e)
            null
        }
    }
    
    /**
     * Traduce texto con idiomas especificados (método original)
     */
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
            val conditions = DownloadConditions.Builder().build()
            
            translator.downloadModelIfNeeded(conditions).await()
            
            android.util.Log.d("TranslationService", "Model ready, translating...")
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
        languageIdentifier.close()
    }
    
    private fun mapLanguageCode(code: String): String {
        return when (code.lowercase()) {
            "es", "spa" -> TranslateLanguage.SPANISH
            "en", "eng" -> TranslateLanguage.ENGLISH
            "fr", "fra" -> TranslateLanguage.FRENCH
            "de", "deu" -> TranslateLanguage.GERMAN
            "it", "ita" -> TranslateLanguage.ITALIAN
            "pt", "por" -> TranslateLanguage.PORTUGUESE
            "ru", "rus" -> TranslateLanguage.RUSSIAN
            "zh", "zho" -> TranslateLanguage.CHINESE
            "ja", "jpn" -> TranslateLanguage.JAPANESE
            "ko", "kor" -> TranslateLanguage.KOREAN
            "ar", "ara" -> TranslateLanguage.ARABIC
            "hi", "hin" -> TranslateLanguage.HINDI
            "nl", "nld" -> TranslateLanguage.DUTCH
            "pl", "pol" -> TranslateLanguage.POLISH
            "tr", "tur" -> TranslateLanguage.TURKISH
            else -> TranslateLanguage.ENGLISH
        }
    }
    
    fun getSupportedLanguages(): List<String> {
        return listOf("es", "en", "fr", "de", "it", "pt", "ru", "zh", "ja", "ko", "ar")
    }
}
