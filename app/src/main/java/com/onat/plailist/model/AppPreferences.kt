package com.onat.plailist.model

import android.content.Context
import android.content.SharedPreferences
import kotlin.concurrent.Volatile

/**
 * Copyright (C) 2018 Apple, Inc. All rights reserved.
 */
class AppPreferences private constructor(context: Context) {
    private val preferences: SharedPreferences

    var appleMusicUserToken: String?
        get() = preferences.getString(KEY_APPLE_MUSIC_USER_TOKEN, null)
        set(userToken) {
            preferences.edit().putString(KEY_APPLE_MUSIC_USER_TOKEN, userToken).apply()
        }

    init {
        preferences = context.getSharedPreferences(PREFERENCES_FILE_NAME, Context.MODE_PRIVATE)
    }

    companion object {
        private const val PREFERENCES_FILE_NAME = "app_preferences"
        private const val KEY_APPLE_MUSIC_USER_TOKEN = "apple-music-user-token"

        @Volatile
        private var instance: AppPreferences? = null

        fun with(context: Context): AppPreferences? {
            if (instance == null) {
                synchronized(AppPreferences::class.java) {
                    instance = AppPreferences(context)
                }
            }
            return instance
        }
    }
}