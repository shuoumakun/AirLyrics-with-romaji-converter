package com.andsi.airlyrics.core.text

import com.atilika.kuromoji.ipadic.Tokenizer
import java.util.Locale

object JapaneseText {

    private val tokenizer: Tokenizer by lazy {
        Tokenizer()
    }

    fun containsJapanese(text: String): Boolean = text.any { ch ->
        val code = ch.code
        code in 0x3040..0x309F || // Hiragana
            code in 0x30A0..0x30FF || // Katakana
            code in 0x31F0..0x31FF || // Katakana Phonetic Extensions
            code in 0x4E00..0x9FFF || // CJK Unified Ideographs (Kanji)
            code in 0x3400..0x4DBF    // CJK Extension A
    }

    fun toKatakana(text: String): String {
        if (text.isBlank() || !containsJapanese(text)) return text
        val tokens = tokenizer.tokenize(text)
        return tokens.joinToString(" ") { token ->
            val reading = token.reading
            when {
                !reading.isNullOrBlank() && reading != "*" -> reading
                else -> hiraganaToKatakana(token.surface)
            }
        }.replace(Regex("\\s+"), " ").trim()
    }

    fun toRomaji(text: String): String {
        if (text.isBlank() || !containsJapanese(text)) return text
        val tokens = tokenizer.tokenize(text)
        val words = tokens.mapNotNull { token ->
            val surface = token.surface
            if (surface.isBlank()) return@mapNotNull null
            val katakana = when {
                !token.reading.isNullOrBlank() && token.reading != "*" -> token.reading
                containsJapanese(surface) -> hiraganaToKatakana(surface)
                else -> return@mapNotNull surface
            }
            katakanaToRomaji(katakana)
        }
        return words
            .joinToString(" ")
            .replace(Regex("\\s+([,.!?])"), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
    }

    private fun hiraganaToKatakana(text: String): String = buildString(text.length) {
        for (ch in text) {
            if (ch.code in 0x3041..0x3096) {
                append((ch.code + 0x60).toChar())
            } else {
                append(ch)
            }
        }
    }

    private fun katakanaToRomaji(katakana: String): String {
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
                val nextTwo = if (i + 2 < katakana.length) katakana.substring(i + 1, i + 3) else ""
                val nextRomaji = KANA_DIGRAPHS[nextTwo] ?: KANA_SINGLE[katakana[i + 1]]
                if (!nextRomaji.isNullOrEmpty() && nextRomaji[0] in 'a'..'z') {
                    out.append(if (nextRomaji.startsWith("ch")) 't' else nextRomaji[0])
                }
                i++
                continue
            }
            if (ch == 'ー' && out.isNotEmpty()) {
                val prev = out.last()
                if (prev in "aeiou") {
                    out.append(prev)
                    i++
                    continue
                }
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
        "ピャ" to "pya", "ピュ" to "pyu", "ピョ" to "pyo",
        "ファ" to "fa",  "フィ" to "fi",  "フェ" to "fe",  "フォ" to "fo",
        "ティ" to "ti",  "ディ" to "di",  "デュ" to "dyu",
        "ウィ" to "wi",  "ウェ" to "we",  "ウォ" to "wo",
        "ヴァ" to "va",  "ヴィ" to "vi",  "ヴ" to "v",    "ヴェ" to "ve", "ヴォ" to "vo"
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
        'ャ' to "ya", 'ュ' to "yu", 'ョ' to "yo", 'ッ' to "",
        'ー' to "-", '　' to " ", '、' to ",", '。' to "."
    )
}
