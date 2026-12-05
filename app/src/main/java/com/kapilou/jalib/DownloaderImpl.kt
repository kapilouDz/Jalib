package com.kapilou.jalib

import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import java.io.IOException
import java.net.URL
import javax.net.ssl.HttpsURLConnection

class DownloaderImpl : Downloader() {
    @Throws(IOException::class, ReCaptchaException::class)
    override fun execute(request: Request): Response {
        val url = URL(request.url())
        val connection = url.openConnection() as HttpsURLConnection
        
        // تعيين نوع الطلب (GET أو POST)
        connection.requestMethod = request.httpMethod().name
        
        // ترويسات المتصفح لتجنب الحظر
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        connection.connectTimeout = 30000
        connection.readTimeout = 30000

        // إضافة ترويسات الطلب
        request.headers()?.forEach { (key, value) ->
            if (key != null && value != null) {
                connection.setRequestProperty(key, value.joinToString(","))
            }
        }

        // إرسال البيانات (إن وجدت)
        if (request.dataToSend() != null) {
            connection.doOutput = true
            connection.outputStream.write(request.dataToSend())
        }

        // قراءة الاستجابة
        val responseCode = connection.responseCode
        val inputStream = if (responseCode >= 400) connection.errorStream else connection.inputStream
        val responseBody = inputStream?.bufferedReader()?.use { it.readText() } ?: ""
        
        // تجهيز ترويسات الاستجابة بالشكل الذي تطلبه المكتبة بالضبط
        val responseHeaders = mutableMapOf<String, List<String>>()
        connection.headerFields.forEach { (key, values) ->
            if (key != null) {
                responseHeaders[key] = values ?: emptyList()
            }
        }

        return Response(
            responseCode,
            connection.responseMessage,
            responseBody,
            responseHeaders,
            url.toString()
        )
    }
}
