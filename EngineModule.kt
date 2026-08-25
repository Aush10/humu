package com.companion.sheets.di

import com.companion.sheets.data.remote.api.AppsScriptApi
import com.companion.sheets.data.remote.api.GoogleSheetsApi
import com.companion.sheets.domain.engine.DirectSheetsEngine
import com.companion.sheets.domain.engine.ExecutionEngine
import com.companion.sheets.domain.engine.MacroScriptEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EngineModule {

    private const val GOOGLE_APIS_BASE_URL = "https://sheets.googleapis.com/"
    private const val SCRIPT_APIS_BASE_URL = "https://script.googleapis.com/"

    @Provides
    @Singleton
    fun provideGoogleSheetsApi(
        @Named("GoogleApiOkHttpClient") client: OkHttpClient
    ): GoogleSheetsApi {
        return Retrofit.Builder()
            .baseUrl(GOOGLE_APIS_BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GoogleSheetsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAppsScriptApi(
        @Named("GoogleApiOkHttpClient") client: OkHttpClient
    ): AppsScriptApi {
        return Retrofit.Builder()
            .baseUrl(SCRIPT_APIS_BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(AppsScriptApi::class.java)
    }

    @Provides
    @Singleton
    @Named("DirectEngine")
    fun provideDirectEngine(impl: DirectSheetsEngine): ExecutionEngine = impl

    @Provides
    @Singleton
    @Named("MacroEngine")
    fun provideMacroEngine(impl: MacroScriptEngine): ExecutionEngine = impl
}