package com.onat.plailist

import android.app.Application
import com.onat.plailist.service.AppleMusicService
import com.onat.plailist.service.GeminiService
import com.onat.plailist.viewmodels.HomeViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.GlobalContext.startKoin
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val appModule = module {
    singleOf(::AppleMusicService)
    singleOf(::GeminiService)
    viewModel { HomeViewModel(get()) }

}

class MainApplication: Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            modules(appModule)
        }
    }
}