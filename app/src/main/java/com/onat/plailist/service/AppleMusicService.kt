package com.onat.plailist.service

import android.content.Context
import com.onat.plailist.model.AppleMusicTokenProvider
import com.onat.plailist.model.AppleTrack
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.http.HttpHeaders
import io.ktor.http.URLProtocol
import io.ktor.http.headers
import io.ktor.http.path
import kotlinx.serialization.json.Json

class AppleMusicService(val context: Context) {
    private val client = HttpClient(OkHttp)
    suspend fun search(query: String): AppleTrack {
        val token = getAppleMusicToken()
        val storefront = "tr"
        val response = client.get {
            headers {
                append(HttpHeaders.Authorization, "Bearer $token")
            }
            url {
                protocol = URLProtocol.HTTPS
                host = "api.music.apple.com"
                path("/v1/catalog/${storefront}/search")
                parameters.append("term", query)
                parameters.append("types", "songs")
                parameters.append("limit", "1")
            }
        }
         val json: String = response.body()
        return Json.decodeFromString<AppleTrack>(json)
    }

    private fun getAppleMusicToken(): String {
        return AppleMusicTokenProvider(context).developerToken
    }

}