package com.onat.plailist

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import com.onat.plailist.model.AIPlaylist
import com.onat.plailist.model.DataStore
import com.onat.plailist.service.AppleMusicService
import com.onat.plailist.service.GeminiService
import com.onat.plailist.viewmodels.HomeViewModel
import com.onat.plailist.viewmodels.PlaylistViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val appModule = module {
    single { AppleMusicService(get())}
    singleOf(::GeminiService)
    single { DataStore(AIPlaylist.serializer()) }
    viewModel { HomeViewModel(get(), get()) }
    viewModel { PlaylistViewModel(get(), get()) }
}

class MainApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MainApplication)
            modules(appModule)
        }
    }
}