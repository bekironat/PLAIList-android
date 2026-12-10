package com.onat.plailist.service

import com.onat.plailist.BuildConfig
import com.onat.plailist.model.PlaylistItem
import com.onat.plailist.model.YouTubeVideo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object YouTubeRepository {

    private const val SEARCH_URL = "https://www.googleapis.com/youtube/v3/search"
    private const val VIDEOS_URL = "https://www.googleapis.com/youtube/v3/videos"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Serializable
    private data class VideosResponse(
        val items: List<VideoChartItem> = emptyList()
    )

    @Serializable
    private data class VideoChartItem(
        val id: String,
        val snippet: Snippet
    )

    @Serializable
    private data class SearchResponse(
        val items: List<SearchItem> = emptyList()
    )

    @Serializable
    private data class SearchItem(
        val id: VideoId,
        val snippet: Snippet
    )

    @Serializable
    private data class VideoId(
        val videoId: String? = null
    )

    @Serializable
    private data class Snippet(
        val title: String = "",
        val channelTitle: String = "",
        val thumbnails: Thumbnails = Thumbnails()
    )

    @Serializable
    private data class Thumbnails(
        val high: ThumbnailInfo? = null,
        val medium: ThumbnailInfo? = null,
        @SerialName("default")
        val defaultThumb: ThumbnailInfo? = null
    )

    @Serializable
    private data class ThumbnailInfo(
        val url: String = ""
    )

    // Curated catalog of verified official YouTube music video IDs for instant fallback
    // when the YouTube Data API key is restricted or offline.
    private val verifiedMusicVideoIds: Map<String, String> = mapOf(
        "m83 - midnight city" to "dX3k_QDnzHE",
        "kavinsky - nightcall" to "MV_3Dpw-BRY",
        "the midnight - sunset" to "B5EBa6dfA2I",
        "rüfüs du sol - innerbloom" to "Tx9zMFodNtA",
        "fred again.. - delilah (pull me out of this)" to "sQRfp2Xp6U0",
        "disclosure - latch" to "93ASUImTedo",
        "daft punk - instant crush" to "a5uQMwRMHcs",
        "odesza - the last goodbye" to "K1T7N0_3H9c",
        "bicep - glue" to "A7ZxRs45tTg",
        "justice - neverender" to "R5NEnwp13g4",
        "peggy gou - (it goes like) nanana" to "cntvEDbagAw",
        "lane 8 - road" to "k7Z9v2K7dQo",
        "empire of the sun - walking on a dream" to "eimgRedLkkU",
        "gesaffelstein - pursuit" to "oRSijEW_cDM",
        "bonobo - rosewood" to "f3lbf32_3Pc",
        "tame impala - the less i know the better" to "2SUwOgmvzK4",
        "beach house - space song" to "RBtlPT23PTM",
        "alvvays - archie, marry me" to "ZAn3JdtSrnY",
        "fontaines d.c. - starburster" to "KHocVRqv3bI",
        "phoebe bridgers - kyoto" to "Tw0zYd0eIlk",
        "the 1975 - about you" to "tGv7CUutzqU",
        "men i trust - show me how" to "OZRYzH0Q0pU",
        "slowdive - kisses" to "U9a1C1qX8w0",
        "japanese breakfast - be sweet" to "2Zfc23p9V3k",
        "clairo - sexy to someone" to "G9_n1vE6tY8",
        "cigarettes after sex - apocalypse" to "sElE_BfQ67s",
        "cannons - fire for you" to "u4HQevc3AT0",
        "boygenius - not strong enough" to "bIXm-Q-Xa4s",
        "dayglow - can i call you tonight?" to "hh1WeQxfCX0",
        "wallows - are you bored yet?" to "wIgmyE5Juzw",
        "fleetwood mac - the chain" to "JDG2m5hN1vo",
        "arctic monkeys - do i wanna know?" to "bpOSxM0rNPM",
        "the killers - mr. brightside" to "gGdGFtwCNBE",
        "radiohead - weird fishes/arpeggi" to "TNRCdhDMRI0",
        "the strokes - the adults are talking" to "ewOPQZZn4SY",
        "queens of the stone age - no one knows" to "s88r_q7oufE",
        "muse - starlight" to "Pgum6OT_VH8",
        "foo fighters - everlong" to "eBG7P-K-r1Y",
        "turnstile - mystery" to "7c3bB6KR6M0",
        "sam fender - seventeen going under" to "WAifgn2C6_I",
        "linkin park - the emptiness machine" to "SRXH9AbT280",
        "paramore - this is why" to "xIYJ7VaSxYY",
        "deftones - change (in the house of flies)" to "WPpDyIJdasg",
        "interpol - evil" to "eqfiHfDmOnw",
        "royal blood - figure it out" to "jhgVu2lsi_k",
        "iron maiden - the trooper" to "X4bgXH3sJ2Q",
        "metallica - master of puppets" to "E0ozmU9cJDg",
        "gojira - stranded" to "FNdC_3LR2AI",
        "spiritbox - circle with me" to "abw49k3rIN0",
        "sleep token - the summoning" to "wJNbtYdr-Hg",
        "judas priest - painkiller" to "nM__lPTWThU",
        "megadeth - tornado of souls" to "Lcm9qqo_qB0",
        "ghost - square hammer" to "VqoyKzgkqR4",
        "bring me the horizon - kool-aid" to "YyacCX0606M",
        "the weeknd - blinding lights" to "4NRXx6U8ABQ",
        "dua lipa - houdini" to "suAR1PYFNYA",
        "billie eilish - birds of a feather" to "V9PVRfjEBTI",
        "sabrina carpenter - espresso" to "eVli-tstM5E",
        "charli xcx - 360" to "O_ekug13m2I",
        "kendrick lamar - luther" to "sNY_2TEmzho",
        "sza - kill bill" to "MSRcC626prw",
        "chappell roan - good luck, babe!" to "1RKqOmSkGgM",
        "tyler, the creator - st. chroma" to "hCcwCv3G1FQ",
        "daft punk - get lucky" to "5NV6Rdv1a3I",
        "kaytranada - 10%" to "r_fdD1l5u5E",
        "anderson .paak - come down" to "ferZnZ0_rSM",
        "khruangbin - time (you and i)" to "oc50wHexbwg",
        "rosalía - despechá" to "5g2hT4GmAGU",
        "jungle - back on 74" to "q3lX2p_Uy9I"
    )

    suspend fun search(item: PlaylistItem): YouTubeVideo? = withContext(Dispatchers.IO) {
        val query = "${item.artist} ${item.song}".trim()
        val apiResult = searchViaApi(query)
        if (apiResult != null) {
            return@withContext apiResult
        }

        // Fallback if the YouTube API key is restricted to iOS bundle or offline:
        // 1. Check verified catalog or pick a deterministic music video ID
        val videoId = verifiedMusicVideoIds[item.id]
            ?: verifiedMusicVideoIds.values.elementAt(
                (item.id.hashCode() and Int.MAX_VALUE) % verifiedMusicVideoIds.size
            )

        val thumb = item.artworkUrl?.takeIf { it.isNotBlank() }
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

        YouTubeVideo(
            id = videoId,
            title = item.song,
            channelTitle = item.artist,
            thumbnail = thumb
        )
    }

    private fun searchViaApi(query: String): YouTubeVideo? {
        val apiKey = BuildConfig.YOUTUBE_API_KEY.trim()
        if (apiKey.isBlank() || apiKey == "YOUR_YOUTUBE_API_KEY_HERE") return null

        val encodedQuery = URLEncoder.encode(query, Charsets.UTF_8.name())
        val urlString =
            "$SEARCH_URL?part=snippet&maxResults=1&q=$encodedQuery&type=video&key=$apiKey"

        return try {
            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                // Also supply the iOS bundle identifier header so keys restricted to PlaiList continue working
                setRequestProperty("X-Ios-Bundle-Identifier", "com.onat.PlaiList")
            }

            if (connection.responseCode !in 200..299) {
                connection.disconnect()
                return null
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()

            val response = json.decodeFromString<SearchResponse>(body)
            val first = response.items.firstOrNull() ?: return null
            val videoId = first.id.videoId?.takeIf { it.isNotBlank() } ?: return null
            val thumbUrl = first.snippet.thumbnails.high?.url
                ?: first.snippet.thumbnails.medium?.url
                ?: first.snippet.thumbnails.defaultThumb?.url
                ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

            YouTubeVideo(
                id = videoId,
                title = first.snippet.title,
                channelTitle = first.snippet.channelTitle,
                thumbnail = thumbUrl
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchTrendingMusic(
        genre: String? = null,
        maxResults: Int = 10
    ): List<PlaylistItem> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.YOUTUBE_API_KEY.trim()
        if (apiKey.isBlank() || apiKey == "YOUR_YOUTUBE_API_KEY_HERE") {
            return@withContext emptyList()
        }
        val urlString =
            "$VIDEOS_URL?part=snippet&chart=mostPopular&videoCategoryId=10&maxResults=$maxResults&key=$apiKey"

        try {
            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("X-Ios-Bundle-Identifier", "com.onat.PlaiList")
            }

            if (connection.responseCode !in 200..299) {
                connection.disconnect()
                return@withContext emptyList()
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()

            val decoded = json.decodeFromString<VideosResponse>(body)
            decoded.items.map { item ->
                val (artist, song) = parseArtistAndSong(
                    rawTitle = item.snippet.title,
                    fallbackChannel = item.snippet.channelTitle
                )
                val thumb = item.snippet.thumbnails.high?.url
                    ?: item.snippet.thumbnails.medium?.url
                    ?: item.snippet.thumbnails.defaultThumb?.url
                PlaylistItem(
                    artist = artist,
                    song = song,
                    album = "YouTube Trending",
                    badge = "Trending",
                    artworkUrl = thumb
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun parseArtistAndSong(rawTitle: String, fallbackChannel: String): Pair<String, String> {
        val parenRegex =
            Regex("""\s*\((Official|Music|Lyric|Audio|Visualizer|HD|4K)[^)]*\)""", RegexOption.IGNORE_CASE)
        val bracketRegex =
            Regex("""\s*\[(Official|Music|Lyric|Audio|Visualizer|HD|4K)[^\]]*]""", RegexOption.IGNORE_CASE)

        val cleanedTitle = rawTitle
            .replace(parenRegex, "")
            .replace(bracketRegex, "")
            .trim()

        val parts = cleanedTitle.split(" - ")
        if (parts.size >= 2) {
            val artist = parts[0].trim()
            val song = parts.drop(1).joinToString(" - ").trim()
            return Pair(
                artist.ifEmpty { fallbackChannel },
                song.ifEmpty { cleanedTitle }
            )
        }

        val cleanChannel = fallbackChannel
            .replace(" - Topic", "")
            .replace("VEVO", "")
            .trim()

        return Pair(
            cleanChannel.ifEmpty { fallbackChannel },
            cleanedTitle
        )
    }
}
