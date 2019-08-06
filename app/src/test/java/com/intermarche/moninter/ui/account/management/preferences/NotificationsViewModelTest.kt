package com.intermarche.moninter.ui.account.management.preferences

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.domain.account.GetOptInsUseCase
import com.intermarche.moninter.domain.account.NewsletterOption
import com.intermarche.moninter.domain.account.NewsletterOptions
import com.intermarche.moninter.domain.account.NoMobilePhoneNumberException
import com.intermarche.moninter.domain.account.OptinStatus
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.ui.account.management.preferences.NotificationsViewModel.Listener
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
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

    private val viewModel: NotificationsViewModel by lazy {
        NotificationsViewModel(getUseCase, updateUseCase, notificationManager)
    }

    @Before
    fun before() {
        ItmSchedulers.initForTests()
    }


    @Test
    fun should_be_loading_with_local_prefs_when_refresh_was_called() {
        // Given

        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val options = NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher)
        given(getUseCase.get(any())).willReturn(Single.just(OptinStatus(
                accountOptins = Optins(email = true, sms = true, mail = true, groupement = true, shareDetails = true),
                newsletterOptions = options
        )))

        // When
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
        val options = NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher)
        given(getUseCase.get(any())).willReturn(Single.just(OptinStatus(
                accountOptins = Optins(email = true, sms = true, mail = true, groupement = true, shareDetails = true),
                newsletterOptions = options
        )))
        given(updateUseCase.set(any())).willReturn(Completable.complete())

        // When
        viewModel.initialize()

        viewModel.form.optinShareDetails = false

        // Then
        verify(updateUseCase, once()).set(argThat { it.accountOptins.shareDetails == false })
        assertThat(viewModel.isLoading.get()).isFalse()
    }

    @Test
    fun should_be_loading_when_update_in_progress() {
        // Given
        val driveInfo = NewsletterOption("driveInfo", true)
        val promo = NewsletterOption("promo", true)
        val voucher = NewsletterOption("voucher", true)
        val options = NewsletterOptions(driveInfo = driveInfo, promo = promo, fid = voucher)
        given(getUseCase.get(any())).willReturn(Single.just(OptinStatus(
                accountOptins = Optins(email = true, sms = true, mail = true, groupement = true, shareDetails = true),
                newsletterOptions = options
        )))
        given(updateUseCase.set(any())).willReturn(Completable.create { /* Infinite loading */ })

        // When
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
        given(getUseCase.get(any())).willReturn(Single.just(
                OptinStatus(
                        accountOptins = Optins(email = false, sms = false, mail = true, shareDetails = true, groupement = true),
                        newsletterOptions = NewsletterOptions(null, null, null)
                )
        ))
        given(updateUseCase.set(any())).willReturn(Completable.error(NoMobilePhoneNumberException()))

        // When
        viewModel.initialize()

        viewModel.form.optinSms = true

        // Then
        assertThat(viewModel.form.optinSms).isFalse()
        verify(listener).onMobilePhoneNumberRequested()
    }

    @Test
    fun should_add_a_warning_when_mobile_notifications_is_active_and_system_will_block_it() {
        // Given
        given(getUseCase.get(any())).willReturn(Single.just(
                OptinStatus(
                        accountOptins = Optins(email = false, sms = false, mail = true, shareDetails = true, groupement = true),
                        newsletterOptions = NewsletterOptions(null, null, null)
                )
        ))
        given(notificationManager.isSystemNotificationEnabled()).willReturn(false)
        given(notificationManager.isNotificationOptin()).willReturn(true)

        // When
        viewModel.initialize()

        // Then
        assertThat(viewModel.form.notificationWarning).isTrue()

    }

    @Test
    fun should_remove_warning_when_mobile_notifications_is_not_active_however_system_still_blocks_it() {
        // Given
        given(getUseCase.get(any())).willReturn(Single.just(
                OptinStatus(
                        accountOptins = Optins(email = false, sms = false, mail = true, shareDetails = true, groupement = true),
                        newsletterOptions = NewsletterOptions(null, null, null)
                )
        ))
        given(notificationManager.isSystemNotificationEnabled()).willReturn(false)
        given(notificationManager.isNotificationOptin()).willReturn(false)

        // When
        viewModel.initialize()

        // Then
        assertThat(viewModel.form.notificationWarning).isFalse()
    }

    @Test
    fun should_update_notification_settings_when_value_changed() {
        given(getUseCase.get(any())).willReturn(Single.just(
                OptinStatus(
                        accountOptins = Optins(email = false, sms = false, mail = true, shareDetails = true, groupement = true),
                        newsletterOptions = NewsletterOptions(null, null, null)
                )
        ))
        given(notificationManager.isSystemNotificationEnabled()).willReturn(true)
        given(notificationManager.isNotificationOptin()).willReturn(false)

        // When
        viewModel.initialize()
        viewModel.form.mobileNotifications = true

        // Then
        verify(notificationManager).setNotificationOptin(eq(true))
    }
}