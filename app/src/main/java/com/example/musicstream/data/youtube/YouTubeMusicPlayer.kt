package com.example.musicstream.data.youtube

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.stream.AudioStream
import org.schabi.newpipe.extractor.stream.StreamInfo

object YouTubeMusicPlayer {

    private const val TAG =
        "YouTubeMusicPlayer"

    @Volatile
    private var initialized =
        false

    private fun initialize() {

        if (initialized) {
            return
        }

        synchronized(this) {

            if (initialized) {
                return
            }

            NewPipe.init(
                NewPipeDownloader()
            )

            initialized =
                true

            Log.d(
                TAG,
                "NewPipe Extractor initialized"
            )
        }
    }

    suspend fun getAudioUrl(
        videoId: String
    ): String = withContext(
        Dispatchers.IO
    ) {

        require(
            videoId.isNotBlank()
        ) {
            "YouTube video ID is empty"
        }

        initialize()

        val youtubeUrl =
            "https://www.youtube.com/watch?v=$videoId"

        Log.d(
            TAG,
            "Extracting: $youtubeUrl"
        )

        val streamInfo =
            StreamInfo.getInfo(
                youtubeUrl
            )

        val audioStreams =
            streamInfo.audioStreams

        Log.d(
            TAG,
            "Audio streams found: " +
                    audioStreams.size
        )

        if (
            audioStreams.isEmpty()
        ) {

            throw Exception(
                "No audio streams found"
            )
        }

        /*
         * Prefer a stream with the highest
         * average bitrate.
         */
        val bestStream =
            audioStreams
                .filter {
                    it.isUrl
                }
                .maxByOrNull {
                    bitrateScore(it)
                }

        if (
            bestStream == null
        ) {

            throw Exception(
                "No playable audio URL found"
            )
        }

        val audioUrl =
            bestStream.content

        if (
            audioUrl.isBlank()
        ) {

            throw Exception(
                "Audio stream URL is empty"
            )
        }

        Log.d(
            TAG,
            "Selected audio:"
        )

        Log.d(
            TAG,
            "Format = " +
                    "${bestStream.format}"
        )

        Log.d(
            TAG,
            "Codec = " +
                    "${bestStream.codec}"
        )

        Log.d(
            TAG,
            "Bitrate = " +
                    "${bestStream.bitrate}"
        )

        Log.d(
            TAG,
            "Audio URL resolved successfully"
        )

        audioUrl
    }

    private fun bitrateScore(
        stream: AudioStream
    ): Int {

        val bitrate =
            stream.averageBitrate

        if (
            bitrate > 0
        ) {
            return bitrate
        }

        return stream.bitrate
            .coerceAtLeast(0)
    }
}