package com.intermarche.moninter.ui.account.management.preferences

import android.content.SharedPreferences
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.Account.OptOuts
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.domain.account.GetOptInsUseCase
import com.intermarche.moninter.domain.account.NewsletterOption
import com.intermarche.moninter.domain.account.NewsletterOptions
import com.intermarche.moninter.domain.account.NoMobilePhoneNumberException
import com.intermarche.moninter.domain.account.OptinStatus
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.ui.account.management.preferences.NotificationsViewModel.Listener
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.verify

class NotificationsViewModelTest {

    private val updateUseCase: UpdateOptInsUseCase = mock()
    private val getUseCase: GetOptInsUseCase = mock()
    private val notificationManager: MobileNotificationsManager = mock()
    private val mockPreferences = mock<SharedPreferences>()

    private val viewModel: NotificationsViewModel by lazy {
        NotificationsViewModel(getUseCase, updateUseCase, notificationManager, tagManager = mock())
    }

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mockPreferences)
    }

    @Test
    fun should_be_loading_with_local_prefs_when_refresh_was_called() {
        // Given

        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val options =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)
        given(getUseCase.get(any())).willReturn(
            Single.just(
                OptinStatus(
                    accountOptins = Optins(
                        email = false,
                        sms = false,
                        mail = true,
                        groupement = true,
                        emailItm = true,
                        emailPartner = false,
                        smsItm = true,
                        smsPartner = false,
                        shareDetails = true,
                    ),
                    newsletterOptions = options,
                    accountOptOuts = OptOuts(),
                ),
            ),
        )
        viewModel.initialize()
        // Then
        assertThat(viewModel.form.optinMail).isTrue()
        assertThat(viewModel.form.optinSms).isTrue()
        assertThat(viewModel.form.optinEmail).isTrue()
        assertThat(viewModel.form.optinDriveInfo).isTrue()
        assertThat(viewModel.form.optinPromo).isTrue()
        assertThat(viewModel.form.optinFid).isTrue()
        assertThat(viewModel.form.optinShareDetails).isTrue()
        assertThat(viewModel.form.optinDriveInfoTitle).isEqualTo(driveInfo.title)
        assertThat(viewModel.form.optinPromoTitle).isEqualTo(promo.title)
        assertThat(viewModel.form.optinFidTitle).isEqualTo(voucher.title)
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_trigger_an_update_when_switch_value_changed() {
        // Given
        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val options =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)
        given(getUseCase.get(any())).willReturn(
            Single.just(
                OptinStatus(
                    accountOptins = Optins(
                        email = true,
                        sms = true,
                        mail = true,
                        groupement = true,
                        emailItm = false,
                        emailPartner = false,
                        smsItm = false,
                        smsPartner = false,
                        shareDetails = true,
                    ),
                    newsletterOptions = options,
                    accountOptOuts = OptOuts(),
                ),
            ),
        )
        given(updateUseCase.updateUserOptins(any())).willReturn(Completable.complete())

        // When
        viewModel.initialize()

        viewModel.form.optinShareDetails = false

        // Then
        verify(
            updateUseCase,
            once(),
        ).updateUserOptins(argThat { it.accountOptins.shareDetails == false })
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_be_loading_when_update_in_progress() {
        // Given
        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val options =
            NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher, storeNews = null)
        given(getUseCase.get(any())).willReturn(
            Single.just(
                OptinStatus(
                    accountOptins = Optins(
                        email = true,
                        sms = true,
                        mail = true,
                        groupement = true,
                        emailItm = false,
                        emailPartner = false,
                        smsItm = false,
                        smsPartner = false,
                        shareDetails = true,
                    ),
                    newsletterOptions = options,
                    accountOptOuts = OptOuts(),
                ),
            ),
        )
        given(updateUseCase.updateUserOptins(any())).willReturn(
            Completable.create { /* Infinite loading */ },
        )
        viewModel.initialize()
        viewModel.form.optinShareDetails = false

        // Then
        assertThat(viewModel.isLoading.get()).isTrue()
    }

    @Test
    fun should_request_new_phone_number_when_user_phone_is_not_mobile_and_sms_optin_was_activated() {
        // Given
        val listener = mock<Listener>()
        viewModel.listener = listener
        given(getUseCase.get(any())).willReturn(
            Single.just(
                OptinStatus(
                    accountOptins = Optins(
                        email = false,
                        sms = false,
                        mail = true,
                        shareDetails = true,
                        groupement = true,
                        emailItm = false,
                        emailPartner = false,
                        smsItm = false,
                        smsPartner = false,
                    ),
                    newsletterOptions = NewsletterOptions(null, null, null, storeNews = null),
                    accountOptOuts = OptOuts(),
                ),
            ),
        )
        given(updateUseCase.updateUserOptins(any())).willReturn(
            Completable.error(
                NoMobilePhoneNumberException(),
            ),
        )

        // When
        viewModel.initialize()

        viewModel.form.optinSms = true

        // Then
        assertThat(viewModel.form.optinSms).isFalse()
        verify(listener).onMobilePhoneNumberRequested()
    }

    @Test
    fun `should_disable_mobile_notifs_when_system_notifs_are_disabled`() {
        // Given
        given(getUseCase.get(any())).willReturn(
            Single.just(
                OptinStatus(
                    accountOptins = Optins(
                        email = false,
                        sms = false,
                        mail = true,
                        shareDetails = true,
                        groupement = true,
                        emailItm = false,
                        emailPartner = false,
                        smsItm = false,
                        smsPartner = false,
                    ),
                    newsletterOptions = NewsletterOptions(null, null, null, storeNews = null),
                    accountOptOuts = OptOuts(),
                ),
            ),
        )
        given(notificationManager.isSystemNotificationEnabled()).willReturn(false)

        // When
        viewModel.initialize()

        // Then
        assertThat(viewModel.form.mobileNotifications).isFalse()
    }

    @Test
    fun `should_enable_mobile_notifs_when_system_notifs_are_enabled`() {
        // Given
        given(getUseCase.get(any())).willReturn(
            Single.just(
                OptinStatus(
                    accountOptins = Optins(
                        email = false,
                        sms = false,
                        mail = true,
                        shareDetails = true,
                        groupement = true,
                        emailItm = false,
                        emailPartner = false,
                        smsItm = false,
                        smsPartner = false,
                    ),
                    newsletterOptions = NewsletterOptions(null, null, null, storeNews = null),
                    accountOptOuts = OptOuts(),
                ),
            ),
        )
        given(notificationManager.isSystemNotificationEnabled()).willReturn(true)

        // When
        viewModel.initialize()

        // Then
        assertThat(viewModel.form.mobileNotifications).isTrue()
    }
}
