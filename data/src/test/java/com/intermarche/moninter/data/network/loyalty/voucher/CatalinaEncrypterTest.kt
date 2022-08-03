package com.intermarche.moninter.data.network.loyalty.voucher

import android.app.Application
import android.os.Build
import com.google.common.truth.Truth.assertThat
import javax.crypto.Cipher
import org.junit.Assume.assumeNoException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [Build.VERSION_CODES.P])
class CatalinaEncrypterTest {

    @Before
    fun setup() {
        try {
            Cipher.getInstance("AES/ECB/ZeroBytePadding")
        } catch (e: Exception) {
            // Do not execute this test if the host JVM does not have AES/ECB ciphering method.
            assumeNoException(e)
        }
    }

    @Test
    fun should_cipher_correctly_as_in_spec_when_key_is_128bits() {
        // Given
        val encrypter = CatalinaEncrypter("0123456789abcdef")
        val toEncrypt = "3250390100123456789"

        // When
        val result = encrypter.encrypt(toEncrypt)

        // Then
        assertThat(result).isEqualTo("IXRK5TY8tiVQJebGbOxgoH39is1b6fWlRa6Ofw2YYN8=")
    }
}
