package com.example.musicstream.data.youtube

import okhttp3.OkHttpClient
import okhttp3.Request as OkHttpRequest
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import java.io.IOException
import java.util.concurrent.TimeUnit

class NewPipeDownloader : Downloader() {

    private val client =
        OkHttpClient.Builder()
            .connectTimeout(
                20,
                TimeUnit.SECONDS
            )
            .readTimeout(
                30,
                TimeUnit.SECONDS
            )
            .writeTimeout(
                20,
                TimeUnit.SECONDS
            )
            .followRedirects(true)
            .followSslRedirects(true)
            .build()

    override fun execute(
        request: Request
    ): Response {

        val builder =
            OkHttpRequest.Builder()
                .url(
                    request.url()
                )

        /*
         * Apply headers requested by
         * NewPipe Extractor.
         */
        request.headers().forEach {
                (name, values) ->

            values.forEach { value ->

                builder.addHeader(
                    name,
                    value
                )
            }
        }

        /*
         * NewPipe normally provides the
         * required User-Agent itself, but
         * we provide a safe default.
         */
        if (
            request.headers()
                .keys
                .none {
                    it.equals(
                        "User-Agent",
                        ignoreCase = true
                    )
                }
        ) {

            builder.header(
                "User-Agent",
                USER_AGENT
            )
        }

        val method =
            request.httpMethod()

        val data =
            request.dataToSend()

        if (
            method.equals(
                "GET",
                ignoreCase = true
            )
        ) {

            builder.get()

        } else {

            val body =
                data?.let {
                    okhttp3.RequestBody
                        .create(
                            null,
                            it
                        )
                }

            builder.method(
                method,
                body
            )
        }

        client
            .newCall(
                builder.build()
            )
            .execute()
            .use { response ->

                if (
                    response.code == 429
                ) {

                    throw ReCaptchaException(
                        "YouTube requested a verification challenge",
                        request.url()
                    )
                }

                val body =
                    response.body
                        ?.string()
                        ?: ""

                return Response(
                    response.code,
                    response.message,
                    response.headers.toMultimap(),
                    body,
                    response.request.url.toString()
                )
            }
    }

    companion object {

        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 11) " +
                    "AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) " +
                    "Chrome/151.0.0.0 Mobile Safari/537.36"
    }
}