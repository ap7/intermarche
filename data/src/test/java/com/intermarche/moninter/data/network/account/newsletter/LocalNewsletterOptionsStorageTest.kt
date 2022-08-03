package com.intermarche.moninter.data.network.account.newsletter

import android.app.Application
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.NewsletterOption
import com.intermarche.moninter.domain.account.NewsletterOptions
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [Build.VERSION_CODES.P])
class LocalNewsletterOptionsStorageTest {

    @Test
    fun should_get_null_when_nothing_is_in_storage() {
        // Given
        val storage = LocalNewsletterOptionsStorage(RuntimeEnvironment.application)

        // When
        val localOptions = storage.localOptions

        // Then
        assertThat(localOptions).isNull()
    }

    @Test
    fun should_get_inserted_value_when_value_was_inserted_in_storage() {
        // Given
        val storage = LocalNewsletterOptionsStorage(RuntimeEnvironment.application)
        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", false)
        val toInsert =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)
        storage.localOptions = toInsert

        // When
        val localOptions = storage.localOptions

        // Then
        assertThat(localOptions).isEqualTo(toInsert)
    }
}
