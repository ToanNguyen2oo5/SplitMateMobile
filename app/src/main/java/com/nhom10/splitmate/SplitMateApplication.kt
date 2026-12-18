package com.nhom10.splitmate

import android.app.Application
import com.nhom10.splitmate.data.local.database.SplitMateDatabase
import com.nhom10.splitmate.data.repository.SplitMateRepositoryImpl
import com.nhom10.splitmate.data.storage.ImageStorageHelper
import com.nhom10.splitmate.domain.repository.SplitMateRepository
import com.nhom10.splitmate.util.DebtReminderNotifier

class SplitMateApplication : Application() {
    lateinit var imageStorage: ImageStorageHelper
        private set
    lateinit var repository: SplitMateRepository
        private set

    override fun onCreate() {
        super.onCreate()
        imageStorage = ImageStorageHelper(this)
        repository = SplitMateRepositoryImpl(this, SplitMateDatabase.getInstance(this), imageStorage)
        DebtReminderNotifier.createChannel(this)
    }
}
