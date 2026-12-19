package com.masterfixx.shebercrm.di

import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.masterfixx.shebercrm.data.analytics.FirebaseAnalyticsTracker
import com.masterfixx.shebercrm.data.auth.AuthRepositoryImpl
import com.masterfixx.shebercrm.data.auth.DeviceTokenStore
import com.masterfixx.shebercrm.data.auth.FirebaseDeviceTokenStore
import com.masterfixx.shebercrm.data.firestore.FirestoreLeadRepository
import com.masterfixx.shebercrm.domain.analytics.AnalyticsTracker
import com.masterfixx.shebercrm.domain.repository.AuthRepository
import com.masterfixx.shebercrm.domain.repository.LeadRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/** Firebase SDK objects and the data-layer classes built on them. */
val firebaseModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseAnalytics.getInstance(androidContext()) }
    single { FirebaseMessaging.getInstance() }

    single<DeviceTokenStore> { FirebaseDeviceTokenStore(get(), get(), get(), androidContext()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<LeadRepository> { FirestoreLeadRepository(get(), get(), androidContext()) }
    single<AnalyticsTracker> { FirebaseAnalyticsTracker(get()) }
}
