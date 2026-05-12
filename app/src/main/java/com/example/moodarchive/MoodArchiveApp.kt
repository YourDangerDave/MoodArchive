package com.example.moodarchive

import android.app.Application
import com.example.moodarchive.data.local.datastore.SettingsDataStore
import com.example.moodarchive.data.local.db.MoodDatabase
import com.example.moodarchive.data.repository.EntryRepository
import com.example.moodarchive.data.repository.MediaRepository
import com.example.moodarchive.data.repository.ShareRepository
import com.example.moodarchive.domain.usecase.*
import com.example.moodarchive.ui.screens.home.HomeViewModel
import com.example.moodarchive.ui.screens.create.CreateEntryViewModel
import com.example.moodarchive.ui.screens.detail.EntryDetailViewModel
import com.example.moodarchive.ui.screens.calendar.CalendarViewModel
import com.example.moodarchive.ui.screens.statistics.StatisticsViewModel
import com.example.moodarchive.ui.screens.settings.SettingsViewModel
import com.example.moodarchive.ui.screens.search.SearchViewModel
import com.example.moodarchive.ui.screens.share.ShareViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.core.context.startKoin
import org.koin.dsl.module

class MoodArchiveApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MoodArchiveApp)
            modules(appModule)
        }
    }
}

val appModule = module {
    single { MoodDatabase.getInstance(androidContext()) }
    single { get<MoodDatabase>().entryDao() }
    single { get<MoodDatabase>().mediaDao() }
    single { get<MoodDatabase>().syncQueueDao() }
    single { SettingsDataStore(androidContext()) }
    single { EntryRepository(get(), get()) }
    single { MediaRepository(androidContext()) }
    single { ShareRepository(androidContext(), get()) }
    factory { AddEntryUseCase(get()) }
    factory { GetEntriesUseCase(get()) }
    factory { SearchEntriesUseCase(get()) }
    factory { ExportEntriesUseCase(androidContext(), get()) }
    factory { ImportSharedPackageUseCase(get(), get(), get()) }
    factory { SyncEntriesUseCase(androidContext(), get()) }
    viewModel { HomeViewModel(get(), get()) }
    viewModel { CreateEntryViewModel(get(), get()) }
    viewModel { params -> EntryDetailViewModel(params.get(), get(), get()) }
    viewModel { CalendarViewModel(get()) }
    viewModel { StatisticsViewModel(get()) }
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { SearchViewModel(get()) }
    viewModel { ShareViewModel(androidContext(), get(), get()) }
}