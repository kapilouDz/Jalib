package com.kapilou.jalib

import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import java.io.IOException
import java.net.URL
import java.util.concurrent.TimeUnit
import javax.net.ssl.HttpsURLConnection

class DownloaderImpl : Downloader() {
    @Throws(IOException::class, ReCaptchaException::class)
    override fun execute(request: Request): Response {
        val url = URL(request.url())
        val connection = url.openConnection() as HttpsURLConnection
        
        connection.setRequestMethod(request.httpMethod().name)
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        connection.connectTimeout = 30000
        connection.readTimeout = 30000

        request.headers().forEach { (key, value) ->
            connection.setRequestProperty(key, value.joinToString(","))
        }

        if (request.dataToSend() != null) {
            connection.doOutput = true
            connection.outputStream.write(request.dataToSend())
        }

        val responseCode = connection.responseCode
        val inputStream = if (responseCode >= 400) connection.errorStream else connection.inputStream
        
        return Response(
            responseCode,
            connection.responseMessage,
            inputStream?.bufferedReader()?.use { it.readText() } ?: "",
            connection.headerFields.mapValues { it.value.joinToString(",") },
            url.toString()
        )
    }
}
