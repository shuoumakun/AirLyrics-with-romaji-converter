package com.andsi.airlyrics.core.model

data class LyricsSettings(
    val lyricsSearchSources: List<LyricsSearchSource>,
    val autoSearchOnline: Boolean,
    val autoSaveLocal: Boolean,
    val contentDisplayMode: LyricsContentDisplayMode = LyricsContentDisplayMode.default,
    val scriptPreference: LyricsScriptPreference = LyricsScriptPreference.default,
    val lineDisplayMode: LyricsLineDisplayMode = LyricsLineDisplayMode.default,
    val switchAnimationMode: LyricsSwitchAnimationMode = LyricsSwitchAnimationMode.default,
    val wordByWordLyricsEnabled: Boolean = false,
    val wordByWordAnimationMode: WordByWordAnimationMode = WordByWordAnimationMode.CLASSIC
)

internal data class LyricsInterludeSettings(
    val enabled: Boolean = false,
    val minimumIntervalSeconds: Int = DEFAULT_INTERVAL_SECONDS
) {
    companion object {
        const val DEFAULT_INTERVAL_SECONDS = 9
        const val MIN_INTERVAL_SECONDS = 5
    }
}

enum class LyricsSearchSource(val key: String, val supportsWordTiming: Boolean = false) {
    LOCAL_ONLY("local_only"),
    NETEASE("netease"),
    MUSIXMATCH("musixmatch"),
    LRCLIB("lrclib"),
    SPICY("spicy", supportsWordTiming = true),
    APPLE("apple", supportsWordTiming = true);

    companion object {
        val onlineSources: List<LyricsSearchSource> = listOf(NETEASE, MUSIXMATCH, LRCLIB, SPICY, APPLE)

        fun fromKeyOrNull(key: String?): LyricsSearchSource? {
            return entries.firstOrNull { it.key == key }
        }
    }
}

enum class LyricsContentDisplayMode(val key: String) {
    ORIGINAL_WITH_TRANSLATION("original_with_translation"),
    ORIGINAL_ONLY("original_only"),
    TRANSLATION_ONLY("translation_only");

    companion object {
        val default: LyricsContentDisplayMode = ORIGINAL_WITH_TRANSLATION

        fun fromKey(key: String?): LyricsContentDisplayMode {
            return entries.firstOrNull { it.key == key } ?: default
        }
    }
}

enum class LyricsScriptPreference(val key: String) {
    SIMPLIFIED("simplified"),
    TRADITIONAL("traditional"),
    ROMAJI("romaji"),
    KATAKANA("katakana"),
    NONE("none");

    companion object {
        val default: LyricsScriptPreference = NONE

        fun fromKey(key: String?): LyricsScriptPreference {
            return entries.firstOrNull { it.key == key } ?: default
        }
    }
}

enum class LyricsLineDisplayMode(val key: String) {
    CURRENT_ONLY("current_only"),
    PREVIOUS_AND_CURRENT("previous_and_current"),
    CURRENT_AND_NEXT("current_and_next"),
    PREVIOUS_CURRENT_NEXT("previous_current_next");

    companion object {
        val default: LyricsLineDisplayMode = CURRENT_ONLY

        fun fromKey(key: String?): LyricsLineDisplayMode {
            return entries.firstOrNull { it.key == key } ?: default
        }
    }
}

enum class LyricsSwitchAnimationMode(val key: String) {
    NONE("none"),
    FADE("fade"),
    SPICY("spicy");

    companion object {
        val default: LyricsSwitchAnimationMode = FADE

        fun fromKey(key: String?): LyricsSwitchAnimationMode {
            return entries.firstOrNull { it.key == key } ?: default
        }
    }
}

enum class WordByWordAnimationMode(val key: String) {
    CLASSIC("classic"), SPICY("spicy");
    companion object {
        fun fromKey(key: String?): WordByWordAnimationMode = entries.firstOrNull { it.key == key } ?: CLASSIC
    }
}
