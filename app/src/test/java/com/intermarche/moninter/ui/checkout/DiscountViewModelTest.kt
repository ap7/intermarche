package com.intermarche.moninter.ui.checkout

import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.discount.DiscountCodeRepository
import com.intermarche.moninter.domain.discount.InvalidBenefitCodeException
import com.intermarche.moninter.domain.discount.PaymentBenefit
import com.intermarche.moninter.domain.discount.Type.PERCENTAGE
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.some
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import com.intermarche.moninter.ui.discount.Data as benefitData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class DiscountViewModelTest {

    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var discountRepository: DiscountCodeRepository
    private val benefits = benefitData()

    lateinit var viewModel: DiscountViewModel

    @Before
    fun before() {
        Locale.setDefault(Locale.FRANCE)
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("accessToken", "accountId"))
        viewModel = DiscountViewModel(userProfile = userProfile,
                                      discountCodeRepository = discountRepository,
                                      resources = AndroidResources(RuntimeEnvironment.application),
                                      deliveryType = null,
                                      cartAmount = 15.95,
                                      currentBenefitCode = null,
                                      finalTotalCartAmount = BehaviorSubject.createDefault(60.0))
    }

    @Test
    fun should_filling_discount_input_enable_add_button() {
        // When
        viewModel.onDiscountCodeChanged(3)

        // Then
        assertThat(viewModel.isAddDiscountButtonActive.get()).isTrue()
    }

    @Test
    fun should_emptying_discount_input_disable_add_button() {
        // When
        viewModel.onDiscountCodeChanged(0)

        // Then
        assertThat(viewModel.isAddDiscountButtonActive.get()).isFalse()
    }

    @Test
    fun should_delete_button_be_hidden_first() {
        // Then
        assertThat(viewModel.isDeleteDiscountButtonVisible.get()).isFalse()
    }

    @Test
    fun should_a_successful_discount_code_validation_disable_input() {
        // Given
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(benefits.discountBenefit))
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()

        // Then
        assertThat(viewModel.isTypingEnabled.get()).isFalse()
    }

    @Test
    fun should_a_successful_discount_code_validation_hide_add_button() {
        // Given
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(benefits.discountBenefit))
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()

        // Then
        assertThat(viewModel.isAddDiscountButtonVisible.get()).isFalse()
    }

    @Test
    fun should_a_successful_discount_code_validation_show_delete_button() {
        // Given
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(benefits.discountBenefit))
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()

        // Then
        assertThat(viewModel.isDeleteDiscountButtonVisible.get()).isTrue()
    }

    @Test
    fun should_a_successful_discount_code_validation_show_message() {
        // Given
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(benefits.discountBenefit))
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()

        // Then
        assertThat(viewModel.isValidDiscountMessageVisible.get()).isTrue()
    }

    @Test
    fun should_a_successful_discount_code_validation_clear_errors() {
        // Given
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(benefits.discountBenefit))
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()

        // Then
        assertThat(viewModel.benefitCodeError.get()).isNull()
        assertThat(viewModel.error.get()).isEqualTo(0)
    }

    @Test
    fun should_valid_benefit_emit_value_if_immediate_discount() {
        // Given
        val validImmediateDiscount = benefits.discountBenefit.copy(discountAmount = 7.29, isImmediate = true)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(validImmediateDiscount))
        viewModel.benefitCodeValue.set("benefitCode")
        viewModel.validateDiscountCode()
        // When
        viewModel.validatedAmount.test()
                // Then
                .assertValueAt(0) { it == 7.29 }
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_valid_benefit_emit_value_if_immediate_percent_discount() {
        // Given
        val validImmediateDiscount = benefits.discountBenefit.copy(discountAmount = 10.0, isImmediate = true, type = PERCENTAGE)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(validImmediateDiscount))
        viewModel.benefitCodeValue.set("benefitCode")
        viewModel.validateDiscountCode()
        // When
        viewModel.validatedAmount.test()
                // Then
                .assertValueAt(0) { it == 1.60 }
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_valid_benefit_emit_value_if_immediate_percent_rounded_discount() {
        // Given
        val validImmediateDiscount = benefits.discountBenefit.copy(discountAmount = 50.0, isImmediate = true, type = PERCENTAGE)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(validImmediateDiscount))
        viewModel.benefitCodeValue.set("benefitCode")
        viewModel.validateDiscountCode()
        // When
        viewModel.validatedAmount.test()
                // Then
                .assertValueAt(0) { it == 7.98 }
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_valid_benefit_not_emit_value_if_discount_not_immediate() {
        // Given
        val validNotImmediateDiscount = benefits.discountBenefit.copy(discountAmount = 7.29, isImmediate = false)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(validNotImmediateDiscount))
        viewModel.benefitCodeValue.set("benefitCode")
        viewModel.validateDiscountCode()
        // When
        viewModel.validatedAmount.test()
                // Then
                .assertValueCount(1)
                .assertValueAt(0) { it == .0 }
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_valid_benefit_not_emit_value_if_gift_immediate() {
        // Given
        val validGiftBenefit = benefits.giftBenefit.copy(isImmediate = true)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(validGiftBenefit))
        viewModel.benefitCodeValue.set("benefitCode")
        viewModel.validateDiscountCode()
        // When
        viewModel.validatedAmount.test()
                // Then
                .assertValueCount(1)
                .assertValueAt(0) { it == .0 }
                .assertNotComplete()
                .assertNoErrors()
    }


    @Test
    fun should_valid_benefit_not_emit_value_if_gift_not_mmediate() {
        // Given
        val validGiftBenefit = benefits.giftBenefit.copy(isImmediate = false)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(validGiftBenefit))
        viewModel.benefitCodeValue.set("benefitCode")
        viewModel.validateDiscountCode()
        // When
        viewModel.validatedAmount.test()
                // Then
                .assertValueCount(1)
                .assertValueAt(0) { it == .0 }
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_valid_benefit_emit_payment_benefit() {
        // Given
        val expected = some(benefits.discountBenefit as PaymentBenefit)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(benefits.discountBenefit))
        viewModel.benefitCodeValue.set("benefitCode")
        viewModel.validateDiscountCode()
        // When
        viewModel.benefitCode.test()
                // Then
                .assertValueAt(0) { it.get() == expected.get() }
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_format_valid_gift_benefit_description() {
        // Given
        val giftDescription = "A gift description"
        val giftBenefit = benefits.giftBenefit.copy(description = giftDescription)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(giftBenefit))
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()
        // Then
        assertThat(viewModel.validBenefitMessage.get()).isEqualTo(giftDescription)
    }

    @Test
    fun should_format_valid_immediate_discount_benefit_description() {
        // Given
        val validNotImmediateDiscount = benefits.discountBenefit.copy(discountAmount = 7.29, isImmediate = true)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(validNotImmediateDiscount))
        val expected = "Code de réduction valide : 7,29 € de remise immédiate"
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()
        // Then
        assertThat(viewModel.validBenefitMessage.get()).isEqualTo(expected)
    }

    @Test
    fun should_format_valid_immediate_percent_discount_benefit_description() {
        // Given
        val validNotImmediateDiscount = benefits.discountBenefit.copy(discountAmount = 10.0, isImmediate = true, type = PERCENTAGE)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(validNotImmediateDiscount))
        val expected = "Code de réduction valide : 10% de remise immédiate"
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()
        // Then
        assertThat(viewModel.validBenefitMessage.get()).isEqualTo(expected)
    }

    @Test
    fun should_format_valid_non_immediate_discount_benefit_description() {
        // Given
        val validNotImmediateDiscount = benefits.discountBenefit.copy(discountAmount = 7.29, isImmediate = false)
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.just(validNotImmediateDiscount))
        val expected = "Code de réduction valide : 7,29 € de réduction sur votre prochaine commande sous forme de bon d'achat"
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()
        // Then
        assertThat(viewModel.validBenefitMessage.get()).isEqualTo(expected)
    }

    @Test
    fun should_format_invalid_benefit_description() {
        // Given
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.error(InvalidBenefitCodeException("expiré", "code expiré")))
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()
        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.isTypingEnabled.get()).isTrue()
        assertThat(viewModel.benefitCodeError.get()).isEqualTo("code expiré")
    }

    @Test
    fun should_format_a_general_error_description() {
        // Given
        given(discountRepository.validateDiscountCode(accountId = eq("accountId"),
                                                      discountCode = any(),
                                                      deliveryType = any())).willReturn(Single.error(Exception()))
        viewModel.benefitCodeValue.set("benefitCode")
        // When
        viewModel.validateDiscountCode()
        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.isTypingEnabled.get()).isTrue()
        assertThat(viewModel.error.get()).isEqualTo(R.string.error_unexpected)
    }

    @Test
    fun should_delete_benefit_empty_valid_message() {
        // When
        viewModel.deleteDiscountCode()

        // Then
        assertThat(viewModel.validBenefitMessage.get()).isNull()
    }

    @Test
    fun should_delete_benefit_hide_valid_message() {
        // When
        viewModel.deleteDiscountCode()

        // Then
        assertThat(viewModel.isValidDiscountMessageVisible.get()).isFalse()
    }

    @Test
    fun should_delete_benefit_empty_benefit_code_value() {
        // When
        viewModel.deleteDiscountCode()

        // Then
        assertThat(viewModel.benefitCodeValue.get()).isNull()
    }

    @Test
    fun should_delete_benefit_enable_typing() {
        // When
        viewModel.deleteDiscountCode()

        // Then
        assertThat(viewModel.isTypingEnabled.get()).isTrue()
    }

    @Test
    fun should_delete_benefit_hide_delete_button() {
        // When
        viewModel.deleteDiscountCode()

        // Then
        assertThat(viewModel.isDeleteDiscountButtonVisible.get()).isFalse()
    }

    @Test
    fun should_delete_benefit_show_add_button() {
        // When
        viewModel.deleteDiscountCode()

        // Then
        assertThat(viewModel.isAddDiscountButtonVisible.get()).isTrue()
    }

    @Test
    fun should_delete_benefit_reset_validated_amount() {
        // When
        viewModel.deleteDiscountCode()

        // then
        viewModel.validatedAmount.test()
                .assertValueAt(0) { it == .0 }
    }

    @Test
    fun should_delete_benefit_emit_empty_benefit_code() {
        // When
        viewModel.deleteDiscountCode()

        // then
        viewModel.benefitCode.test()
                .assertValueAt(0) { it == empty<PaymentBenefit>() }
    }


}
