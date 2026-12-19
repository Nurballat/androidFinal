package com.masterfixx.shebercrm.data.auth

interface DeviceTokenStore {
    suspend fun saveCurrentToken()
}
