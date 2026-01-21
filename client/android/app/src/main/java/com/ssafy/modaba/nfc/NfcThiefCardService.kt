package com.ssafy.modaba.nfc

import android.nfc.cardemulation.HostApduService
import android.os.Bundle

class NfcThiefCardService : HostApduService() {
    override fun processCommandApdu(commandApdu: ByteArray?, extras: Bundle?): ByteArray {
        if (commandApdu == null) return NfcApduUtils.STATUS_FAILED
        return if (commandApdu.contentEquals(NfcApduUtils.SELECT_APDU)) {
            val thiefId = NfcTestIdStore.getOrCreate(this)
            thiefId.toByteArray(Charsets.UTF_8) + NfcApduUtils.STATUS_SUCCESS
        } else {
            NfcApduUtils.STATUS_FAILED
        }
    }

    override fun onDeactivated(reason: Int) {
        // No-op for test mode.
    }
}
