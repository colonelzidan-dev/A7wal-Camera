package com.a7wal.camera.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "people",
    indices = [Index(value = ["referenceCode"], unique = true)]
)
data class PersonEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val nationalId: String = "",
    val department: String = "",
    val referenceCode: String,
    val normalizedName: String,
    val createdAt: Long = System.currentTimeMillis()
)
