package com.example.musicstream.data.youtube

import android.util.Log
import com.example.musicstream.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object YouTubeMusicClient {

    private const val TAG = "YouTubeMusicClient"

    private const val BASE_URL =
        "https://music.youtube.com"

    private const val SEARCH_URL =
        "$BASE_URL/youtubei/v1/search"

    private const val API_KEY =
        "AIzaSyAO_FJ2SlqU8Q4STEHLGCilw_Y9_11qcW8"

    private const val CLIENT_NAME =
        "WEB_REMIX"

    private const val CLIENT_VERSION =
        "1.20260114.03.00"

    private const val CLIENT_ID =
        "67"

    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) " +
                "Gecko/20100101 Firefox/140.0"

    private const val SONG_FILTER =
        "EgWKAQIIAWoKEAkQBRAKEAMQBA%3D%3D"

    private val httpClient =
        OkHttpClient.Builder()
            .connectTimeout(
                20,
                TimeUnit.SECONDS
            )
            .readTimeout(
                20,
                TimeUnit.SECONDS
            )
            .writeTimeout(
                20,
                TimeUnit.SECONDS
            )
            .build()

    private var continuationToken: String? = null

    suspend fun searchSongs(
        query: String
    ): List<Song> = withContext(Dispatchers.IO) {

        val cleanQuery =
            query.trim()

        if (cleanQuery.isBlank()) {

            continuationToken =
                null

            return@withContext emptyList()
        }

        Log.d(
            TAG,
            "Searching YouTube Music: $cleanQuery"
        )

        val response =
            executeSearch(
                cleanQuery
            )

        Log.d(
            TAG,
            "Response length: ${response.length}"
        )

        val songs =
            mutableListOf<Song>()

        parseObject(
            response,
            songs
        )

        // -----------------------------------------------
        // SAVE CONTINUATION TOKEN
        // -----------------------------------------------

        continuationToken =
            extractContinuationToken(
                JSONObject(response)
            )

        Log.d(
            TAG,
            "===================================="
        )

        Log.d(
            TAG,
            "CONTINUATION TOKEN:"
        )

        Log.d(
            TAG,
            continuationToken ?: "NULL"
        )

        Log.d(
            TAG,
            "===================================="
        )

        Log.d(
            TAG,
            "Continuation token available: ${continuationToken != null}"
        )

        Log.d(
            TAG,
            "Songs parsed: ${songs.size}"
        )

        songs
            .distinctBy {
                it.id
            }
            .sortedByDescending {
                matchScore(
                    cleanQuery,
                    it
                )
            }
            .take(50)
    }

    // =========================================================
// LOAD MORE SEARCH RESULTS
// =========================================================

    // =========================================================
// LOAD MORE SEARCH RESULTS
// =========================================================

    suspend fun loadMoreSongs(): List<Song> =
        withContext(Dispatchers.IO) {

            val token =
                continuationToken

            Log.d(
                TAG,
                "======================================"
            )

            Log.d(
                TAG,
                "LOAD MORE STARTED"
            )

            Log.d(
                TAG,
                "TOKEN = ${token ?: "NULL"}"
            )

            if (
                token.isNullOrBlank()
            ) {

                Log.e(
                    TAG,
                    "NO CONTINUATION TOKEN"
                )

                return@withContext emptyList()
            }


            try {

                val response =
                    executeContinuation(
                        token
                    )

                Log.d(
                    TAG,
                    "CONTINUATION RESPONSE LENGTH = ${response.length}"
                )

                Log.d(
                    TAG,
                    "CONTINUATION RESPONSE = $response"
                )


                val songs =
                    mutableListOf<Song>()

                parseObject(
                    response,
                    songs
                )

                Log.d(
                    TAG,
                    "MORE SONGS PARSED = ${songs.size}"
                )


                // ---------------------------------------------
                // GET NEXT TOKEN
                // ---------------------------------------------

                continuationToken =
                    extractContinuationToken(
                        JSONObject(response)
                    )

                Log.d(
                    TAG,
                    "NEXT TOKEN = ${continuationToken ?: "NULL"}"
                )


                return@withContext songs
                    .distinctBy {
                        it.id
                    }
                    .take(50)

            } catch (
                e: Exception
            ) {

                Log.e(
                    TAG,
                    "LOAD MORE ERROR",
                    e
                )

                return@withContext emptyList()
            }
        }

    private fun executeSearch(
        query: String
    ): String {

        val requestJson =
            JSONObject().apply {

                put(
                    "context",
                    JSONObject().apply {

                        put(
                            "client",
                            JSONObject().apply {

                                put(
                                    "clientName",
                                    CLIENT_NAME
                                )

                                put(
                                    "clientVersion",
                                    CLIENT_VERSION
                                )

                                put(
                                    "clientId",
                                    CLIENT_ID
                                )

                                put(
                                    "hl",
                                    "en"
                                )

                                put(
                                    "gl",
                                    "IN"
                                )

                                put(
                                    "userAgent",
                                    USER_AGENT
                                )
                            }
                        )
                    }
                )

                put(
                    "query",
                    query
                )

                put(
                    "params",
                    SONG_FILTER
                )
            }

        Log.d(
            TAG,
            "Request: $requestJson"
        )

        val body =
            requestJson
                .toString()
                .toRequestBody(
                    "application/json; charset=utf-8"
                        .toMediaType()
                )

        val request =
            Request.Builder()
                .url(
                    "$SEARCH_URL?prettyPrint=false"
                )
                .post(body)
                .header(
                    "Content-Type",
                    "application/json"
                )
                .header(
                    "Accept",
                    "application/json"
                )
                .header(
                    "User-Agent",
                    USER_AGENT
                )
                .header(
                    "Origin",
                    BASE_URL
                )
                .header(
                    "Referer",
                    "$BASE_URL/"
                )
                .header(
                    "X-Goog-Api-Key",
                    API_KEY
                )
                .build()

        httpClient
            .newCall(request)
            .execute()
            .use { response ->

                val text =
                    response.body
                        ?.string()
                        ?: ""

                Log.d(
                    TAG,
                    "HTTP: ${response.code}"
                )

                if (!response.isSuccessful) {

                    Log.e(
                        TAG,
                        "YouTube response: $text"
                    )

                    throw Exception(
                        "YouTube Music HTTP ${response.code}"
                    )
                }

                return text
            }
    }

    // =========================================================
// EXECUTE CONTINUATION REQUEST
// =========================================================

    private fun executeContinuation(
        continuation: String
    ): String {

        val requestJson =
            JSONObject().apply {

                put(
                    "context",
                    JSONObject().apply {

                        put(
                            "client",
                            JSONObject().apply {

                                put(
                                    "clientName",
                                    CLIENT_NAME
                                )

                                put(
                                    "clientVersion",
                                    CLIENT_VERSION
                                )

                                put(
                                    "clientId",
                                    CLIENT_ID
                                )

                                put(
                                    "hl",
                                    "en"
                                )

                                put(
                                    "gl",
                                    "IN"
                                )

                                put(
                                    "userAgent",
                                    USER_AGENT
                                )
                            }
                        )
                    }
                )

                put(
                    "continuation",
                    continuation
                )
            }

        Log.d(
            TAG,
            "Continuation request: $requestJson"
        )

        val body =
            requestJson
                .toString()
                .toRequestBody(
                    "application/json; charset=utf-8"
                        .toMediaType()
                )

        val request =
            Request.Builder()
                .url(
                    "$SEARCH_URL?prettyPrint=false"
                )
                .post(body)
                .header(
                    "Content-Type",
                    "application/json"
                )
                .header(
                    "Accept",
                    "application/json"
                )
                .header(
                    "User-Agent",
                    USER_AGENT
                )
                .header(
                    "Origin",
                    BASE_URL
                )
                .header(
                    "Referer",
                    "$BASE_URL/"
                )
                .header(
                    "X-Goog-Api-Key",
                    API_KEY
                )
                .build()

        httpClient
            .newCall(request)
            .execute()
            .use { response ->

                val text =
                    response.body
                        ?.string()
                        ?: ""

                Log.d(
                    TAG,
                    "Continuation HTTP: ${response.code}"
                )

                if (
                    !response.isSuccessful
                ) {

                    Log.e(
                        TAG,
                        "YouTube continuation response: $text"
                    )

                    throw Exception(
                        "YouTube Music HTTP ${response.code}"
                    )
                }

                return text
            }
    }

    // =========================================================
// CONTINUATION TOKEN
// =========================================================

    // =====================================================
// EXTRACT CONTINUATION TOKEN
// =====================================================

    private fun extractContinuationToken(
        value: Any?
    ): String? {

        when (value) {

            // =================================================
            // JSON OBJECT
            // =================================================

            is JSONObject -> {

                val keys =
                    value.keys()

                while (keys.hasNext()) {

                    val key =
                        keys.next()

                    val child =
                        value.opt(key)


                    // -----------------------------------------
                    // DIRECT CONTINUATION TOKEN
                    // -----------------------------------------

                    if (
                        key == "continuation" &&
                        child is String &&
                        child.isNotBlank()
                    ) {

                        Log.d(
                            TAG,
                            "FOUND CONTINUATION TOKEN"
                        )

                        return child
                    }


                    // -----------------------------------------
                    // NEXT CONTINUATION DATA
                    // -----------------------------------------

                    if (
                        key == "nextContinuationData" &&
                        child is JSONObject
                    ) {

                        val token =
                            child.optString(
                                "continuation",
                                ""
                            )

                        if (
                            token.isNotBlank()
                        ) {

                            Log.d(
                                TAG,
                                "FOUND NEXT CONTINUATION TOKEN"
                            )

                            return token
                        }
                    }


                    // -----------------------------------------
                    // NEXT RADIO CONTINUATION DATA
                    // -----------------------------------------

                    if (
                        key == "nextRadioContinuationData" &&
                        child is JSONObject
                    ) {

                        val token =
                            child.optString(
                                "continuation",
                                ""
                            )

                        if (
                            token.isNotBlank()
                        ) {

                            Log.d(
                                TAG,
                                "FOUND RADIO CONTINUATION TOKEN"
                            )

                            return token
                        }
                    }


                    // -----------------------------------------
                    // RECURSIVE SEARCH
                    // -----------------------------------------

                    val result =
                        extractContinuationToken(
                            child
                        )

                    if (
                        !result.isNullOrBlank()
                    ) {

                        return result
                    }
                }
            }


            // =================================================
            // JSON ARRAY
            // =================================================

            is JSONArray -> {

                for (
                i in 0 until value.length()
                ) {

                    val result =
                        extractContinuationToken(
                            value.opt(i)
                        )

                    if (
                        !result.isNullOrBlank()
                    ) {

                        return result
                    }
                }
            }
        }

        return null
    }


// =========================================================
// FIND CONTINUATION
// =========================================================

    private fun findContinuationToken(
        value: Any?
    ): String? {

        when (value) {

            is JSONObject -> {

                // ---------------------------------------------
                // CONTINUATION COMMAND
                // ---------------------------------------------

                val commands =
                    value.optJSONArray(
                        "continuationCommand"
                    )

                if (
                    commands != null
                ) {

                    for (
                    i in 0 until commands.length()
                    ) {

                        val command =
                            commands.optJSONObject(i)

                        val token =
                            command
                                ?.optString(
                                    "token",
                                    ""
                                )

                        if (
                            !token.isNullOrBlank()
                        ) {

                            return token
                        }
                    }
                }


                // ---------------------------------------------
                // CONTINUATION ENDPOINT
                // ---------------------------------------------

                val continuationEndpoint =
                    value.optJSONObject(
                        "continuationEndpoint"
                    )

                if (
                    continuationEndpoint != null
                ) {

                    val command =
                        continuationEndpoint
                            .optJSONObject(
                                "continuationCommand"
                            )

                    val token =
                        command
                            ?.optString(
                                "token",
                                ""
                            )

                    if (
                        !token.isNullOrBlank()
                    ) {

                        return token
                    }
                }


                // ---------------------------------------------
                // RECURSIVE SEARCH
                // ---------------------------------------------

                val keys =
                    value.keys()

                while (
                    keys.hasNext()
                ) {

                    val key =
                        keys.next()

                    val result =
                        findContinuationToken(
                            value.opt(key)
                        )

                    if (
                        !result.isNullOrBlank()
                    ) {

                        return result
                    }
                }
            }


            is JSONArray -> {

                for (
                i in 0 until value.length()
                ) {

                    val result =
                        findContinuationToken(
                            value.opt(i)
                        )

                    if (
                        !result.isNullOrBlank()
                    ) {

                        return result
                    }
                }
            }
        }

        return null
    }

    // =========================================================
    // RECURSIVE JSON PARSER
    // =========================================================

    private fun parseObject(
        text: String,
        songs: MutableList<Song>
    ) {

        val root =
            JSONObject(text)

        walkJson(
            root,
            songs
        )
    }

    private fun walkJson(
        value: Any?,
        songs: MutableList<Song>
    ) {

        when (value) {

            is JSONObject -> {

                if (
                    value.has(
                        "musicResponsiveListItemRenderer"
                    )
                ) {

                    val renderer =
                        value.optJSONObject(
                            "musicResponsiveListItemRenderer"
                        )

                    if (
                        renderer != null
                    ) {

                        parseMusicRenderer(
                            renderer,
                            songs
                        )
                    }
                }

                if (
                    value.has(
                        "musicTwoRowItemRenderer"
                    )
                ) {

                    val renderer =
                        value.optJSONObject(
                            "musicTwoRowItemRenderer"
                        )

                    if (
                        renderer != null
                    ) {

                        parseTwoRowRenderer(
                            renderer,
                            songs
                        )
                    }
                }

                val keys =
                    value.keys()

                while (
                    keys.hasNext()
                ) {

                    val key =
                        keys.next()

                    val child =
                        value.opt(key)

                    walkJson(
                        child,
                        songs
                    )
                }
            }

            is JSONArray -> {

                for (
                i in 0 until value.length()
                ) {

                    walkJson(
                        value.opt(i),
                        songs
                    )
                }
            }
        }
    }

    // =========================================================
    // MUSIC RESPONSIVE RENDERER
    // =========================================================

    private fun parseMusicRenderer(
        renderer: JSONObject,
        songs: MutableList<Song>
    ) {

        val videoId =
            findVideoIdDeep(
                renderer
            )

        if (
            videoId.isBlank()
        ) {

            Log.d(
                TAG,
                "Renderer has no video ID"
            )

            return
        }

        val title =
            extractColumnText(
                renderer,
                0
            )

        if (
            title.isBlank()
        ) {
            return
        }

        val metadata =
            extractColumnText(
                renderer,
                1
            )

        val pieces =
            metadata
                .split("•")
                .map {
                    it.trim()
                }
                .filter {
                    it.isNotEmpty()
                }

        val artist =
            pieces
                .firstOrNull()
                ?: "Unknown Artist"

        val durationText =
            pieces
                .firstOrNull {
                    Regex(
                        """^\d{1,2}:\d{2}$"""
                    ).matches(it)
                }

        val duration =
            if (
                durationText != null
            ) {
                parseDuration(
                    durationText
                )
            } else {
                0L
            }

        val artwork =
            extractArtwork(
                renderer
            )

        Log.d(
            TAG,
            "SONG: $title | $artist | $videoId"
        )

        songs.add(
            Song(
                id =
                    videoId,

                title =
                    title,

                artist =
                    artist,

                artworkUrl =
                    artwork,

                duration =
                    duration,

                streamable =
                    true,

                genre =
                    null,

                permalink =
                    "https://music.youtube.com/watch?v=$videoId"
            )
        )
    }

    // =========================================================
    // TWO ROW
    // =========================================================

    private fun parseTwoRowRenderer(
        renderer: JSONObject,
        songs: MutableList<Song>
    ) {

        val videoId =
            findVideoIdDeep(
                renderer
            )

        if (
            videoId.isBlank()
        ) {
            return
        }

        val title =
            getRuns(
                renderer.optJSONObject(
                    "title"
                )
            )

        if (
            title.isBlank()
        ) {
            return
        }

        val subtitle =
            getRuns(
                renderer.optJSONObject(
                    "subtitle"
                )
            )

        val artist =
            subtitle
                .split("•")
                .firstOrNull()
                ?.trim()
                ?: "Unknown Artist"

        songs.add(
            Song(
                id =
                    videoId,

                title =
                    title,

                artist =
                    artist,

                artworkUrl =
                    extractArtwork(
                        renderer
                    ),

                duration =
                    0L,

                streamable =
                    true,

                genre =
                    null,

                permalink =
                    "https://music.youtube.com/watch?v=$videoId"
            )
        )
    }

    // =========================================================
    // VIDEO ID
    // =========================================================

    private fun findVideoIdDeep(
        value: Any?
    ): String {

        when (value) {

            is JSONObject -> {

                val direct =
                    value.optString(
                        "videoId",
                        ""
                    )

                if (
                    direct.isNotBlank()
                ) {
                    return direct
                }

                val navigation =
                    value.optJSONObject(
                        "navigationEndpoint"
                    )

                val watch =
                    navigation
                        ?.optJSONObject(
                            "watchEndpoint"
                        )

                val id =
                    watch
                        ?.optString(
                            "videoId",
                            ""
                        )

                if (
                    !id.isNullOrBlank()
                ) {
                    return id
                }

                val keys =
                    value.keys()

                while (
                    keys.hasNext()
                ) {

                    val key =
                        keys.next()

                    val result =
                        findVideoIdDeep(
                            value.opt(key)
                        )

                    if (
                        result.isNotBlank()
                    ) {
                        return result
                    }
                }
            }

            is JSONArray -> {

                for (
                i in 0 until value.length()
                ) {

                    val result =
                        findVideoIdDeep(
                            value.opt(i)
                        )

                    if (
                        result.isNotBlank()
                    ) {
                        return result
                    }
                }
            }
        }

        return ""
    }

    // =========================================================
    // TITLE / ARTIST TEXT
    // =========================================================

    private fun extractColumnText(
        renderer: JSONObject,
        index: Int
    ): String {

        val columns =
            renderer.optJSONArray(
                "flexColumns"
            )
                ?: return ""

        if (
            index >=
            columns.length()
        ) {
            return ""
        }

        val column =
            columns.optJSONObject(
                index
            )
                ?: return ""

        val flexRenderer =
            column.optJSONObject(
                "musicResponsiveListItemFlexColumnRenderer"
            )
                ?: return ""

        return getRuns(
            flexRenderer.optJSONObject(
                "text"
            )
        )
    }

    private fun getRuns(
        text: JSONObject?
    ): String {

        if (
            text == null
        ) {
            return ""
        }

        val runs =
            text.optJSONArray(
                "runs"
            )

        if (
            runs != null
        ) {

            val builder =
                StringBuilder()

            for (
            i in 0 until runs.length()
            ) {

                builder.append(
                    runs
                        .optJSONObject(i)
                        ?.optString(
                            "text",
                            ""
                        )
                        ?: ""
                )
            }

            return builder.toString()
        }

        return text.optString(
            "simpleText",
            ""
        )
    }

    // =========================================================
    // ARTWORK
    // =========================================================

    private fun extractArtwork(
        renderer: JSONObject
    ): String? {

        var result: String? =
            null

        fun scan(
            value: Any?
        ) {

            if (
                result != null
            ) {
                return
            }

            when (value) {

                is JSONObject -> {

                    val thumbnails =
                        value.optJSONArray(
                            "thumbnails"
                        )

                    if (
                        thumbnails != null &&
                        thumbnails.length() > 0
                    ) {

                        result =
                            thumbnails
                                .optJSONObject(
                                    thumbnails.length() - 1
                                )
                                ?.optString(
                                    "url",
                                    null
                                )

                        if (
                            result != null
                        ) {
                            return
                        }
                    }

                    val keys =
                        value.keys()

                    while (
                        keys.hasNext()
                    ) {

                        scan(
                            value.opt(
                                keys.next()
                            )
                        )

                        if (
                            result != null
                        ) {
                            return
                        }
                    }
                }

                is JSONArray -> {

                    for (
                    i in 0 until value.length()
                    ) {

                        scan(
                            value.opt(i)
                        )

                        if (
                            result != null
                        ) {
                            return
                        }
                    }
                }
            }
        }

        scan(
            renderer
        )

        return result
    }

    // =========================================================
    // DURATION
    // =========================================================

    private fun parseDuration(
        value: String
    ): Long {

        return try {

            value
                .split(":")
                .fold(0L) {
                        total,
                        part ->

                    total * 60 +
                            part.toLong()
                }

        } catch (
            e: Exception
        ) {

            0L
        }
    }

    // =========================================================
    // SEARCH RANKING
    // =========================================================

    private fun matchScore(
        query: String,
        song: Song
    ): Int {

        val q =
            normalize(query)

        val title =
            normalize(song.title)

        val artist =
            normalize(song.artist)

        var score =
            0

        if (
            title == q
        ) {
            score += 100000
        }

        if (
            title.startsWith(q)
        ) {
            score += 50000
        }

        if (
            title.contains(q)
        ) {
            score += 30000
        }

        val words =
            q.split(" ")
                .filter {
                    it.isNotBlank()
                }

        for (
        word in words
        ) {

            if (
                title.contains(word)
            ) {
                score += 5000
            }
        }

        if (
            artist.contains(q)
        ) {
            score += 10000
        }

        return score
    }

    private fun normalize(
        value: String
    ): String {

        return value
            .lowercase()
            .replace(
                Regex(
                    "[^\\p{L}\\p{N}\\s]"
                ),
                " "
            )
            .replace(
                Regex(
                    "\\s+"
                ),
                " "
            )
            .trim()
    }
}