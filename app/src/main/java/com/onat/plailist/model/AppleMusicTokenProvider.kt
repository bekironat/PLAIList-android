package com.onat.plailist.model

import android.content.Context
import com.apple.android.sdk.authentication.TokenProvider
import com.onat.plailist.R

class AppleMusicTokenProvider(context: Context) : TokenProvider {
    private val context: Context = context.applicationContext
    private val appPreferences = AppPreferences.with(this.context)

    override fun getDeveloperToken(): String {
        return context.getString(R.string.developer_token)
    }

    override fun getUserToken(): String {
        return appPreferences?.appleMusicUserToken ?: ""
    }
}