package com.ssafy.modaba.nfc

import android.content.Context
import kotlin.random.Random

object NfcTestIdStore {
    private const val PREFS_NAME = "nfc_test"
    private const val KEY_THIEF_ID = "thief_id"

    fun getOrCreate(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_THIEF_ID, null)
        if (!existing.isNullOrBlank()) return existing
        val newId = "THIEF-" + Random.nextInt(100000, 1_000_000)
        prefs.edit().putString(KEY_THIEF_ID, newId).apply()
        return newId
    }
}
