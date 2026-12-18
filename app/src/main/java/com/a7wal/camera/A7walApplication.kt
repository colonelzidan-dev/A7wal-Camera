package com.a7wal.camera

import android.app.Application
import com.a7wal.camera.data.local.AppDatabase
import com.a7wal.camera.data.repository.A7walRepository

class A7walApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: A7walRepository by lazy {
        A7walRepository(database.personDao(), database.documentDao())
    }
}
