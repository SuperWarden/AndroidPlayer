package com.rcode.player.lesson14.network

import com.rcode.player.lesson09.Track
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object Network {
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", ".")
                    .build()
            )
        }
        .build()

    val iTunes: ITunesApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://itunes.apple.com/")
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ITunesApi::class.java)
    }

    suspend fun searchTracks(query: String): List<Track> {
        val us = iTunes.search(query, country = "US").results.mapNotNull { it.toTrack() }
        if (us.isNotEmpty()) return us;
        return iTunes.search(query, country = "RU").results.mapNotNull { it.toTrack() }
    }
}