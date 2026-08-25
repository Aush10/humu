package com.companion.sheets.core.network

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import kotlin.math.min
import kotlin.math.pow
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

class ExponentialBackoffInterceptor(
    private val maxRetries: Int = 4,
    private val baseDelayMs: Long = 1000L,
    private val maxDelayMs: Long = 16000L
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        var response: Response? = null
        var attempt = 0
        var isSuccess = false

        while (attempt <= maxRetries && !isSuccess) {
            try {
                response?.close()
                response = chain.proceed(request)

                if (response.code == 429 || response.code == 503) {
                    if (attempt == maxRetries) break

                    val retryAfterSeconds = response.header("Retry-After")?.toLongOrNull()
                    val delayMs = if (retryAfterSeconds != null) {
                        retryAfterSeconds * 1000L
                    } else {
                        val exponential = baseDelayMs * (2.0.pow(attempt.toDouble())).toLong()
                        val jitter = (0..250).random()
                        min(exponential + jitter, maxDelayMs)
                    }

                    attempt++
                    runBlocking { delay(delayMs) }
                } else {
                    isSuccess = true
                }
            } catch (e: IOException) {
                if (attempt == maxRetries) throw e
                attempt++
                val delayMs = min(baseDelayMs * (2.0.pow(attempt.toDouble())).toLong(), maxDelayMs)
                runBlocking { delay(delayMs) }
            }
        }

        return response ?: throw IOException("Failed to execute request after $attempt retries.")
    }
}