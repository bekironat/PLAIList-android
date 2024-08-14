package com.onat.plailist.model

import kotlinx.serialization.Serializable

@Serializable
data class AppleTrack(
                      val id: String,
                      val image: String,
                      val title: String,
                      val artist: String,
                      val album: String,
                      val url: String)
