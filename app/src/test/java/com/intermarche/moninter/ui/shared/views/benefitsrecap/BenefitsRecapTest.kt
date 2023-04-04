package com.intermarche.moninter.ui.shared.views.benefitsrecap

import android.os.Build
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.cart.loyaltyFixture
import com.intermarche.moninter.domain.cart.valuationsFixtures
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class BenefitsRecapTest {

    @Test
    fun should_shouldDisableItem_when_noFidelityCard() {
        // Given
        val valuations = valuationsFixtures.loyaltyFixture(2.34)
        val userProfile: UserProfile = mock()

        given(userProfile.hasLoyaltyCard()).willReturn(false)

        // When
        val res = mapBenefits(valuations, userProfile)

        // Then

        val loyaltyItem = res.first()
        assertFalse(loyaltyItem.enabled)
    }

    @Test
    fun should_hide_loyalty_for_pro_profile() {
        // Given
        val valuations = valuationsFixtures.loyaltyFixture(2.34)
        val userProfile: UserProfile = mock()
        val account: Account = mock()

        given(account.isPro).willReturn(true)
        given(userProfile.getAccount()).willReturn(account)

        // When
        val res = mapBenefits(valuations, userProfile)

        // Then

        assertFalse(res.any { it.iconRes == R.drawable.ic_cart_loyalty })
    }
}
