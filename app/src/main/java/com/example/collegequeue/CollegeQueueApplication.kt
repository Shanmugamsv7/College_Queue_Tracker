package com.example.collegequeue

import android.app.Application
import com.example.collegequeue.data.local.AppDatabase
import com.example.collegequeue.data.repository.QueueRepository
import com.example.collegequeue.data.repository.QueueRepositoryImpl

class CollegeQueueApplication : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val repository: QueueRepository by lazy { QueueRepositoryImpl(database.placeDao(), database.userDao(), this) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: CollegeQueueApplication
            private set
    }
}
