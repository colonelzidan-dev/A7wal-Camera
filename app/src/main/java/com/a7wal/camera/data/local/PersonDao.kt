package com.a7wal.camera.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PersonDao {
    @Query("SELECT * FROM people ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PersonEntity>>

    @Query(
        """
        SELECT * FROM people
        WHERE normalizedName LIKE '%' || :normalizedQuery || '%'
           OR referenceCode LIKE '%' || :rawQuery || '%'
           OR nationalId LIKE '%' || :rawQuery || '%'
        ORDER BY createdAt DESC
        """
    )
    fun search(normalizedQuery: String, rawQuery: String): Flow<List<PersonEntity>>

    @Query("SELECT * FROM people WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PersonEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM people WHERE referenceCode = :code)")
    suspend fun existsByReferenceCode(code: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(person: PersonEntity): Long

    @Delete
    suspend fun delete(person: PersonEntity)
}
