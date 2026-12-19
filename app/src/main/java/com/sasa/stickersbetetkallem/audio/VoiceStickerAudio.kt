package com.sasa.stickersbetetkallem.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.io.IOException

/**
 * Records a short audio asset suitable for a WhatsApp sound sticker.
 *
 * Android 10+ records Opus in Ogg (.opus), the preferred WhatsApp format.
 * Older Android versions fall back to AAC in MP4 (.m4a). Before exporting an
 * older-device .m4a file, the integration must verify that it has no MP4 edit
 * list; WhatsApp rejects .m4a files containing an edit list.
 *
 * The caller must request RECORD_AUDIO at runtime before calling start().
 */
class VoiceStickerRecorder(context: Context) {
    private val appContext = context.applicationContext
    private var recorder: MediaRecorder? = null
    private var activeFile: File? = null

    @Synchronized
    @Throws(IOException::class, IllegalStateException::class)
    fun start(maxDurationMs: Int = DEFAULT_MAX_DURATION_MS): File {
        check(recorder == null) { "A recording is already active" }
        require(maxDurationMs in 1_000..MAX_DURATION_MS) {
            "Duration must be between 1 and 10 seconds"
        }

        val directory = File(appContext.filesDir, "voice_stickers").apply {
            if (!exists() && !mkdirs()) throw IOException("Could not create voice sticker folder")
        }
        val useOpus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
        val output = File.createTempFile(
            "voice_",
            if (useOpus) ".opus" else ".m4a",
            directory
        )
        val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(appContext)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        try {
            newRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            if (useOpus) {
                newRecorder.setOutputFormat(MediaRecorder.OutputFormat.OGG)
                newRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.OPUS)
                newRecorder.setAudioEncodingBitRate(OPUS_BIT_RATE)
                newRecorder.setAudioSamplingRate(48_000)
            } else {
                newRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                newRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                newRecorder.setAudioEncodingBitRate(AAC_BIT_RATE)
                newRecorder.setAudioSamplingRate(44_100)
            }
            newRecorder.setMaxDuration(maxDurationMs)
            newRecorder.setMaxFileSize(MAX_SOUND_BYTES.toLong())
            newRecorder.setOutputFile(output.absolutePath)
            newRecorder.setOnInfoListener { _, what, _ ->
                if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED ||
                    what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED
                ) {
                    stop()
                }
            }
            newRecorder.prepare()
            newRecorder.start()
            recorder = newRecorder
            activeFile = output
            return output
        } catch (error: Exception) {
            runCatching { newRecorder.reset() }
            runCatching { newRecorder.release() }
            output.delete()
            throw error
        }
    }

    /** Stops and returns the completed file if it meets WhatsApp's basic size bounds. */
    @Synchronized
    fun stop(): File? {
        val current = recorder ?: return null
        val output = activeFile
        recorder = null
        activeFile = null
        return try {
            current.stop()
            output?.takeIf {
                it.isFile && it.length() > MIN_SOUND_BYTES && it.length() <= MAX_SOUND_BYTES
            }
        } catch (_: RuntimeException) {
            output?.delete()
            null
        } finally {
            runCatching { current.reset() }
            current.release()
            if (output != null &&
                (!output.exists() || output.length() <= MIN_SOUND_BYTES || output.length() > MAX_SOUND_BYTES)
            ) {
                output.delete()
            }
        }
    }

    @Synchronized
    fun cancel() {
        val current = recorder
        val output = activeFile
        recorder = null
        activeFile = null
        if (current != null) {
            runCatching { current.stop() }
            runCatching { current.reset() }
            current.release()
        }
        output?.delete()
    }

    @Synchronized
    fun release() = cancel()

    companion object {
        const val DEFAULT_MAX_DURATION_MS = 10_000
        const val MAX_DURATION_MS = 10_000
        const val MAX_SOUND_BYTES = 256 * 1024
        private const val MIN_SOUND_BYTES = 1_024L
        private const val OPUS_BIT_RATE = 32_000
        private const val AAC_BIT_RATE = 64_000
    }
}

/** Plays a voice sticker locally. Call stop() when leaving the screen. */
class VoiceStickerPlayer {
    private var player: MediaPlayer? = null

    @Synchronized
    fun play(file: File, onFinished: (() -> Unit)? = null) {
        stop()
        require(file.isFile && file.length() > 0L) { "Audio file does not exist" }
        val next = MediaPlayer()
        try {
            next.setDataSource(file.absolutePath)
            next.setOnCompletionListener {
                synchronized(this) {
                    if (player === it) {
                        player = null
                        it.release()
                    }
                }
                onFinished?.invoke()
            }
            next.setOnErrorListener { mp, _, _ ->
                synchronized(this) {
                    if (player === mp) player = null
                    mp.release()
                }
                onFinished?.invoke()
                true
            }
            next.prepare()
            player = next
            next.start()
        } catch (error: Exception) {
            next.release()
            throw error
        }
    }

    @Synchronized
    fun stop() {
        val current = player
        player = null
        if (current != null) {
            runCatching { if (current.isPlaying) current.stop() }
            current.release()
        }
    }
}
