package com.intermarche.moninter.data.network.loyalty.voucher

import android.annotation.SuppressLint
import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

class CatalinaEncrypter(private val key: String) {

    @SuppressLint("GetInstance")
    fun encrypt(data: String) : String {
        val cipher = Cipher.getInstance("AES/ECB/ZeroBytePadding").apply {
            init(Cipher.ENCRYPT_MODE, SecretKeySpec(key.toByteArray(), "AES"))
        }
        val cipheredData = cipher.doFinal(data.toByteArray())
        return Base64.encodeToString(cipheredData, Base64.NO_WRAP)
    }
}