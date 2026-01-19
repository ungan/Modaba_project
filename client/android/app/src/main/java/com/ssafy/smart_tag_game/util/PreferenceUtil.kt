package com.ssafy.smart_tag_game.util

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

object PreferenceUtil {
    private const val PREF_NAME = "smart_tag_prefs"
    private const val KEY_ACCESS_TOKEN = "access_token"
    private const val KEY_REFRESH_TOKEN = "refresh_token"
    private const val KEY_NICKNAME = "nickname"
    
    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    
    fun saveTokens(context: Context, accessToken: String, refreshToken: String) {
        getPrefs(context).edit {
            putString(KEY_ACCESS_TOKEN, accessToken)
            putString(KEY_REFRESH_TOKEN, refreshToken)
        }
    }
    
    fun getAccessToken(context: Context): String? =
        getPrefs(context).getString(KEY_ACCESS_TOKEN, null)
    
    fun getRefreshToken(context: Context): String? =
        getPrefs(context).getString(KEY_REFRESH_TOKEN, null)
    
    fun saveNickname(context: Context, nickname: String) {
        getPrefs(context).edit { putString(KEY_NICKNAME, nickname) }
    }
    
    fun getNickname(context: Context): String? =
        getPrefs(context).getString(KEY_NICKNAME, null)
    
    fun clearAll(context: Context) {
        getPrefs(context).edit { clear() }
    }
    
    fun isLoggedIn(context: Context): Boolean =
        getAccessToken(context) != null
}
