package com.example

import android.app.Application
import com.example.audio.AudioPlayerController
import com.example.audio.AudioRecorderController
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesManager
import com.example.data.remote.QuranCloudApi
import com.example.data.repository.AiRecitationRepository
import com.example.data.repository.AppDataRepository
import com.example.data.repository.FirebaseAiRecitationRepository
import com.example.data.repository.FirestoreSyncRepository
import com.example.data.repository.QuranRepository

class AppContainer(application: Application) {
    val database: AppDatabase by lazy { AppDatabase.getInstance(application) }
    val preferencesManager: PreferencesManager by lazy { PreferencesManager(application) }
    val quranApi: QuranCloudApi by lazy { QuranCloudApi.create() }
    val quranRepository: QuranRepository by lazy {
        QuranRepository(quranApi, database.quranCacheDao())
    }
    val aiRepository: AiRecitationRepository by lazy {
        FirebaseAiRecitationRepository()
    }
    val firestoreSync: FirestoreSyncRepository by lazy {
        FirestoreSyncRepository(application)
    }
    val dataRepository: AppDataRepository by lazy {
        AppDataRepository(
            studentDao = database.studentDao(),
            recordDao = database.recitationRecordDao(),
            examDao = database.examDao(),
            tuntasDao = database.tuntasProgressDao(),
            scheduleDao = database.scheduleEventDao()
        )
    }
    val recorderController: AudioRecorderController by lazy {
        AudioRecorderController(application)
    }
    val playerController: AudioPlayerController by lazy {
        AudioPlayerController()
    }
}

class QuranAiApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
