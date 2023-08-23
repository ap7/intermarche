package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.store.delivery.DeliveryMethod
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.Data
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ClosedRayonAlertDialogViewModelTest {
    lateinit var androidResources: AndroidResources
    lateinit var context: Context
    lateinit var rayonsLabelsOne: List<String>
    lateinit var rayonsLabelTwo: List<String>
    lateinit var rayonsLabelThree: List<String>
    lateinit var oneItemList: List<Item>
    lateinit var twoItemList: List<Item>

    var mainViewModel = mock(DeliveryMethodsMainViewModel::class.java)

    @Before
    fun setup() {
        context = RuntimeEnvironment.application

        androidResources = AndroidResources(context)
        val product = Data().domain.product
        rayonsLabelsOne = listOf<String>("pain")
        rayonsLabelTwo = listOf<String>("pain", "poisson")
        rayonsLabelThree = listOf("pain", "poisson", "viande")
        oneItemList = listOf<Item>(
            Item(
                product = product.copy(idProduit = "1", isCumbersome = false),
                quantityIncrementCount = 3,
                acceptsSubstitution = product.isSubstitutable,
                isSynced = true,
            ),
        )
        twoItemList = listOf(
            Item(
                product = product.copy(idProduit = "1", isCumbersome = false),
                quantityIncrementCount = 3,
                acceptsSubstitution = product.isSubstitutable,
                isSynced = true,
            ),
            Item(
                product = product.copy(idProduit = "2", isCumbersome = true),
                quantityIncrementCount = 2,
                acceptsSubstitution = product.isSubstitutable,
                isSynced = true,
            ),
        )
    }

    private fun buildTimeSlot(rayonsLabels: List<String>): DeliveryMethod.TimeSlot {
        val start = ZonedDateTime.now().withDayOfYear(1)
            .withYear(2018)
            .withHour(17)
            .withMinute(0)

        return DeliveryMethod.TimeSlot(
            start = start,
            end = start.plusHours(2),
            id = 40058,
            fees = 0.0,
            type = DeliveryMethod.TimeSlot.PeriodType.NORMAL,
            status = DeliveryMethod.TimeSlot.Status.AVAILABLE,
            freeShipping = true,
            rayonTimeSlots = rayonsLabels.map {
                DeliveryMethod.RayonTimeSlot(
                    id = 1,
                    labelRayon = it,
                    productsIds = null,
                    open = null,
                )
            },
        )
    }

    @Test
    fun should_show_one_product_one_rayon_when_one_product() {
        // Given
        given(mainViewModel.selectedSlot).willReturn(buildTimeSlot(rayonsLabelsOne))
        given(mainViewModel.getClosedRayonItems()).willReturn(oneItemList)

        // When
        val viewModel = ClosedRayonAlertDialogViewModel(mainViewModel = mainViewModel)

        // Then
        Truth.assertThat(viewModel.setupTitle(context))
            .contains(if (BuildConfig.FLAVOR == "fr") "Un produit" else "Um produto")
        Truth.assertThat(viewModel.setupTitle(context))
            .contains(if (BuildConfig.FLAVOR == "fr") "du rayon" else "secção")
    }

    @Test
    fun should_show_many_product_one_rayon_when_many_product_one_rayon() {
        // Given
        given(mainViewModel.selectedSlot).willReturn(buildTimeSlot(rayonsLabelsOne))
        given(mainViewModel.getClosedRayonItems()).willReturn(twoItemList)
        val viewModel = ClosedRayonAlertDialogViewModel(mainViewModel = mainViewModel)

        // Then
        Truth.assertThat(viewModel.setupTitle(context))
            .contains(if (BuildConfig.FLAVOR == "fr") "Des produits" else "produtos")
        Truth.assertThat(viewModel.setupTitle(context))
            .contains(if (BuildConfig.FLAVOR == "fr") "du rayon" else "secção")
    }

    @Test
    fun should_show_many_product_many_rayon_when_many_product_many_rayon() {
        // Given
        given(mainViewModel.selectedSlot).willReturn(buildTimeSlot(rayonsLabelTwo))
        given(mainViewModel.getClosedRayonItems()).willReturn(twoItemList)
        val viewModel = ClosedRayonAlertDialogViewModel(mainViewModel = mainViewModel)

        // Then
        Truth.assertThat(viewModel.setupTitle(context))
            .contains(if (BuildConfig.FLAVOR == "fr") "Des produits" else "produtos")
        Truth.assertThat(viewModel.setupTitle(context))
            .contains(if (BuildConfig.FLAVOR == "fr") "des rayon" else "secções")
        Truth.assertThat(viewModel.setupTitle(context)).contains("pain et poisson")
    }

    @Test
    fun should_show_many_product_many_rayon_when_many_product_many_rayon_labels() {
        // Given
        given(mainViewModel.selectedSlot).willReturn(buildTimeSlot(rayonsLabelThree))
        given(mainViewModel.getClosedRayonItems()).willReturn(twoItemList)
        val viewModel = ClosedRayonAlertDialogViewModel(mainViewModel = mainViewModel)

        // Then
        Truth.assertThat(viewModel.setupTitle(context))
            .contains(if (BuildConfig.FLAVOR == "fr") "Des produits" else "produtos")
        Truth.assertThat(viewModel.setupTitle(context))
            .contains(if (BuildConfig.FLAVOR == "fr") "des rayon" else "secções")
        Truth.assertThat(viewModel.setupTitle(context)).contains("pain, poisson et viande")
    }
}
