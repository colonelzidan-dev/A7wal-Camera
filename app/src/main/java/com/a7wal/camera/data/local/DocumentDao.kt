package com.a7wal.camera.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {
    @Query("SELECT * FROM documents ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<DocumentEntity>>

    @Query(
        """
        SELECT * FROM documents
        WHERE normalizedSearchText LIKE '%' || :normalizedQuery || '%'
           OR verificationCode LIKE '%' || :rawQuery || '%'
           OR referenceCode LIKE '%' || :rawQuery || '%'
        ORDER BY createdAt DESC
        """
    )
    fun search(normalizedQuery: String, rawQuery: String): Flow<List<DocumentEntity>>

    @Query("SELECT * FROM documents WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): DocumentEntity?

    @Query(
        """
        SELECT * FROM documents
        WHERE UPPER(verificationCode) = UPPER(:code)
           OR UPPER(referenceCode) = UPPER(:code)
        ORDER BY createdAt DESC
        LIMIT 1
        """
    )
    suspend fun findByVerificationOrReferenceCode(code: String): DocumentEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM documents WHERE verificationCode = :code)")
    suspend fun existsByVerificationCode(code: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(document: DocumentEntity): Long

    @Delete
    suspend fun delete(document: DocumentEntity)
}
