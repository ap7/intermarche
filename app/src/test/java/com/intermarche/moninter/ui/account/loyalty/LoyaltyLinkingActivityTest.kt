package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.loyalty.BadCardNumberException
import com.intermarche.moninter.domain.loyalty.BadMatchingException
import com.intermarche.moninter.domain.loyalty.CanceledException
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class LoyaltyLinkingActivityTest {

    private lateinit var context: Context

    @Before
    fun before() {
        context = RuntimeEnvironment.application
    }

    @Test
    fun should_map_bad_matching_exception() {
        Truth.assertThat(BadMatchingException("message").toMessage(context)).isEqualTo("message")
    }

    @Test
    fun should_map_canceled_exception() {
        Truth.assertThat(CanceledException().toMessage(context)).isEqualTo("La carte a été résiliée")
    }

    @Test
    fun should_map_bad_card_number_exception() {
        Truth.assertThat(BadCardNumberException().toMessage(context)).isEqualTo("Le numéro de carte est incorrect")
    }

    @Test
    fun should_map_generic_exception() {
        Truth.assertThat(LoyaltyException().toMessage(context)).isEqualTo("La vérification de la carte a échoué")
    }
}
