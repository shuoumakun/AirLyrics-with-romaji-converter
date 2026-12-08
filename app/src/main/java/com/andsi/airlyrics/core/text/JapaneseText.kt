package com.andsi.airlyrics.core.text

import android.icu.text.Transliterator
import android.os.Build
import java.util.Locale

object JapaneseText {

    private val toRomajiTransliterator: Transliterator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { Transliterator.getInstance("Any-Latin; Latin-ASCII") }.getOrNull()
        } else {
            null
        }
    }

    private val toKatakanaTransliterator: Transliterator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching { Transliterator.getInstance("Any-Katakana") }.getOrNull()
        } else {
            null
        }
    }

    fun containsJapanese(text: String): Boolean = text.any { ch ->
        val code = ch.code
        code in 0x3040..0x309F || // Hiragana
            code in 0x30A0..0x30FF || // Katakana
            code in 0x31F0..0x31FF || // Katakana Phonetic Extensions
            code in 0x4E00..0x9FFF || // CJK Unified Ideographs (Kanji)
            code in 0x3400..0x4DBF    // CJK Extension A
    }

    fun toRomaji(text: String): String {
        if (text.isBlank() || !containsJapanese(text)) return text
        val converted = toRomajiTransliterator?.transliterate(text) ?: kanaToRomajiFallback(text)
        return converted
            .replace(Regex("\\s+"), " ")
            .trim()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
    }

    fun toKatakana(text: String): String {
        if (text.isBlank() || !containsJapanese(text)) return text
        return toKatakanaTransliterator?.transliterate(text)?.trim() ?: hiraganaToKatakanaFallback(text)
    }

    private fun hiraganaToKatakanaFallback(text: String): String = buildString(text.length) {
        for (ch in text) {
            if (ch.code in 0x3041..0x3096) {
                append((ch.code + 0x60).toChar())
            } else {
                append(ch)
            }
        }
    }

    private fun kanaToRomajiFallback(text: String): String {
        val katakana = hiraganaToKatakanaFallback(text)
        val out = StringBuilder()
        var i = 0
        while (i < katakana.length) {
            val two = if (i + 1 < katakana.length) katakana.substring(i, i + 2) else ""
            val digraph = KANA_DIGRAPHS[two]
            if (digraph != null) {
                out.append(digraph)
                i += 2
                continue
            }
            val ch = katakana[i]
            if (ch == 'ッ' && i + 1 < katakana.length) {
                val nextSingle = KANA_SINGLE[katakana[i + 1]]
                if (!nextSingle.isNullOrEmpty() && nextSingle[0] in 'a'..'z') {
                    out.append(nextSingle[0])
                }
                i++
                continue
            }
            out.append(KANA_SINGLE[ch] ?: ch)
            i++
        }
        return out.toString()
    }

    private val KANA_DIGRAPHS = mapOf(
        "キャ" to "kya", "キュ" to "kyu", "キョ" to "kyo",
        "シャ" to "sha", "シュ" to "shu", "ショ" to "sho",
        "チャ" to "cha", "チュ" to "chu", "チョ" to "cho",
        "ニャ" to "nya", "ニュ" to "nyu", "ニョ" to "nyo",
        "ヒャ" to "hya", "ヒュ" to "hyu", "ヒョ" to "hyo",
        "ミャ" to "mya", "ミュ" to "myu", "ミョ" to "myo",
        "リャ" to "rya", "リュ" to "ryu", "リョ" to "ryo",
        "ギャ" to "gya", "ギュ" to "gyu", "ギョ" to "gyo",
        "ジャ" to "ja",  "ジュ" to "ju",  "ジョ" to "jo",
        "ビャ" to "bya", "ビュ" to "byu", "ビョ" to "byo",
        "ピャ" to "pya", "ピュ" to "pyu", "ピョ" to "pyo"
    )

    private val KANA_SINGLE = mapOf(
        'ア' to "a", 'イ' to "i", 'ウ' to "u", 'エ' to "e", 'オ' to "o",
        'カ' to "ka", 'キ' to "ki", 'ク' to "ku", 'ケ' to "ke", 'コ' to "ko",
        'サ' to "sa", 'シ' to "shi", 'ス' to "su", 'セ' to "se", 'ソ' to "so",
        'タ' to "ta", 'チ' to "chi", 'ツ' to "tsu", 'テ' to "te", 'ト' to "to",
        'ナ' to "na", 'ニ' to "ni", 'ヌ' to "nu", 'ネ' to "ne", 'ノ' to "no",
        'ハ' to "ha", 'ヒ' to "hi", 'フ' to "fu", 'ヘ' to "he", 'ホ' to "ho",
        'マ' to "ma", 'ミ' to "mi", 'ム' to "mu", 'メ' to "me", 'モ' to "mo",
        'ヤ' to "ya", 'ユ' to "yu", 'ヨ' to "yo",
        'ラ' to "ra", 'リ' to "ri", 'ル' to "ru", 'レ' to "re", 'ロ' to "ro",
        'ワ' to "wa", 'ヲ' to "wo", 'ン' to "n",
        'ガ' to "ga", 'ギ' to "gi", 'グ' to "gu", 'ゲ' to "ge", 'ゴ' to "go",
        'ザ' to "za", 'ジ' to "ji", 'ズ' to "zu", 'ゼ' to "ze", 'ゾ' to "zo",
        'ダ' to "da", 'ヂ' to "ji", 'ヅ' to "zu", 'デ' to "de", 'ド' to "do",
        'バ' to "ba", 'ビ' to "bi", 'ブ' to "bu", 'ベ' to "be", 'ボ' to "bo",
        'パ' to "pa", 'ピ' to "pi", 'プ' to "pu", 'ペ' to "pe", 'ポ' to "po",
        'ァ' to "a", 'ィ' to "i", 'ゥ' to "u", 'ェ' to "e", 'ォ' to "o",
        'ー' to "-", '　' to " "
    )
}
