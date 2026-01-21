package com.ssafy.modaba.nfc

object NfcApduUtils {
    // Keep in sync with res/xml/nfc_apdu_service.xml.
    const val AID = "F222222222"

    val SELECT_APDU: ByteArray = buildSelectApdu(AID)
    val STATUS_SUCCESS: ByteArray = byteArrayOf(0x90.toByte(), 0x00.toByte())
    val STATUS_FAILED: ByteArray = byteArrayOf(0x6F.toByte(), 0x00.toByte())

    fun stripStatus(response: ByteArray): ByteArray? {
        if (response.size < 2) return null
        val sw1 = response[response.size - 2]
        val sw2 = response[response.size - 1]
        if (sw1 != 0x90.toByte() || sw2 != 0x00.toByte()) return null
        return response.copyOfRange(0, response.size - 2)
    }

    fun bytesToHex(bytes: ByteArray): String {
        val builder = StringBuilder(bytes.size * 2)
        for (byte in bytes) {
            builder.append(String.format("%02X", byte))
        }
        return builder.toString()
    }

    private fun buildSelectApdu(aid: String): ByteArray {
        val aidBytes = hexToBytes(aid)
        val header = byteArrayOf(0x00, 0xA4.toByte(), 0x04, 0x00, aidBytes.size.toByte())
        return header + aidBytes + 0x00.toByte()
    }

    private fun hexToBytes(hex: String): ByteArray {
        require(hex.length % 2 == 0) { "Hex string must have even length" }
        return ByteArray(hex.length / 2) { index ->
            val start = index * 2
            hex.substring(start, start + 2).toInt(16).toByte()
        }
    }
}
