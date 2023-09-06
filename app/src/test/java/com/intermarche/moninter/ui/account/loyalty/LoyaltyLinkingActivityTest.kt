package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.ServiceUnavailableException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class LoyaltyLinkingActivityTest {

    private lateinit var context: Context

    @Before
    fun before() {
        context = RuntimeEnvironment.application
    }

    @Test
    fun should_map_bad_matching_exception() {
        Truth.assertThat(LoyaltyException(LoyaltyException.Type.BAD_MATCHING).toMessage())
            .isEqualTo(
                R.string.loyalty_error_dialog_user_info_incorrect_link,
            )
    }

    @Test
    fun should_map_canceled_exception() {
        Truth.assertThat(LoyaltyException(LoyaltyException.Type.CARD_RESILATED).toMessage())
            .isEqualTo(
                R.string.loyalty_error_dialog_card_resiliated,
            )
    }

    @Test
    fun should_map_bad_card_number_exception() {
        Truth.assertThat(LoyaltyException(LoyaltyException.Type.CARD_INVALID).toMessage())
            .isEqualTo(
                R.string.loyalty_error_dialog_invalid_card,
            )
    }

    @Test
    fun should_map_service_unavailable_exception() {
        Truth.assertThat(ServiceUnavailableException().toMessage())
            .isEqualTo(
                R.string.loyalty_error_dialog_verify_msg_unavailable,
            )
    }

    @Test
    fun should_map_generic_exception() {
        Truth.assertThat(Exception().toMessage())
            .isEqualTo(
                R.string.loyalty_error_dialog_general_error,
            )
    }
}
