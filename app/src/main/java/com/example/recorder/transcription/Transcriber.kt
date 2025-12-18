package com.example.recorder.transcription

import android.content.res.AssetManager
import android.media.MediaCodec
import android.media.MediaCodecList
import android.util.Log
import com.whispercpp.whisper.WhisperContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class Transcriber(
    private val assets: AssetManager,
    private val filesDir: File
) {
    /**
     * Context used to transcribe PCM data
     */
    private var whisperContext: WhisperContext? = null

    /**
     * Initializes the transcriber. Must be called before transcribing audio.
     *
     * Note: this method should never be called from the main thread.
     */
    suspend fun initialize() {
        try {
            whisperContext = WhisperContext.createContextFromAsset(assets, "models/model.bin")
        } catch (e: Exception) {
            Log.e("Transcriber", "Error loading model: $e")
        }
    }

    /**
     * Transcribes the audio data contained within [data], writing the result to [output].
     *
     * @param data: WAV file to be transcribed
     * @param output: file to which transcription data should be written
     */
    suspend fun transcribe(data: File, output: File) {
        if (whisperContext == null) {
            return
        }

        Log.d("Transcriber", "Loading audio data...")
        val audioData = getAudioData(data)
        if (audioData.isEmpty()) {
            Log.d("Transcriber", "No audio data returned. Cancelling transcription.")
        } else {
            Log.d("Transcriber", "Transcribing data...")
            val transcription = whisperContext?.transcribeData(audioData)
            Log.d("Transcriber", "Transcription complete: $transcription")
        }
    }

    /**
     * Loads the audio data from [file]
     *
     * @return: float array containing raw 16-bit PCM data with a 16 Hz sample rate. Each sample
     * is normalized.
     */
    private fun getAudioData(file: File): FloatArray {
        try {
            val bos = ByteArrayOutputStream()
            file.inputStream().use { it.copyTo(bos) }
            val buffer = ByteBuffer.wrap(bos.toByteArray())
            buffer.order(ByteOrder.LITTLE_ENDIAN)
            val sampleRate = buffer.getShort(24)
            buffer.position(44)
            val shortBuffer = buffer.asShortBuffer()
            val shortArray = ShortArray(shortBuffer.limit())
            shortBuffer.get(shortArray)
            return FloatArray(shortArray.size) { i ->
                (shortArray[i] / 32_767.0f).coerceIn(-1f..1f)
            }
        } catch (e: Exception) {
            Log.d("Transcriber", "Error loading audio data: $e")
            return FloatArray(0)
        }
    }
}