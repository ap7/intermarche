package com.intermarche.moninter.ui.account.management

import android.content.SharedPreferences
import android.os.Build
import android.view.View
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.ui.account.management.AccountConnectedViewModel.NextActivityType
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AccountConnectedViewModelTest {

    @Rule
    @JvmField
    var instantTaskExecutorRule = InstantTaskExecutorRule()

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var tagManager: TagManager

    @Mock
    lateinit var sharedPreferences: SharedPreferences

    private lateinit var viewModel: AccountConnectedViewModel

    @Before
    fun setup() {
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(sharedPreferences)

        viewModel = AccountConnectedViewModel(userProfile, tagManager)
    }

    @Test
    fun should_show_stickers_entry_when_has_loyalty_card() {
        // Given
        given(userProfile.hasLoyaltyCard()).willReturn(true)

        given(
            sharedPreferences.getBoolean(
                ArgumentMatchers.eq(FeatureFlippingConfig.getFullInvestiId()),
                any()
            )
        ).willReturn(true)

        // When
        viewModel = AccountConnectedViewModel(userProfile, tagManager)

        val res = viewModel.isStickersMenuVisible
        // Then
        assertTrue(res)

        // Opposite
        // Given
        given(userProfile.hasLoyaltyCard()).willReturn(false)

        // When
        viewModel = AccountConnectedViewModel(userProfile, tagManager)

        val res2 = viewModel.isStickersMenuVisible
        // Then
        assertFalse(res2)
    }

    @Test
    fun should_go_to_stickers_activity_when_stickers_clicked() {
        // Given
        val view = Mockito.mock(View::class.java)
        given(view.context).willReturn(RuntimeEnvironment.application)

        // When
        viewModel.onClickStickers(view)

        // Then
        assertEquals(NextActivityType.STICKERS, viewModel.nextActivity.getEventValue())
    }

    @Test
    fun should_send_tag_when_stickers_clicked() {
        // Given
        val view = Mockito.mock(View::class.java)
        given(view.context).willReturn(RuntimeEnvironment.application)

        // When
        viewModel.onClickStickers(view)

        // Then
        verify(tagManager).tagEvent(
            eq(RuntimeEnvironment.application),
            eq("interaction_stickers_enter_rubric"),
            eq("acceder"),
            any()
        )
    }
}
