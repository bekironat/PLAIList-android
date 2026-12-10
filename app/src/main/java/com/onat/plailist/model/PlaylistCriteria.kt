package com.onat.plailist.model

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

@Serializable
enum class PlaylistMood(val label: String) {
    EUPHORIC("Euphoric"),
    CHILL("Chill"),
    ENERGETIC("Energetic"),
    MELANCHOLIC("Melancholic"),
    FOCUS("Focus"),
    ROMANTIC("Romantic"),
    DARK("Dark"),
    NOSTALGIC("Nostalgic"),
    WORKOUT("Workout"),
    FEEL_GOOD("Feel-Good");
}

@Serializable
enum class PlaylistGenre(val label: String, val subgenres: List<String>) {
    POP(
        "Pop",
        listOf("Synth-Pop", "Dance-Pop", "Electropop", "Hyperpop", "Disco Pop", "Acoustic Pop")
    ),
    ROCK(
        "Rock",
        listOf("Classic Rock", "Alt-Rock", "Post-Punk", "Garage Rock", "Prog Rock", "Hard Rock")
    ),
    ELECTRONIC(
        "Electronic",
        listOf("Synthwave", "French House", "Melodic Techno", "Drum & Bass", "Chillwave", "Ambient")
    ),
    HIP_HOP(
        "Hip-Hop",
        listOf("Boom Bap", "Melodic Trap", "Jazz Rap", "Conscious Hip-Hop", "UK Drill", "Cloud Rap")
    ),
    RNB(
        "R&B",
        listOf("Neo-Soul", "Alternative R&B", "90s R&B", "Funk & Soul", "Quiet Storm", "Contemporary R&B")
    ),
    INDIE(
        "Indie",
        listOf("Dream Pop", "Shoegaze", "Indie Folk", "Bedroom Pop", "Indie Rock", "Lo-Fi Indie")
    ),
    METAL(
        "Metal",
        listOf("Heavy Metal", "Thrash Metal", "Power Metal", "Progressive Metal", "Metalcore", "Symphonic Metal")
    ),
    JAZZ(
        "Jazz",
        listOf("Cool Jazz", "Nu-Jazz", "Bebop", "Smooth Jazz", "Jazz Fusion", "Bossa Nova")
    ),
    LATIN(
        "Latin",
        listOf("Reggaeton", "Latin Pop", "Salsa", "Bachata", "Latin Trap", "Bossa & Samba")
    ),
    KPOP(
        "K-Pop",
        listOf("K-Pop Idol Hits", "K-R&B", "K-Indie", "K-Hip-Hop", "City Pop Korea", "Girl Crush")
    ),
    CLASSICAL(
        "Classical",
        listOf("Neo-Classical", "Cinematic Score", "Solo Piano", "Chamber Strings", "Baroque", "Romantic Era")
    ),
    COUNTRY(
        "Country",
        listOf("Americana", "Outlaw Country", "Country Pop", "Bluegrass", "Folk Country", "Southern Rock")
    );
}

@Serializable
enum class TempoRange(
    val label: String,
    val bpmLabel: String,
    val defaultBpm: Float,
    val minBpm: Float,
    val maxBpm: Float
) {
    DOWNTEMPO("Downtempo", "60-90", 78f, 60f, 90f),
    MID_TEMPO("Mid-Tempo", "90-115", 104f, 90f, 115f),
    UPBEAT("Upbeat", "115-135", 122f, 115f, 135f),
    HIGH_OCTANE("Octane", "135+", 145f, 135f, 175f);

    companion object {
        fun fromBpm(bpm: Float): TempoRange = when {
            bpm < 90f -> DOWNTEMPO
            bpm < 115f -> MID_TEMPO
            bpm < 135f -> UPBEAT
            else -> HIGH_OCTANE
        }
    }
}

@Serializable
enum class RhythmStyle(val label: String) {
    FOUR_ON_THE_FLOOR("Four-on-the-Floor"),
    SYNCOPATED_FUNKY("Syncopated Funky"),
    ACOUSTIC_ORGANIC("Acoustic"),
    DRIVING_PULSE("Driving Pulse"),
    BREAKBEAT("Breakbeat"),
    LO_FI("Lo-Fi"),
    POLYRHYTHMIC("Polyrhythmic");
}

@Serializable
enum class LyricsTheme(val label: String) {
    LOVE("Love"),
    HEARTBREAK("Heartbreak"),
    HUSTLE("Hustle"),
    NIGHTLIFE("Nightlife"),
    STORYTELLING("Storytelling"),
    WANDERLUST("Wanderlust"),
    EMPOWERMENT("Empowerment"),
    INSTRUMENTAL("Instrumental / No Vocals");
}

@Serializable
enum class VarianceTier(val label: String, val description: String) {
    CHART_HITS(
        "Chart Hits & Favs",
        "Prioritize well-known chart hits, top streaming tracks, and crowd favorites."
    ),
    BALANCED(
        "Balanced",
        "Blend trending songs and recognizable hits with curated album gems and rising tracks."
    ),
    DEEP_CUTS(
        "Deep Cuts & Rare",
        "Maximize artist diversity, underground deep cuts, B-sides, and fresh discoveries."
    );
}

data class PlaylistPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val bpm: Int,
    val gradientColors: List<Color>,
    val criteria: PlaylistCriteria
) {
    companion object {
        val allPresets: List<PlaylistPreset> = listOf(
            PlaylistPreset(
                id = "late_night_drive",
                title = "Late Night Drive",
                subtitle = "Synthwave · Electro Noir",
                bpm = 122,
                gradientColors = listOf(Color(0xFF2E1459), Color(0xFF590F38)),
                criteria = PlaylistCriteria(
                    moods = setOf(PlaylistMood.EUPHORIC, PlaylistMood.CHILL),
                    genres = setOf(PlaylistGenre.ELECTRONIC, PlaylistGenre.INDIE),
                    subgenres = setOf("Synthwave", "Dream Pop"),
                    tempoRange = TempoRange.UPBEAT,
                    targetBpm = 122f,
                    rhythm = RhythmStyle.FOUR_ON_THE_FLOOR,
                    lyricsTheme = LyricsTheme.NIGHTLIFE,
                    variance = 0.50f
                )
            ),
            PlaylistPreset(
                id = "cardio_rush",
                title = "Cardio Rush",
                subtitle = "EDM · Peak Bass · Power",
                bpm = 142,
                gradientColors = listOf(Color(0xFF8C1426), Color(0xFF380D1A)),
                criteria = PlaylistCriteria(
                    moods = setOf(PlaylistMood.ENERGETIC, PlaylistMood.WORKOUT),
                    genres = setOf(PlaylistGenre.ELECTRONIC, PlaylistGenre.HIP_HOP),
                    subgenres = setOf("Drum & Bass", "Melodic Techno", "Melodic Trap"),
                    tempoRange = TempoRange.HIGH_OCTANE,
                    targetBpm = 142f,
                    rhythm = RhythmStyle.DRIVING_PULSE,
                    lyricsTheme = LyricsTheme.HUSTLE,
                    variance = 0.30f
                )
            ),
            PlaylistPreset(
                id = "sunday_espresso",
                title = "Sunday Espresso",
                subtitle = "Neo-Soul · Acoustic Warmth",
                bpm = 84,
                gradientColors = listOf(Color(0xFF61381A), Color(0xFF291A14)),
                criteria = PlaylistCriteria(
                    moods = setOf(PlaylistMood.CHILL, PlaylistMood.FEEL_GOOD),
                    genres = setOf(PlaylistGenre.RNB, PlaylistGenre.JAZZ),
                    subgenres = setOf("Neo-Soul", "Bossa Nova", "Smooth Jazz"),
                    tempoRange = TempoRange.DOWNTEMPO,
                    targetBpm = 84f,
                    rhythm = RhythmStyle.LO_FI,
                    lyricsTheme = LyricsTheme.LOVE,
                    variance = 0.55f
                )
            ),
            PlaylistPreset(
                id = "golden_hour_indie",
                title = "Golden Hour Indie",
                subtitle = "Dream Pop · Sunset Road",
                bpm = 108,
                gradientColors = listOf(Color(0xFF7A332E), Color(0xFF331A42)),
                criteria = PlaylistCriteria(
                    moods = setOf(PlaylistMood.NOSTALGIC, PlaylistMood.FEEL_GOOD),
                    genres = setOf(PlaylistGenre.INDIE, PlaylistGenre.ROCK),
                    subgenres = setOf("Dream Pop", "Indie Rock", "Bedroom Pop"),
                    tempoRange = TempoRange.MID_TEMPO,
                    targetBpm = 108f,
                    rhythm = RhythmStyle.ACOUSTIC_ORGANIC,
                    lyricsTheme = LyricsTheme.WANDERLUST,
                    variance = 0.60f
                )
            ),
            PlaylistPreset(
                id = "deep_focus_flow",
                title = "Neural Deep Focus",
                subtitle = "Ambient · Neo-Classical",
                bpm = 76,
                gradientColors = listOf(Color(0xFF143D52), Color(0xFF141F38)),
                criteria = PlaylistCriteria(
                    moods = setOf(PlaylistMood.FOCUS, PlaylistMood.CHILL),
                    genres = setOf(PlaylistGenre.ELECTRONIC, PlaylistGenre.CLASSICAL),
                    subgenres = setOf("Ambient", "Neo-Classical", "Chillwave"),
                    tempoRange = TempoRange.DOWNTEMPO,
                    targetBpm = 76f,
                    rhythm = RhythmStyle.LO_FI,
                    lyricsTheme = LyricsTheme.INSTRUMENTAL,
                    variance = 0.75f
                )
            )
        )
    }
}

@Serializable
data class PlaylistCriteria(
    val moods: Set<PlaylistMood> = setOf(PlaylistMood.EUPHORIC, PlaylistMood.CHILL),
    val genres: Set<PlaylistGenre> = setOf(PlaylistGenre.ELECTRONIC, PlaylistGenre.INDIE),
    val subgenres: Set<String> = setOf("Synthwave", "Dream Pop"),
    val tempoRange: TempoRange = TempoRange.UPBEAT,
    val targetBpm: Float = 122f,
    val rhythm: RhythmStyle = RhythmStyle.FOUR_ON_THE_FLOOR,
    val lyricsTheme: LyricsTheme = LyricsTheme.NIGHTLIFE,
    val variance: Float = 0.50f
) {
    val varianceTier: VarianceTier
        get() = when {
            variance < 0.34f -> VarianceTier.CHART_HITS
            variance < 0.67f -> VarianceTier.BALANCED
            else -> VarianceTier.DEEP_CUTS
        }

    val availableSubgenres: List<String>
        get() {
            val orderedGenres = PlaylistGenre.entries.filter { genres.contains(it) }
            val targetGenres = orderedGenres.ifEmpty { listOf(PlaylistGenre.POP) }
            val seen = mutableSetOf<String>()
            val result = mutableListOf<String>()
            for (genre in targetGenres) {
                for (sub in genre.subgenres) {
                    if (seen.add(sub)) {
                        result.add(sub)
                    }
                }
            }
            return result
        }

    fun toggleMood(mood: PlaylistMood): PlaylistCriteria {
        val nextMoods = moods.toMutableSet()
        if (nextMoods.contains(mood)) {
            if (nextMoods.size > 1) {
                nextMoods.remove(mood)
            }
        } else {
            nextMoods.add(mood)
        }
        return copy(moods = nextMoods)
    }

    fun toggleGenre(genre: PlaylistGenre): PlaylistCriteria {
        val nextGenres = genres.toMutableSet()
        var nextSubgenres = subgenres.toMutableSet()
        if (nextGenres.contains(genre)) {
            if (nextGenres.size > 1) {
                nextGenres.remove(genre)
                val updated = copy(genres = nextGenres)
                val validSubs = updated.availableSubgenres.toSet()
                nextSubgenres = nextSubgenres.intersect(validSubs).toMutableSet()
            }
        } else {
            nextGenres.add(genre)
            if (nextSubgenres.isEmpty()) {
                genre.subgenres.firstOrNull()?.let { nextSubgenres.add(it) }
            }
        }
        return copy(genres = nextGenres, subgenres = nextSubgenres)
    }

    fun toggleSubgenre(subgenre: String): PlaylistCriteria {
        val nextSubs = subgenres.toMutableSet()
        if (nextSubs.contains(subgenre)) {
            nextSubs.remove(subgenre)
        } else {
            nextSubs.add(subgenre)
        }
        return copy(subgenres = nextSubs)
    }

    fun selectTempoRange(range: TempoRange): PlaylistCriteria {
        return copy(tempoRange = range, targetBpm = range.defaultBpm)
    }
}

object PlaylistPromptBuilder {
    fun buildSummaryLine(criteria: PlaylistCriteria): String {
        val genreText = PlaylistGenre.entries
            .filter { criteria.genres.contains(it) }
            .joinToString(" & ") { it.label }
            .ifEmpty { "Pop" }
        val subText = criteria.subgenres.sorted().take(2).joinToString(", ")
        val tempoText = "${criteria.tempoRange.label} (${criteria.targetBpm.toInt()} BPM)"
        return listOfNotNull(
            genreText,
            subText.ifEmpty { null },
            tempoText,
            criteria.lyricsTheme.label,
            criteria.varianceTier.label
        ).joinToString(" · ")
    }

    fun buildBadges(criteria: PlaylistCriteria): List<String> {
        val badges = mutableListOf<String>()
        PlaylistMood.entries
            .filter { criteria.moods.contains(it) }
            .forEach { badges.add(it.label) }

        val genreStr = PlaylistGenre.entries
            .filter { criteria.genres.contains(it) }
            .joinToString(" / ") { it.label }
        val subStr = criteria.subgenres.sorted().take(2).joinToString(" · ")
        if (subStr.isNotEmpty()) {
            badges.add("$genreStr · $subStr")
        } else if (genreStr.isNotEmpty()) {
            badges.add(genreStr)
        }
        badges.add("${criteria.targetBpm.toInt()} BPM ${criteria.tempoRange.label}")
        badges.add(criteria.rhythm.label)
        badges.add(criteria.lyricsTheme.label)
        badges.add(criteria.varianceTier.label)
        return badges
    }

    fun buildPrompt(criteria: PlaylistCriteria, trendingSeeds: List<String> = emptyList()): String {
        val moodList = PlaylistMood.entries
            .filter { criteria.moods.contains(it) }
            .joinToString(", ") { it.label }
            .ifEmpty { "Energetic" }
        val genreList = PlaylistGenre.entries
            .filter { criteria.genres.contains(it) }
            .joinToString(", ") { it.label }
            .ifEmpty { "Pop" }
        val subgenreList = criteria.subgenres.sorted().joinToString(", ").ifEmpty { "Contemporary" }
        val variancePercent = (criteria.variance * 100).toInt()

        val basePrompt = """
            Curate a 15-song playlist tailored to these exact DJ Studio parameters:
            - Mood & Atmosphere: $moodList
            - Primary Genres: $genreList
            - Subgenres: $subgenreList
            - Tempo: ${criteria.tempoRange.label} (${criteria.tempoRange.bpmLabel} BPM, target ~${criteria.targetBpm.toInt()} BPM)
            - Rhythm & Groove: ${criteria.rhythm.label}
            - Lyrical Theme: ${criteria.lyricsTheme.label}
            - Discovery Variance ($variancePercent%): ${criteria.varianceTier.label} — ${criteria.varianceTier.description}
        """.trimIndent()

        return if (trendingSeeds.isNotEmpty()) {
            val formattedSeeds = trendingSeeds.take(12).joinToString("; ")
            "$basePrompt\n- Live Trending & Chart Reference Candidates (include relevant songs that fit the vibe/genre): $formattedSeeds"
        } else {
            basePrompt
        }
    }
}
