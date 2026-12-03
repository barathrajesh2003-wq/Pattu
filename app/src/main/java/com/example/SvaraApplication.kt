package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.MusicRepository
import com.example.data.local.SvaraDatabase
import com.example.data.offline.OfflineDownloadManager
import com.example.data.remote.GitHubApiService
import com.example.data.remote.MusicApiService
import com.example.playback.PlaybackController
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class SvaraApplication : Application() {

    lateinit var database: SvaraDatabase
        private set
    lateinit var downloadManager: OfflineDownloadManager
        private set
    lateinit var musicRepository: MusicRepository
        private set
    lateinit var playbackController: PlaybackController
        private set

    override fun onCreate() {
        super.onCreate()

        database = Room.databaseBuilder(
            applicationContext,
            SvaraDatabase::class.java,
            "svara_offline_vault.db"
        ).build()

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val itunesRetrofit = Retrofit.Builder()
            .baseUrl("https://itunes.apple.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        val githubRetrofit = Retrofit.Builder()
            .baseUrl("https://api.github.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        val apiService = itunesRetrofit.create(MusicApiService::class.java)
        val gitHubApiService = githubRetrofit.create(GitHubApiService::class.java)

        downloadManager = OfflineDownloadManager(
            context = applicationContext,
            okHttpClient = okHttpClient,
            trackDao = database.trackDao()
        )
        musicRepository = MusicRepository(
            apiService = apiService,
            gitHubApiService = gitHubApiService,
            trackDao = database.trackDao()
        )
        playbackController = PlaybackController(applicationContext)
        playbackController.connect()
    }
}
