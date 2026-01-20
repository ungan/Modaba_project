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
    private lateinit var _authApi: AuthApi
    
    val authApi: AuthApi get() = _authApi
    
    fun init(context: Context) {
        tokenManager = TokenManager(context.applicationContext)
        
        val client = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .addInterceptor(AuthInterceptor(tokenManager))
            .authenticator(TokenAuthenticator(tokenManager) { _authApi })
            .connectTimeout(10, TimeUnit.SECONDS)
            .build()
        
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        
        _authApi = retrofit.create(AuthApi::class.java)
    }
    
    fun getTokenManager(): TokenManager = tokenManager
}
