package com.ssafy.modaba.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.ssafy.modaba.BuildConfig
import com.ssafy.modaba.data.api.AuthApi
import com.ssafy.modaba.data.api.MockAuthApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    private const val BASE_URL = "http://10.0.2.2:8080/"
    private const val PREFS_NAME = "modaba_network"
    private const val KEY_USE_MOCK = "use_mock_api"
    
    private lateinit var tokenManager: TokenManager
    private lateinit var prefs: SharedPreferences
    private lateinit var realAuthApi: AuthApi
    private lateinit var mockAuthApi: AuthApi
    lateinit var authApi: AuthApi
        private set
    
    fun init(context: Context) {
        tokenManager = TokenManager(context.applicationContext)
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        realAuthApi = buildRealAuthApi()
        mockAuthApi = MockAuthApi(tokenManager)
        authApi = if (isMockEnabled()) mockAuthApi else realAuthApi
    }
    
    fun getTokenManager(): TokenManager = tokenManager

    fun isMockEnabled(): Boolean = BuildConfig.DEBUG && prefs.getBoolean(KEY_USE_MOCK, false)

    fun setMockEnabled(enabled: Boolean) {
        if (!BuildConfig.DEBUG) return
        prefs.edit { putBoolean(KEY_USE_MOCK, enabled) }
        authApi = if (enabled) mockAuthApi else realAuthApi
    }

    private fun buildRealAuthApi(): AuthApi {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(
                OkHttpClient.Builder()
                    .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
                    .addInterceptor(AuthInterceptor(tokenManager))
                    .authenticator(TokenAuthenticator(tokenManager) { realAuthApi })
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
    }
}
