package com.masterfixx.shebercrm.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    /** Emits again every time the table changes, so the UI updates on its own. */
    @Query("SELECT * FROM contacts ORDER BY firstName, lastName")
    fun observeAll(): Flow<List<ContactEntity>>

    @Upsert
    suspend fun upsertAll(contacts: List<ContactEntity>)

    @Query("DELETE FROM contacts")
    suspend fun deleteAll()

    /** Replaces the cache with a fresh API result in one transaction (no half-empty state). */
    @Transaction
    suspend fun replaceAll(contacts: List<ContactEntity>) {
        deleteAll()
        upsertAll(contacts)
    }
}
