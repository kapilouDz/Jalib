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
        
        // إصلاح الخطأ الأول: تمرير الطلب كاملاً بدلاً من name
        connection.requestMethod = request.httpMethod().toString()
        
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
        connection.setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        connection.connectTimeout = 30000
        connection.readTimeout = 30000

        // إصلاح الخطأ الثاني: التعامل مع الترويسات (Headers)
        val headers = request.headers()
        if (headers != null) {
            for ((key, value) in headers) {
                if (key != null && value != null) {
                    connection.setRequestProperty(key, value.joinToString(","))
                }
            }
        }

        if (request.dataToSend() != null) {
            connection.doOutput = true
            connection.outputStream.write(request.dataToSend())
        }

        val responseCode = connection.responseCode
        val inputStream = if (responseCode >= 400) connection.errorStream else connection.inputStream
        
        // إصلاح الخطأ الثالث: التعامل مع ترويسات الاستجابة (Response Headers)
        // إصلاح الخطأ الثالث: التعامل مع ترويسات الاستجابة (Response Headers)
val responseHeaders = mutableMapOf<String, List<String>>()
connection.headerFields.forEach { (key, values) ->
    if (key != null && values != null) {
        responseHeaders[key] = values.toList() // <--- هذا هو التعديل المهم
    }
}

return Response(
    responseCode,
    connection.responseMessage,
    inputStream?.bufferedReader()?.use { it.readText() } ?: "",
    responseHeaders, // <--- تمرير الخريطة التي تحتوي على List
    url.toString()
)
