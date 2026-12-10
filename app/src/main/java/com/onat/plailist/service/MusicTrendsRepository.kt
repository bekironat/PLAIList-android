package com.onat.plailist.service

import com.onat.plailist.model.PlaylistCriteria
import com.onat.plailist.model.PlaylistGenre
import com.onat.plailist.model.PlaylistItem
import com.onat.plailist.model.PlaylistMood
import com.onat.plailist.model.VarianceTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Fetches live internet music charts & trends using standard public REST endpoints
 * (Apple Music Public RSS, iTunes Search API, and YouTube Trending Music) —
 * zero deprecated Apple Music Android SDK dependencies required.
 */
object MusicTrendsRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Serializable
    private data class AppleRssRoot(
        val feed: AppleRssFeed = AppleRssFeed()
    )

    @Serializable
    private data class AppleRssFeed(
        val results: List<AppleRssSong> = emptyList()
    )

    @Serializable
    private data class AppleRssSong(
        val artistName: String = "",
        val name: String = "",
        val artworkUrl100: String? = null
    )

    @Serializable
    private data class ITunesSearchResponse(
        val results: List<ITunesTrack> = emptyList()
    )

    @Serializable
    private data class ITunesTrack(
        val artistName: String? = null,
        val trackName: String? = null,
        val collectionName: String? = null,
        val primaryGenreName: String? = null,
        val releaseDate: String? = null,
        val artworkUrl100: String? = null
    )

    /**
     * Fetches Apple Music public RSS Top Songs chart (standard HTTPS JSON, zero SDK/auth required).
     */
    suspend fun fetchAppleMusicRssTopSongs(
        countryCode: String = "us",
        limit: Int = 20
    ): List<PlaylistItem> = withContext(Dispatchers.IO) {
        val safeLimit = limit.coerceIn(5, 50)
        val urlString =
            "https://rss.applemarketingtools.com/api/v2/$countryCode/music/most-played/$safeLimit/songs.json"

        try {
            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (connection.responseCode !in 200..299) {
                connection.disconnect()
                return@withContext emptyList()
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()

            val decoded = json.decodeFromString<AppleRssRoot>(body)
            decoded.feed.results.mapNotNull { item ->
                if (item.artistName.isBlank() || item.name.isBlank()) return@mapNotNull null
                PlaylistItem(
                    artist = item.artistName,
                    song = item.name,
                    album = "Top Songs Chart",
                    badge = "Top Chart",
                    artworkUrl = item.artworkUrl100?.replace("100x100bb", "400x400bb")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Queries public iTunes Search REST API for genre, subgenre, or mood tracks and new releases.
     */
    suspend fun fetchITunesGenreTracks(
        query: String,
        limit: Int = 20
    ): List<PlaylistItem> = withContext(Dispatchers.IO) {
        val safeLimit = limit.coerceIn(5, 50)
        val encoded = URLEncoder.encode(query, Charsets.UTF_8.name())
        val urlString =
            "https://itunes.apple.com/search?term=$encoded&media=music&entity=song&limit=$safeLimit"

        try {
            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
            }
            if (connection.responseCode !in 200..299) {
                connection.disconnect()
                return@withContext emptyList()
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()

            val decoded = json.decodeFromString<ITunesSearchResponse>(body)
            decoded.results.mapNotNull { track ->
                val artist = track.artistName?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val song = track.trackName?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val releaseDate = track.releaseDate.orEmpty()
                val isRecent = releaseDate.startsWith("2025") || releaseDate.startsWith("2026")
                PlaylistItem(
                    artist = artist,
                    song = song,
                    album = track.collectionName,
                    badge = if (isRecent) "New Release" else "Trending",
                    artworkUrl = track.artworkUrl100?.replace("100x100bb", "400x400bb")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Combines Apple Music RSS, iTunes genre/subgenre search, and YouTube Trending Music concurrently.
     */
    suspend fun fetchCombinedTrends(
        criteria: PlaylistCriteria,
        limit: Int = 20
    ): List<PlaylistItem> = coroutineScope {
        val primaryGenre = PlaylistGenre.entries.firstOrNull { criteria.genres.contains(it) }
            ?: PlaylistGenre.POP
        val subgenreTerm = criteria.subgenres.sorted().firstOrNull() ?: primaryGenre.label
        val moodTerm = PlaylistMood.entries.firstOrNull { criteria.moods.contains(it) }?.label.orEmpty()
        val searchQuery = "$subgenreTerm ${primaryGenre.label} $moodTerm".trim()

        val itunesSubgenreDeferred = async { fetchITunesGenreTracks(query = searchQuery, limit = 15) }
        val itunesGenreDeferred = async { fetchITunesGenreTracks(query = primaryGenre.label, limit = 12) }
        val rssTopDeferred = async { fetchAppleMusicRssTopSongs(limit = 12) }
        val youtubeTrendingDeferred = async {
            YouTubeRepository.fetchTrendingMusic(genre = primaryGenre.label, maxResults = 8)
        }

        val subTracks = itunesSubgenreDeferred.await()
        val genreTracks = itunesGenreDeferred.await()
        val rssTracks = rssTopDeferred.await()
        val ytTracks = youtubeTrendingDeferred.await()

        val combined = mutableListOf<PlaylistItem>()
        when (criteria.varianceTier) {
            VarianceTier.CHART_HITS -> {
                combined.addAll(rssTracks)
                combined.addAll(ytTracks)
                combined.addAll(genreTracks)
                combined.addAll(subTracks)
            }
            VarianceTier.BALANCED -> {
                combined.addAll(subTracks)
                combined.addAll(genreTracks)
                combined.addAll(rssTracks.take(5))
                combined.addAll(ytTracks.take(5))
            }
            VarianceTier.DEEP_CUTS -> {
                combined.addAll(subTracks)
                combined.addAll(genreTracks)
                combined.addAll(ytTracks.take(3))
            }
        }

        if (combined.size < 15) {
            combined.addAll(curatedFallbackSeeds(primaryGenre))
        }

        val seen = mutableSetOf<String>()
        val unique = mutableListOf<PlaylistItem>()
        for (item in combined) {
            if (seen.add(item.id)) {
                unique.add(item)
                if (unique.size >= limit) break
            }
        }
        unique
    }

    fun curatedFallbackSeeds(genre: PlaylistGenre): List<PlaylistItem> = when (genre) {
        PlaylistGenre.ELECTRONIC -> listOf(
            PlaylistItem("M83", "Midnight City", "Hurry Up, We're Dreaming", "Top Chart"),
            PlaylistItem("Kavinsky", "Nightcall", "OutRun", "Trending"),
            PlaylistItem("The Midnight", "Sunset", "Endless Summer", "AI Pick"),
            PlaylistItem("RÜFÜS DU SOL", "Innerbloom", "Bloom", "Deep Cut"),
            PlaylistItem("Fred again..", "Delilah (pull me out of this)", "Actual Life 3", "Trending"),
            PlaylistItem("Disclosure", "Latch", "Settle", "Top Chart"),
            PlaylistItem("Daft Punk", "Instant Crush", "Random Access Memories", "AI Pick"),
            PlaylistItem("ODESZA", "The Last Goodbye", "The Last Goodbye", "New Release"),
            PlaylistItem("Bicep", "Glue", "Bicep", "Deep Cut"),
            PlaylistItem("Justice", "Neverender", "Hyperdrama", "New Release"),
            PlaylistItem("Peggy Gou", "(It Goes Like) Nanana", "I Hear You", "Trending"),
            PlaylistItem("Lane 8", "Road", "Brightest Lights", "Deep Cut"),
            PlaylistItem("Empire of the Sun", "Walking On A Dream", "Walking On A Dream", "Top Chart"),
            PlaylistItem("gesaffelstein", "Pursuit", "Aleph", "Deep Cut"),
            PlaylistItem("Bonobo", "Rosewood", "Fragments", "AI Pick")
        )
        PlaylistGenre.INDIE -> listOf(
            PlaylistItem("Tame Impala", "The Less I Know The Better", "Currents", "Top Chart"),
            PlaylistItem("Beach House", "Space Song", "Depression Cherry", "Trending"),
            PlaylistItem("Alvvays", "Archie, Marry Me", "Alvvays", "AI Pick"),
            PlaylistItem("Fontaines D.C.", "Starburster", "Romance", "New Release"),
            PlaylistItem("Phoebe Bridgers", "Kyoto", "Punisher", "AI Pick"),
            PlaylistItem("The 1975", "About You", "Being Funny in a Foreign Language", "Trending"),
            PlaylistItem("Men I Trust", "Show Me How", "Show Me How", "Deep Cut"),
            PlaylistItem("Slowdive", "kisses", "everything is alive", "New Release"),
            PlaylistItem("Japanese Breakfast", "Be Sweet", "Jubilee", "AI Pick"),
            PlaylistItem("Clairo", "Sexy to Someone", "Charm", "New Release"),
            PlaylistItem("Cigarettes After Sex", "Apocalypse", "Cigarettes After Sex", "Top Chart"),
            PlaylistItem("Cannons", "Fire for You", "Shadows", "Trending"),
            PlaylistItem("Boygenius", "Not Strong Enough", "the record", "Top Chart"),
            PlaylistItem("Dayglow", "Can I Call You Tonight?", "Fuzzybrain", "AI Pick"),
            PlaylistItem("Wallows", "Are You Bored Yet?", "Nothing Happens", "Trending")
        )
        PlaylistGenre.ROCK -> listOf(
            PlaylistItem("Fleetwood Mac", "The Chain", "Rumours", "Top Chart"),
            PlaylistItem("Arctic Monkeys", "Do I Wanna Know?", "AM", "Top Chart"),
            PlaylistItem("The Killers", "Mr. Brightside", "Hot Fuss", "Top Chart"),
            PlaylistItem("Radiohead", "Weird Fishes/Arpeggi", "In Rainbows", "Deep Cut"),
            PlaylistItem("The Strokes", "The Adults Are Talking", "The New Abnormal", "Trending"),
            PlaylistItem("Queens of the Stone Age", "No One Knows", "Songs for the Deaf", "AI Pick"),
            PlaylistItem("Muse", "Starlight", "Black Holes and Revelations", "Top Chart"),
            PlaylistItem("Foo Fighters", "Everlong", "The Colour and the Shape", "Top Chart"),
            PlaylistItem("Turnstile", "MYSTERY", "GLOW ON", "Trending"),
            PlaylistItem("Sam Fender", "Seventeen Going Under", "Seventeen Going Under", "AI Pick"),
            PlaylistItem("Linkin Park", "The Emptiness Machine", "From Zero", "New Release"),
            PlaylistItem("Paramore", "This Is Why", "This Is Why", "Trending"),
            PlaylistItem("Deftones", "Change (In the House of Flies)", "White Pony", "AI Pick"),
            PlaylistItem("Interpol", "Evil", "Antics", "Deep Cut"),
            PlaylistItem("Royal Blood", "Figure It Out", "Royal Blood", "AI Pick")
        )
        PlaylistGenre.METAL -> listOf(
            PlaylistItem("Iron Maiden", "The Trooper", "Piece of Mind", "Top Chart"),
            PlaylistItem("Metallica", "Master of Puppets", "Master of Puppets", "Top Chart"),
            PlaylistItem("Gojira", "Stranded", "Magma", "AI Pick"),
            PlaylistItem("Spiritbox", "Circle With Me", "Eternal Blue", "Trending"),
            PlaylistItem("Sleep Token", "The Summoning", "Take Me Back To Eden", "Trending"),
            PlaylistItem("Judas Priest", "Painkiller", "Painkiller", "Top Chart"),
            PlaylistItem("Megadeth", "Tornado of Souls", "Rust in Peace", "AI Pick"),
            PlaylistItem("Ghost", "Square Hammer", "Popestar", "Trending"),
            PlaylistItem("Bring Me The Horizon", "Kool-Aid", "POST HUMAN: NeX GEn", "New Release"),
            PlaylistItem("Mastodon", "Teardrinker", "Hushed and Grim", "Deep Cut"),
            PlaylistItem("Architects", "Animals", "For Those That Wish to Exist", "Trending"),
            PlaylistItem("Opeth", "Ghost of Perdition", "Ghost Reveries", "Deep Cut"),
            PlaylistItem("Trivium", "In the Court of the Dragon", "In the Court of the Dragon", "AI Pick"),
            PlaylistItem("Black Sabbath", "Heaven and Hell", "Heaven and Hell", "Top Chart"),
            PlaylistItem("Dio", "Holy Diver", "Holy Diver", "Top Chart")
        )
        else -> listOf(
            PlaylistItem("The Weeknd", "Blinding Lights", "After Hours", "Top Chart"),
            PlaylistItem("Dua Lipa", "Houdini", "Radical Optimism", "New Release"),
            PlaylistItem("Billie Eilish", "BIRDS OF A FEATHER", "HIT ME HARD AND SOFT", "Top Chart"),
            PlaylistItem("Sabrina Carpenter", "Espresso", "Short n' Sweet", "Top Chart"),
            PlaylistItem("Charli xcx", "360", "BRAT", "Trending"),
            PlaylistItem("Kendrick Lamar", "luther", "GNX", "New Release"),
            PlaylistItem("SZA", "Kill Bill", "SOS", "Top Chart"),
            PlaylistItem("Chappell Roan", "Good Luck, Babe!", "Good Luck, Babe!", "Trending"),
            PlaylistItem("Tyler, The Creator", "St. Chroma", "CHROMAKOPIA", "New Release"),
            PlaylistItem("Daft Punk", "Get Lucky", "Random Access Memories", "Top Chart"),
            PlaylistItem("Kaytranada", "10%", "BUBBA", "AI Pick"),
            PlaylistItem("Anderson .Paak", "Come Down", "Malibu", "AI Pick"),
            PlaylistItem("Khruangbin", "Time (You and I)", "Mordechai", "Deep Cut"),
            PlaylistItem("ROSALÍA", "DESPECHÁ", "MOTOMAMI +", "Trending"),
            PlaylistItem("Jungle", "Back On 74", "Volcano", "Trending")
        )
    }
}
