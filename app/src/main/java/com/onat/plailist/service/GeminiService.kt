package com.onat.plailist.service

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.onat.plailist.model.AIPlaylist
import com.onat.plailist.model.AIServicePrompt
import com.onat.plailist.model.GenerativeResponse
import kotlinx.serialization.json.Json


const val inputExample = """
    I'm putting together a playlist for user who described it as Best heavy metal songs.
    Songs should be available on Apple Music and Spotify streaming services.
    JSON output fields' names should have same example output fields' name.
    If output JSON fields are missing set them as null. Try to maximize the variation of songs and artist.
    """

const val outputExample = """
    "{
    "title": "Best Heavy Metal songs of all times",
    "playlist": [
        {
            "song": "Trooper",
            "album": "Two minutes to midnight",
            "artist": "Iron Maiden"
        },
        {
            "song": "Fade to black",
            "album": "Master of puppets",
            "artist": "Metallica"
        },
        {
            "song": "Holy Diver",
            "album": "Holy Diver",
            "artist": "Dio"
        },
        {
            "song": "Black Wind, Fire and Steel",
            "album": "Fighting the World",
            "artist": "Manowar"
        },
        {
            "song": "Neon Knights",
            "album": "Heaven & Hell",
            "artist": "Black Sabbath"
        },
        {
            "song": "I Wanna Be Somebody",
            "album": "W.A.S.P.",
            "artist": "W.A.S.P."
        },
        {
            "song": "Painkiller",
            "album": "Painkiller",
            "artist": "Judas Priest"
        },
        {
            "song": "Tornado Of Souls",
            "album": "Rust In Peace",
            "artist": "Megadeth"
        },
        {
            "song": "Nothing Else Matters",
            "album": "Black Album",
            "artist": "Metallica"
        },
        {
            "song": "Tears of the Dragon",
            "album": "Balls to Picasso",
            "artist": "Bruce Dickinson"
        },
        {
            "song": "Fear of the Dark",
            "album": "Fear of the Dark",
            "artist": "Iron Maiden"
        },
        {
            "song": "The Shadow Of The Abattoir",
            "album": "In The Court Of The Dragon",
            "artist": "Trivium"
        },
        {
            "song": "Raining Blood",
            "album": "Reign In Blood",
            "artist": "Slayer"
        },
        {
            "song": "End of All Hope",
            "album": "Century Child",
            "artist": "Nightwish"
        },
        {
            "song": "The Bard's Song",
            "album": "Somewhere Far Beyond",
            "artist": "Blind Guardian"
        },
        {
            "song": "Perfect Gentleman",
            "album": "Master of the Rings",
            "artist": "Helloween"
        },
        {
            "song": "And the Bands Played on",
            "album": "Denim and Leather",
            "artist": "Saxon"
        },
        {
            "song": "Badlands",
            "album": "Blessing In Disguise",
            "artist": "Metal Church"
        }
    ]
    }"""
const val systemInstructions = """
        You are a music DJ that can find and recommend songs for users who wants playlist for their needs and choices.
        Playlist size should be around 15 songs.
        Playlist should not contain dublicate songs with same name and artist.
    """

class GeminiService {

    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = "gemini-2.0-flash",
            generationConfig = generationConfig {
                temperature = 1f
                topK = 64
                topP = 0.95f
                maxOutputTokens = 8192
                responseMimeType = "application/json"
            },
            systemInstruction = content { text(systemInstructions) },
        )

    suspend fun prompt(prompt: String): Result<AIServicePrompt> {
        val input = """
            I'm putting together a playlist for user who described it as ${prompt}.
            Songs should be available on Apple Music streaming services.
            JSON output fields' names should have same example output fields' name.
            If output JSON fields are missing set them as null. Try to maximize the variation of songs and artist.
        """
        val content = content {
            text(inputExample)
            text(outputExample)
            text(input)
        }
        val response = model.generateContent(content)
        try {
            val generatedData = response.text?.let { Json.decodeFromString<GenerativeResponse>(it) }
            return if (generatedData == null) {
                Result.failure(Exception("Playlist could be generated"))
            } else {
                Result.success(
                    AIServicePrompt(
                        prompt = prompt,
                        playlist = AIPlaylist(
                            title = generatedData.title,
                            tracks = generatedData.playlist
                        )
                    )
                )
            }
        } catch (exception: Exception) {
            return Result.failure(exception)
        }
    }
}
