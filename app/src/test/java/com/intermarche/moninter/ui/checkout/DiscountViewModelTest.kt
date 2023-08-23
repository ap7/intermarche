package com.intermarche.moninter.ui.checkout

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.checkout.UseItmReductionsUseCase
import com.intermarche.moninter.domain.discount.BenefitCode
import com.intermarche.moninter.domain.discount.InvalidBenefitCodeException
import com.intermarche.moninter.domain.discount.Type.PERCENTAGE
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.payment.DiscountViewModel
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentCaptor
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.util.Locale
import com.intermarche.moninter.ui.discount.Data as benefitData

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class DiscountViewModelTest {

    @Mock
    lateinit var reductionsUseCase: UseItmReductionsUseCase

    @Mock
    lateinit var sharedPreferences: SharedPreferences
    private val resources = AndroidResources(RuntimeEnvironment.application)

    private val benefits = benefitData()

    lateinit var viewModel: DiscountViewModel

    @Before
    fun before() {
        Locale.setDefault(Locale.FRANCE)
        MockitoAnnotations.initMocks(this)
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(sharedPreferences)

        viewModel =
            DiscountViewModel(reductionsUseCase, AndroidResources(RuntimeEnvironment.application))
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
    fun should_a_successful_discount_code_validation_update_ui() {
        // Given
        val code = "benefitCode"

        given(reductionsUseCase.validateDiscount(code)).willReturn(Single.just(benefits.discountBenefit))

        viewModel.benefitCodeValue.set(code)

        // When
        viewModel.onClickValidateDiscountCode(null)

        // Then
        assertThat(viewModel.isTypingEnabled.get()).isFalse()
        assertThat(viewModel.isAddDiscountButtonVisible.get()).isFalse()
        assertThat(viewModel.isDeleteDiscountButtonVisible.get()).isTrue()
        assertThat(viewModel.isValidDiscountMessageVisible.get()).isTrue()
    }

    @Test
    fun should_valid_benefit_set_payment_benefit() {
        // Given
        val code = "benefit1"
        given(reductionsUseCase.validateDiscount(code)).willReturn(Single.just(benefits.discountBenefit))

        viewModel.benefitCodeValue.set(code)

        // When
        viewModel.onClickValidateDiscountCode(null)

        // Then
        val arg: ArgumentCaptor<BenefitCode> = ArgumentCaptor.forClass(BenefitCode::class.java)
        Mockito.verify(reductionsUseCase).setDiscount(arg.capture())

        Assert.assertEquals(code, arg.value.code)
    }

    @Test
    fun should_format_valid_gift_benefit_description() {
        // Given
        val code = "benefitCode"
        val giftDescription = "A gift description"
        val giftBenefit = benefits.giftBenefit.copy(description = giftDescription)
        given(reductionsUseCase.validateDiscount(code)).willReturn(Single.just(giftBenefit))

        viewModel.benefitCodeValue.set(code)

        // When
        viewModel.onClickValidateDiscountCode(null)

        // Then
        assertThat(viewModel.validBenefitMessage.get()).isEqualTo(giftDescription)
    }

    @Test
    fun should_format_valid_immediate_discount_benefit_description() {
        // Given
        val code = "benefitCode"
        val validImmediateDiscount =
            benefits.discountBenefit.copy(discountAmount = 7.29, isImmediate = true)
        given(reductionsUseCase.validateDiscount(code)).willReturn(
            Single.just(
                validImmediateDiscount,
            ),
        )

        // When
        viewModel.benefitCodeValue.set(code)
        viewModel.onClickValidateDiscountCode(null)

        // Then
        val expected = "Code de réduction valide : 7,29 € de remise immédiate"
        val expectedPt = "Código de desconto válido: 7,29 € de desconto imediato"
        assertThat(viewModel.validBenefitMessage.get()).isIn(listOf(expected, expectedPt))
    }

    @Test
    fun should_format_valid_immediate_percent_discount_benefit_description() {
        // Given
        val code = "benefitCode"
        val validImmediateDiscount = benefits.discountBenefit.copy(
            discountAmount = 10.0,
            isImmediate = true,
            type = PERCENTAGE,
        )
        given(reductionsUseCase.validateDiscount(code)).willReturn(
            Single.just(
                validImmediateDiscount,
            ),
        )

        // When
        viewModel.benefitCodeValue.set(code)
        viewModel.onClickValidateDiscountCode(null)

        // Then
        val expected = "Code de réduction valide : 10% de remise immédiate"
        val expectedPt = "Código de desconto válido: 10% de desconto imediato"
        assertThat(viewModel.validBenefitMessage.get()).isIn(listOf(expected, expectedPt))
    }

    @Test
    fun should_format_valid_non_immediate_discount_benefit_description() {
        // Given
        val code = "benefitCode"
        val validNotImmediateDiscount =
            benefits.discountBenefit.copy(discountAmount = 7.29, isImmediate = false)
        given(reductionsUseCase.validateDiscount(code)).willReturn(
            Single.just(
                validNotImmediateDiscount,
            ),
        )

        // When
        viewModel.benefitCodeValue.set(code)
        viewModel.onClickValidateDiscountCode(null)

        // Then
        val expected =
            "Code de réduction valide : 7,29 € de réduction sur votre prochaine commande sous forme de bon d'achat"
        val expectedPt =
            "Código de desconto válido: 7,29 € de desconto na sua próxima encomenda sob a forma de vale de compras"
        assertThat(viewModel.validBenefitMessage.get()).isIn(listOf(expected, expectedPt))
    }

    @Test
    fun should_format_invalid_benefit_description() {
        // Given
        val code = "benefitCode"
        given(reductionsUseCase.validateDiscount(code)).willReturn(
            Single.error(
                InvalidBenefitCodeException("expiré", "code expiré"),
            ),
        )

        // When
        viewModel.benefitCodeValue.set(code)
        viewModel.onClickValidateDiscountCode(null)

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.isTypingEnabled.get()).isTrue()
        assertThat(viewModel.benefitCodeError.get()).isEqualTo("code expiré")
    }

    @Test
    fun should_format_a_general_error_description() {
        // Given
        val code = "benefitCode"
        given(reductionsUseCase.validateDiscount(code)).willReturn(Single.error(Exception()))

        // When
        viewModel.benefitCodeValue.set(code)
        viewModel.onClickValidateDiscountCode(null)

        // Then
        assertThat(viewModel.isLoading.get()).isFalse()
        assertThat(viewModel.isTypingEnabled.get()).isTrue()
        assertThat(viewModel.error.get()).isEqualTo(R.string.error_unexpected)
    }

    @Test
    fun should_a_successful_discount_code_validation_clear_errors() {
        // Given
        val codeError = "benefitCodeError"
        val codeValid = "benefit1"
        given(reductionsUseCase.validateDiscount(codeError)).willReturn(Single.error(Exception()))
        given(reductionsUseCase.validateDiscount(codeValid)).willReturn(Single.just(benefits.discountBenefit))

        viewModel.benefitCodeValue.set(codeError)
        viewModel.onClickValidateDiscountCode(null)

        // When
        viewModel.benefitCodeValue.set(codeValid)
        viewModel.onClickValidateDiscountCode(null)

        // Then
        assertThat(viewModel.benefitCodeError.get()).isNull()
        assertThat(viewModel.error.get()).isEqualTo(0)
    }

    @Test
    fun should_delete_benefit_empty_valid_message() {
        // When
        viewModel.onClickDeleteDiscountCode(null)

        // Then
        assertThat(viewModel.validBenefitMessage.get()).isNull()
    }

    @Test
    fun should_delete_benefit_hide_valid_message() {
        // When
        viewModel.onClickDeleteDiscountCode(null)

        // Then
        assertThat(viewModel.isValidDiscountMessageVisible.get()).isFalse()
    }

    @Test
    fun should_delete_benefit_empty_benefit_code_value() {
        // When
        viewModel.onClickDeleteDiscountCode(null)

        // Then
        assertThat(viewModel.benefitCodeValue.get()).isNull()
    }

    @Test
    fun should_delete_benefit_enable_typing() {
        // When
        viewModel.onClickDeleteDiscountCode(null)

        // Then
        assertThat(viewModel.isTypingEnabled.get()).isTrue()
    }

    @Test
    fun should_delete_benefit_hide_delete_button() {
        // When
        viewModel.onClickDeleteDiscountCode(null)

        // Then
        assertThat(viewModel.isDeleteDiscountButtonVisible.get()).isFalse()
    }

    @Test
    fun should_delete_benefit_show_add_button() {
        // When
        viewModel.onClickDeleteDiscountCode(null)

        // Then
        assertThat(viewModel.isAddDiscountButtonVisible.get()).isTrue()
    }

    @Test
    fun should_delete_benefit_reset_validated_amount() {
        // When
        viewModel.onClickDeleteDiscountCode(null)

        // Then
        val arg: ArgumentCaptor<BenefitCode?> = ArgumentCaptor.forClass(BenefitCode::class.java)
        Mockito.verify(reductionsUseCase).setDiscount(arg.capture())

        Assert.assertNull(arg.value)
    }
}
