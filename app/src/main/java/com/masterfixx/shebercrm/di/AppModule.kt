package com.masterfixx.shebercrm.di

import androidx.room.Room
import com.masterfixx.shebercrm.data.local.SheberDatabase
import com.masterfixx.shebercrm.data.repository.ContactsRepositoryImpl
import com.masterfixx.shebercrm.data.settings.DataStoreSettingsRepository
import com.masterfixx.shebercrm.domain.repository.ContactsRepository
import com.masterfixx.shebercrm.domain.repository.SettingsRepository
import com.masterfixx.shebercrm.presentation.RemoteContactsViewModel
import com.masterfixx.shebercrm.presentation.settings.SettingsViewModel
import com.masterfixx.shebercrm.ui.viewmodel.AddLeadViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single {
        Room.databaseBuilder(androidContext(), SheberDatabase::class.java, SheberDatabase.NAME)
            .build()
    }
    single { get<SheberDatabase>().contactDao() }
    single<ContactsRepository> { ContactsRepositoryImpl(get(), get()) }
    single<SettingsRepository> { DataStoreSettingsRepository(androidContext()) }

    viewModel { AddLeadViewModel() }
    viewModel { RemoteContactsViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
}
