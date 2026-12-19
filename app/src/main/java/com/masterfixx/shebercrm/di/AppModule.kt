package com.masterfixx.shebercrm.di

import androidx.room.Room
import com.masterfixx.shebercrm.data.local.SheberDatabase
import com.masterfixx.shebercrm.data.repository.ContactsRepositoryImpl
import com.masterfixx.shebercrm.data.settings.DataStoreSettingsRepository
import com.masterfixx.shebercrm.domain.repository.ContactsRepository
import com.masterfixx.shebercrm.domain.repository.SettingsRepository
import com.masterfixx.shebercrm.domain.usecase.AuthenticateUseCase
import com.masterfixx.shebercrm.domain.usecase.CreateLeadUseCase
import com.masterfixx.shebercrm.domain.usecase.DeleteLeadUseCase
import com.masterfixx.shebercrm.domain.usecase.FilterLeadsUseCase
import com.masterfixx.shebercrm.domain.usecase.ObserveLeadUseCase
import com.masterfixx.shebercrm.domain.usecase.ObserveLeadsUseCase
import com.masterfixx.shebercrm.domain.usecase.UpdateLeadStatusUseCase
import com.masterfixx.shebercrm.domain.usecase.ValidateLeadUseCase
import com.masterfixx.shebercrm.presentation.auth.LoginViewModel
import com.masterfixx.shebercrm.presentation.contacts.RemoteContactsViewModel
import com.masterfixx.shebercrm.presentation.leads.AddLeadViewModel
import com.masterfixx.shebercrm.presentation.leads.LeadDetailViewModel
import com.masterfixx.shebercrm.presentation.leads.LeadListViewModel
import com.masterfixx.shebercrm.presentation.settings.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Local storage (Room, DataStore). */
val storageModule = module {
    single {
        Room.databaseBuilder(androidContext(), SheberDatabase::class.java, SheberDatabase.NAME).build()
    }
    single { get<SheberDatabase>().contactDao() }
    single<ContactsRepository> { ContactsRepositoryImpl(get(), get()) }
    single<SettingsRepository> { DataStoreSettingsRepository(androidContext()) }
}

/** Use cases are stateless, so a new instance per injection is fine. */
val domainModule = module {
    factoryOf(::ValidateLeadUseCase)
    factoryOf(::FilterLeadsUseCase)
    factoryOf(::ObserveLeadsUseCase)
    factoryOf(::ObserveLeadUseCase)
    factoryOf(::CreateLeadUseCase)
    factoryOf(::UpdateLeadStatusUseCase)
    factoryOf(::DeleteLeadUseCase)
    factoryOf(::AuthenticateUseCase)
}

val presentationModule = module {
    viewModel { LoginViewModel(get(), get()) }
    viewModel { LeadListViewModel(get(), get(), get(), get(), get()) }
    viewModel { AddLeadViewModel(get()) }
    // SavedStateHandle (with the route's leadId) is provided by Koin's viewModel definition.
    viewModel { LeadDetailViewModel(get(), get(), get(), get(), get()) }
    viewModel { RemoteContactsViewModel(get()) }
    viewModel { SettingsViewModel(get()) }
}
