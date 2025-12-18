package com.example.recorder

import android.app.Application
import androidx.room.Room
import com.example.recorder.data.RecordingDatabase
import com.example.recorder.data.RecordingRepository
import com.example.recorder.transcription.Transcriber
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class RecorderApplication: Application() {
    /**
     * Coroutine scope for audio recording
     */
    val recordingScope = CoroutineScope(SupervisorJob())

    /**
     * Used to transcribe audio data
     */
    val transcriber by lazy {
        Transcriber(assets, filesDir)
    }

    /**
     * Database of recordings
     */
    private val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            RecordingDatabase::class.java,
            "recordings_db"
        ).build()
    }

    /**
     * Repository used to access and manage recording data
     */
    val repo by lazy {
        RecordingRepository(recordingScope, filesDir, transcriber, db)
    }
}