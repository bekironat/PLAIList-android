package com.onat.plailist.service

import android.content.Context
import com.onat.plailist.model.AppleMusicResponse
import com.onat.plailist.model.AppleMusicTokenProvider
import com.onat.plailist.model.AppleTrack
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.logging.ANDROID
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.headers
import io.ktor.client.request.request
import io.ktor.http.HttpHeaders
import io.ktor.http.URLProtocol
import io.ktor.http.headers
import io.ktor.http.path
import kotlinx.serialization.json.Json

class AppleMusicService(private val context: Context) {
    private val client = HttpClient(CIO) {
        val token = getAppleMusicToken()
        install(Logging){
            logger = Logger.ANDROID
            level = LogLevel.ALL
        }
        install(Auth) {
            bearer {
                loadTokens {
                    BearerTokens(token, "")
                }
            }
        }
    }
    suspend fun search(query: String): AppleTrack? {
        val storefront = "us"
        try {
            val response = client.get {
                 url {
                    protocol = URLProtocol.HTTPS
                    host = "api.music.apple.com"
                    path("/v1/catalog/${storefront}/search")
                    parameters.append("term", query)
                    parameters.append("types", "songs")
                    parameters.append("limit", "1")
                }
            }
            println("Response code: ${response.status}")
            val data: String = response.body()
            if (data.isBlank()) {
                return null
            }
            val json = Json { allowStructuredMapKeys = true
                                ignoreUnknownKeys = true }
            val musicResponse = json.decodeFromString(AppleMusicResponse.serializer(),data)
            val tracks = musicResponse.results.songs.data.map {
                val image = it.attributes.artwork.url.replace("{w}", "240").replace("{h}", "240")
                return AppleTrack(
                    it.id,
                    image,
                    it.attributes.name,
                    it.attributes.artistName,
                    it.attributes.albumName,
                    ""
                )
            }
            return tracks.firstOrNull()
        } catch (exception: Exception) {
            println("Error: ${exception.message}")
            return null
        }
    }

    private fun getAppleMusicToken(): String {
        return AppleMusicTokenProvider(context).getDeveloperToken()
    }

}