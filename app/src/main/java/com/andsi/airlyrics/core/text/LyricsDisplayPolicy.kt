package com.andsi.airlyrics.core.text

import com.andsi.airlyrics.core.model.LyricsContentDisplayMode
import com.andsi.airlyrics.core.model.LyricsScriptPreference

object LyricsDisplayPolicy {

    data class Rendered(val primary: String, val secondary: String? = null) {
        fun isBlank(): Boolean = primary.isBlank() && secondary.isNullOrBlank()
    }

    fun render(
        contentMode: LyricsContentDisplayMode,
        original: String,
        translation: String?,
        scriptPreference: LyricsScriptPreference = LyricsScriptPreference.default
    ): Rendered {
        val text = original.trim()
        val translated = translation.orEmpty().trim()
        return when (contentMode) {
            LyricsContentDisplayMode.ORIGINAL_WITH_TRANSLATION ->
                renderOriginalWithTranslation(text, translated, scriptPreference)

            LyricsContentDisplayMode.ORIGINAL_ONLY -> when (scriptPreference) {
                LyricsScriptPreference.ROMAJI -> Rendered(JapaneseText.toRomaji(text))
                LyricsScriptPreference.KATAKANA -> Rendered(JapaneseText.toKatakana(text))
                else -> Rendered(text)
            }

            LyricsContentDisplayMode.TRANSLATION_ONLY -> when (scriptPreference) {
                LyricsScriptPreference.ROMAJI ->
                    Rendered(translated.ifBlank { JapaneseText.toRomaji(text) })
                LyricsScriptPreference.KATAKANA ->
                    Rendered(translated.ifBlank { JapaneseText.toKatakana(text) })
                else -> Rendered(translated)
            }
        }
    }

    private fun renderOriginalWithTranslation(
        original: String,
        translation: String,
        preference: LyricsScriptPreference
    ): Rendered {
        when (preference) {
            LyricsScriptPreference.ROMAJI -> {
                if (original.isBlank()) return Rendered(translation)
                val romaji = JapaneseText.toRomaji(original)
                val secondaryLine = when {
                    romaji != original && translation.isNotBlank() && translation != original ->
                        "$romaji\n$translation"
                    romaji != original -> romaji
                    translation.isNotBlank() -> translation
                    else -> null
                }
                return Rendered(original, secondaryLine)
            }
            LyricsScriptPreference.KATAKANA -> {
                if (original.isBlank()) return Rendered(translation)
                val katakana = JapaneseText.toKatakana(original)
                val secondaryLine = when {
                    katakana != original && translation.isNotBlank() && translation != original ->
                        "$katakana\n$translation"
                    katakana != original -> katakana
                    translation.isNotBlank() -> translation
                    else -> null
                }
                return Rendered(original, secondaryLine)
            }
            else -> Unit
        }

        if (translation.isBlank()) return Rendered(original)
        if (original.isBlank()) return Rendered(translation)
        return when (preference) {
            LyricsScriptPreference.NONE -> Rendered(original, translation)
            LyricsScriptPreference.SIMPLIFIED, LyricsScriptPreference.TRADITIONAL -> {
                if (!ChineseText.isScriptConversion(original, translation)) {
                    Rendered(original, translation)
                } else {
                    Rendered(if (preference == LyricsScriptPreference.SIMPLIFIED) {
                        simplifiedCopy(original, translation)
                    } else {
                        traditionalCopy(original, translation)
                    })
                }
            }
            else -> Rendered(original, translation)
        }
    }

    private fun simplifiedCopy(original: String, translation: String): String = when {
        !ChineseText.containsTraditional(translation) -> translation
        !ChineseText.containsTraditional(original) -> original
        ChineseText.traditionalCharacterCount(translation) <
            ChineseText.traditionalCharacterCount(original) -> translation
        else -> original
    }

    private fun traditionalCopy(original: String, translation: String): String = when {
        ChineseText.containsTraditional(original) -> original
        ChineseText.containsTraditional(translation) -> translation
        else -> original
    }
}
