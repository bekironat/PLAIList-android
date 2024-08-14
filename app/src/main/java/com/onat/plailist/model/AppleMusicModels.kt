package com.onat.plailist.model

import kotlinx.serialization.Serializable

@Serializable
data class AppleMusicResponse(val results: AppleMusicResult)

@Serializable
data class AppleMusicResult(val songs: AppleMusicSongs)

@Serializable
data class AppleMusicSongs(val data: List<AppleMusicData>)

@Serializable
data class AppleMusicData(val id: String, val type: String, val attributes: AppleMusicAttributes)

@Serializable
data class AppleMusicAttributes(val name: String, val artistName: String, val albumName: String, val artwork: AppleMusicArtwork, val playParams: AppleMusicPlayParams)

@Serializable
data class AppleMusicArtwork(val url: String, val height: Int, val width: Int)

@Serializable
data class AppleMusicPlayParams(val id: String, val kind: String)