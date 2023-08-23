package com.intermarche.moninter.ui.account.management.discount

import android.content.Context
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.discount.Type.AMOUNT
import com.intermarche.moninter.domain.discount.Type.PERCENTAGE
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.ZonedDateTime
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AccountDiscountCodeViewModelTest {

    private val context: Context by lazy {
        RuntimeEnvironment.application
    }

    @Before
    fun setUp() {
        Locale.setDefault(Locale.FRANCE)
    }

    @Test
    fun should_get_correct_reduction_text_when_benefit_is_discount_with_minimum() {
        // Given
        val amount = 5.0
        val minCartAmount = 70.0
        val startDate = ZonedDateTime.of(2019, 1, 1, 12, 0, 1, 1, ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(2019, 1, 2, 12, 0, 1, 0, ZONE_ID_PARIS)
        val viewModel = AccountDiscountCodeViewModel(
            discount(
                code = "BENEFIT1",
                amount = amount,
                minCartAmount = minCartAmount,
                isImmediate = true,
                startDate = startDate,
                endDate = endDate,
            ),
            {},
        )

        // When
        val title = viewModel.getTitle(context)
        val appPeriod = viewModel.getApplicationPeriod(context)

        // Then
        assertThat(title).isIn(
            listOf(
                "5 € de remise immédiate à partir de 70 € d'achat",
                "5 € de desconto imediato a partir de 70 € em compras",
            ),
        )
        assertThat(appPeriod).isIn(
            listOf(
                "du 01/01/2019 au 02/01/2019",
                "de 01/01/2019 a 02/01/2019",
            ),
        )
    }

    @Test
    fun should_get_correct_reduction_text_when_benefit_is_discount_without_minimum() {
        // Given
        val amount = 5.0
        val minCartAmount = 0.0
        val startDate = null
        val endDate = null
        val isImmediate = true
        val viewModel = AccountDiscountCodeViewModel(
            discount(
                code = "BENEFIT1",
                amount = amount,
                minCartAmount = minCartAmount,
                isImmediate = isImmediate,
                startDate = startDate,
                endDate = endDate,
            ),
            {},
        )

        // When
        val title = viewModel.getTitle(context)
        val appPeriod = viewModel.getApplicationPeriod(context)

        // Then
        assertThat(title).isIn(listOf("5 € de remise immédiate", "5 € de desconto imediato"))
        assertThat(appPeriod).isNull()
    }

    @Test
    fun should_get_correct_reduction_text_when_benefit_is_percentage_with_minimum() {
        // Given
        val amount = 5.0
        val minCartAmount = 10.0
        val startDate = ZonedDateTime.of(2019, 1, 1, 12, 0, 1, 1, ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(2019, 1, 2, 12, 0, 1, 0, ZONE_ID_PARIS)
        val viewModel = AccountDiscountCodeViewModel(
            discount(
                type = PERCENTAGE,
                code = "BENEFIT1",
                amount = amount,
                minCartAmount = minCartAmount,
                isImmediate = true,
                startDate = startDate,
                endDate = endDate,
            ),
            {},
        )

        // When
        val title = viewModel.getTitle(context)
        val appPeriod = viewModel.getApplicationPeriod(context)

        // Then
        assertThat(title).isIn(
            listOf(
                "5% de remise immédiate à partir de 10 € d'achat",
                "5% de desconto imediato a partir de 10 € em compras",
            ),
        )
        assertThat(appPeriod).isIn(
            listOf(
                "du 01/01/2019 au 02/01/2019",
                "de 01/01/2019 a 02/01/2019",
            ),
        )
    }

    @Test
    fun should_get_correct_reduction_text_when_benefit_is_deferred() {
        // Given
        val amount = 5.0
        val minCartAmount = 10.0
        val startDate = ZonedDateTime.of(2019, 1, 1, 12, 0, 1, 1, ZONE_ID_PARIS)
        val endDate = ZonedDateTime.of(2019, 1, 2, 12, 0, 1, 0, ZONE_ID_PARIS)
        val isImmediate = false
        val viewModel = AccountDiscountCodeViewModel(
            discount(
                type = AMOUNT,
                code = "BENEFIT1",
                amount = amount,
                minCartAmount = minCartAmount,
                isImmediate = isImmediate,
                startDate = startDate,
                endDate = endDate,
            ),
            {},
        )

        // When
        val title = viewModel.getTitle(context)
        val appPeriod = viewModel.getApplicationPeriod(context)

        // Then
        val expectedTitle = "5 € de réduction sous forme de bon d'achat à partir de" +
            " 10 € d'achats sur votre prochaine commande"
        val exepectedPrTitle =
            "5 € de desconto sob a forma de vale de compras a partir de 10 € em compras na sua próxima encomenda"
        assertThat(title).isIn(listOf(expectedTitle, exepectedPrTitle))
        assertThat(appPeriod).isIn(
            listOf(
                "du 01/01/2019 au 02/01/2019",
                "de 01/01/2019 a 02/01/2019",
            ),
        )
    }
}
