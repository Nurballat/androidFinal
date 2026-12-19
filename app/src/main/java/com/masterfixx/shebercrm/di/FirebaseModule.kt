package com.masterfixx.shebercrm.di

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.masterfixx.shebercrm.data.auth.DeviceTokenStore
import com.masterfixx.shebercrm.data.auth.FirebaseDeviceTokenStore
import com.masterfixx.shebercrm.data.firestore.FirestoreLeadRepository
import com.masterfixx.shebercrm.domain.repository.LeadDataRepository
import com.masterfixx.shebercrm.data.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.data.analytics.FirebaseAnalyticsTracker
import com.masterfixx.shebercrm.ui.viewmodel.LeadListViewModel
import android.content.Context
import com.masterfixx.shebercrm.data.auth.AuthRepository
import com.masterfixx.shebercrm.data.auth.AuthRepositoryImpl
import com.masterfixx.shebercrm.presentation.auth.LoginViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseAnalytics.getInstance(get<Context>()) }
    single { FirebaseMessaging.getInstance() }
    single<DeviceTokenStore> { FirebaseDeviceTokenStore(get(), get(), get(), get()) }
    single<LeadDataRepository> { FirestoreLeadRepository(get(), get(), get()) }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
    viewModel { LeadListViewModel(get(), get(), get()) }

    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    viewModel { LoginViewModel(get(), get()) }
}
