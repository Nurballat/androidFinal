package com.masterfixx.shebercrm.di

import com.masterfixx.shebercrm.data.repository.ContactsRepositoryImpl
import com.masterfixx.shebercrm.domain.repository.ContactsRepository
import com.masterfixx.shebercrm.presentation.RemoteContactsViewModel
import com.masterfixx.shebercrm.ui.viewmodel.AddLeadViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<ContactsRepository> { ContactsRepositoryImpl(get()) }

    viewModel { AddLeadViewModel() }
    viewModel { RemoteContactsViewModel(get()) }
}
