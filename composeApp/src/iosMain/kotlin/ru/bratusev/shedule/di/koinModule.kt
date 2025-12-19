package ru.bratusev.shedule.di

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module
import ru.bratusev.shedule.IosKeyValueStorage
import ru.bratusev.shedule.data.local.KeyValueStorage
import ru.bratusev.shedule.data.local.PrefsRepository
import ru.bratusev.shedule.data.local.SettingsRepository
import ru.bratusev.shedule.data.local.SettingsRepositoryImpl
import ru.bratusev.shedule.data.remote.ScheduleApi
import ru.bratusev.shedule.data.remote.ScheduleRepository
import ru.bratusev.shedule.data.remote.ScheduleRepositoryImpl
import ru.bratusev.shedule.domain.usecase.GetScheduleEntryUseCase
import ru.bratusev.shedule.domain.usecase.GetSettingsUseCase
import ru.bratusev.shedule.domain.usecase.GetWeekScheduleUseCase
import ru.bratusev.shedule.domain.usecase.UpdateSettingsUseCase
import ru.bratusev.shedule.presentation.schedule.ScheduleViewModel
import ru.bratusev.shedule.presentation.settings.SettingsViewModel

fun initKoin(config: KoinAppDeclaration? = null) {
    startKoin {
        config?.invoke(this)
        modules(
            viewModelModule,
            networkModule,
            repositoryModule,
            dataStoreModule,
            domainModule
        )
    }
}

val viewModelModule = module {
    viewModelOf(::ScheduleViewModel)
    viewModelOf(::SettingsViewModel)
}

val networkModule = module {

    single<HttpClient> {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                })
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 30_000
            }
        }
    }

    single<ScheduleApi> {
        ScheduleApi(
            client = get()
        )
    }
}

val repositoryModule = module {
    single<KeyValueStorage> { IosKeyValueStorage() }

    factory<ScheduleRepository> {
        ScheduleRepositoryImpl(
            api = get(),
            preferenceRepository = get(),
            httpClient = get()
        )
    }
    factory<SettingsRepository> {
        SettingsRepositoryImpl(get())
    }
}

val dataStoreModule = module {

    single<PrefsRepository> { PrefsRepository(get()) }

    single<SettingsRepository> {
        SettingsRepositoryImpl(get())
    }
}

val domainModule = module {
    factory<GetScheduleEntryUseCase> {
        GetScheduleEntryUseCase(repository = get())
    }
    factory<GetWeekScheduleUseCase> {
        GetWeekScheduleUseCase(repository = get())
    }
    factory<GetSettingsUseCase> {
        GetSettingsUseCase(repository = get())
    }
    factory<UpdateSettingsUseCase> {
        UpdateSettingsUseCase(repository = get())
    }
}