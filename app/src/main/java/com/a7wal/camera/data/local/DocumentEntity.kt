package com.a7wal.camera.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "documents",
    foreignKeys = [
        ForeignKey(
            entity = PersonEntity::class,
            parentColumns = ["id"],
            childColumns = ["personId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["personId"]),
        Index(value = ["verificationCode"], unique = true),
        Index(value = ["referenceCode"])
    ]
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val personId: Long? = null,
    val personName: String,
    val referenceCode: String,
    val verificationCode: String,
    val title: String,
    val notes: String = "",
    val imagePath: String,
    val sha256: String,
    val normalizedSearchText: String,
    val createdAt: Long = System.currentTimeMillis()
)
