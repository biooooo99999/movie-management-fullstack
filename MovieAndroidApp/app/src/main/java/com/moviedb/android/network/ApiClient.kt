package com.moviedb.android.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    /**
     * Default IP for Android Emulator connecting to localhost on the host PC.
     * Change this in the app header (or here) to your PC's Wi-Fi IPv4 (e.g. 192.168.1.25)
     * when running on a physical Android phone.
     */
    const val DEFAULT_SERVER_IP = "10.0.2.2"
    const val DEFAULT_PORT = "8080"
    const val DEFAULT_CONTEXT_PATH = "movie-rest-service"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    fun buildBaseUrl(ip: String, port: String, contextPath: String): String {
        val cleanIp = ip.trim().removePrefix("http://").removePrefix("https://").trimEnd('/')
        val cleanPort = port.trim()
        val cleanContext = contextPath.trim().trim('/')
        return if (cleanContext.isEmpty()) {
            "http://$cleanIp:$cleanPort/api/"
        } else {
            "http://$cleanIp:$cleanPort/$cleanContext/api/"
        }
    }

    fun createService(ip: String, port: String, contextPath: String): MovieApiService {
        val baseUrl = buildBaseUrl(ip, port, contextPath)
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MovieApiService::class.java)
    }
}
