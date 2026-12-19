package com.masterfixx.shebercrm.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [ContactEntity::class], version = 1, exportSchema = false)
abstract class SheberDatabase : RoomDatabase() {
    abstract fun contactDao(): ContactDao

    companion object {
        const val NAME = "sheber.db"
    }
}
