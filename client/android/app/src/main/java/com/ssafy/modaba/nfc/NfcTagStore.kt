package com.ssafy.modaba.nfc

import android.nfc.Tag
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object NfcTagStore {
    private val _tag = MutableStateFlow<Tag?>(null)
    val tag: StateFlow<Tag?> = _tag

    fun update(tag: Tag) {
        _tag.value = tag
    }

    fun clear() {
        _tag.value = null
    }
}
