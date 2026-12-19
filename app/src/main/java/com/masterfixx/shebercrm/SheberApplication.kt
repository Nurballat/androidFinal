package com.masterfixx.shebercrm

import android.app.Application
import com.masterfixx.shebercrm.di.firebaseModule
import com.masterfixx.shebercrm.di.domainModule
import com.masterfixx.shebercrm.di.presentationModule
import com.masterfixx.shebercrm.di.storageModule
import com.masterfixx.shebercrm.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class SheberApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        PushService.createChannelIfNeeded(this)
        startKoin {
            androidLogger()
            androidContext(this@SheberApplication)
            modules(networkModule, firebaseModule, storageModule, domainModule, presentationModule)
        }
    }
}
