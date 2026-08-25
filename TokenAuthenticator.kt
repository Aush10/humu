package com.companion.sheets.di

import android.content.Context
import com.companion.sheets.core.auth.GoogleAuthProvider
import com.companion.sheets.core.auth.storage.TokenStorage
import com.companion.sheets.core.network.AuthInterceptor
import com.companion.sheets.core.network.ExponentialBackoffInterceptor
import com.companion.sheets.core.network.TokenAuthenticator
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideTokenStorage(
        @ApplicationContext context: Context
    ): TokenStorage = TokenStorage(context)

    @Provides
    @Singleton
    fun provideGoogleAuthProvider(
        @ApplicationContext context: Context,
        tokenStorage: TokenStorage
    ): GoogleAuthProvider = GoogleAuthProvider(context, tokenStorage)

    @Provides
    @Singleton
    @Named("GoogleApiOkHttpClient")
    fun provideGoogleApiOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
        backoffInterceptor: ExponentialBackoffInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(backoffInterceptor)
            .authenticator(tokenAuthenticator)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
}