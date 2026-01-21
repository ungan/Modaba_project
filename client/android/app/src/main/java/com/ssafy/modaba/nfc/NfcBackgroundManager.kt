package com.ssafy.modaba.nfc

import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager

object NfcBackgroundManager {
    private const val PREFS_NAME = "modaba_nfc"
    private const val KEY_BACKGROUND = "background_tagging"
    private const val ALIAS_NAME = "com.ssafy.modaba.app.NfcTagAlias"

    fun isEnabled(context: Context): Boolean {
        return prefs(context).getBoolean(KEY_BACKGROUND, false)
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_BACKGROUND, enabled).apply()
        updateAliasState(context, enabled)
    }

    fun syncAliasState(context: Context) {
        val enabled = prefs(context).getBoolean(KEY_BACKGROUND, false)
        updateAliasState(context, enabled)
    }

    private fun updateAliasState(context: Context, enabled: Boolean) {
        val component = ComponentName(context, ALIAS_NAME)
        val state = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        context.packageManager.setComponentEnabledSetting(
            component,
            state,
            PackageManager.DONT_KILL_APP
        )
    }

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }
}
