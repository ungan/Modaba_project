package com.ssafy.modaba.data

import android.content.Context
import com.ssafy.modaba.data.api.AuthApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    
    private lateinit var tokenManager: TokenManager
    lateinit var authApi: AuthApi
        private set
    
    fun init(context: Context) {
        tokenManager = TokenManager(context.applicationContext)
        
        authApi = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
                    .addInterceptor(AuthInterceptor(tokenManager))
                    .authenticator(TokenAuthenticator(tokenManager) { authApi })
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
    }
    
    fun getTokenManager(): TokenManager = tokenManager
}
