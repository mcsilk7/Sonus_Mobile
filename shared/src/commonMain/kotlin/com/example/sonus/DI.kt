package com.example.sonus

import com.example.sonus.network.KtorSonusClient
import com.example.sonus.network.SessionRepository
import com.example.sonus.network.SonusApiService
import com.example.sonus.network.VpnConfig
import com.example.sonus.repository.MusicRepository
import com.example.sonus.viewmodel.*
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

fun commonModule(
    vpnConfig: VpnConfig
) = module {
    single { vpnConfig }
    single<SonusApiService> {
        val sessionRepo: SessionRepository = get()
        KtorSonusClient(baseUrl = Config.BASE_URL, getToken = { sessionRepo.getToken() })
    }
    single { MusicRepository(get(), get(), get(), get()) }
    
    viewModel { SharedHomeViewModel(get()) }
    viewModel { SharedLibraryViewModel(get()) }
    viewModel { SharedSearchViewModel(get()) }
    viewModel { SharedLoginViewModel(get()) }
    viewModel { SharedSettingsViewModel(get()) }
    viewModel { SharedPlayerViewModel(get()) }
    viewModel { SharedAlbumDetailViewModel(get()) }
    viewModel { SharedPlaylistDetailViewModel(get()) }
}

fun initKoin(
    vpnConfig: VpnConfig,
    appDeclaration: KoinAppDeclaration = {}
) = org.koin.core.context.startKoin {
    appDeclaration()
    modules(commonModule(vpnConfig), platformModule())
}

expect fun platformModule(): Module
