package com.intermarche.moninter.ui.checkout.delivery

import android.content.Context
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.delivery.ClosedRayonAlertDialogViewModel
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ClosedRayonAlertDialogViewModelTest {
    lateinit var androidResources: AndroidResources
    lateinit var context: Context
    lateinit var rayonsLabelsOne: List<String>
    lateinit var rayonsLabelTwo: List<String>
    lateinit var rayonsLabelThree: List<String>
    lateinit var oneItemList: List<ShoppingCart.Item>
    lateinit var twoItemList: List<ShoppingCart.Item>

    @Before
    fun setup() {
        context = RuntimeEnvironment.application

        androidResources = AndroidResources(context)
        val product = Product(idProduit = "3571492480009",
                              brand = "labeyrie",
                              label = "Saumon fumé BIO",
                              conditioning = "La barquette de 4 tranches ",
                              volume = 130,
                              initialPrice = 7.43,
                              pricePerUnit = 7.43,
                              firstQuantityIncrement = 1,
                              quantityIncrement = 1,
                              maxQuantityIncrementCount = 99,
                              stock = 500,
                              isSubstitutable = true,
                              type = PU,
                              priceUnitLabel = "€/Kilo",
                              isCumbersome = false,
                              imageUrl = "http://stub-recherche-produits.int.poc.itm-red.digitas.fr/produits/images?image=3571492480009.jpg",
                              privateData = "private data",
                              benefits = emptyList(),
                              universeId = 12,
                              pictograms = emptyList(),
                              familyId = 1,
                              shelveId = 35,
                              isAvailableInStore = true,
                              collector = null,
                              imageUrls = emptyList(),
                              idProduitNtf = "",
                              isPresentAlcoholProduct = false)

        rayonsLabelsOne = listOf<String>("pain")
        rayonsLabelTwo = listOf<String>("pain", "poisson")
        rayonsLabelThree = listOf<String>("pain", "poisson", "viande")
        oneItemList = listOf<ShoppingCart.Item>(Item(product = product.copy(idProduit = "1", isCumbersome = false), quantityIncrementCount = 3, acceptsSubstitution = product.isSubstitutable, isSynced = true))
        twoItemList = listOf(ShoppingCart.Item(product = product.copy(idProduit = "1", isCumbersome = false), quantityIncrementCount = 3, acceptsSubstitution = product.isSubstitutable, isSynced = true),
                             ShoppingCart.Item(product = product.copy(idProduit = "2", isCumbersome = true), quantityIncrementCount = 2, acceptsSubstitution = product.isSubstitutable, isSynced = true))
    }

    @Test
    fun should_show_one_product_one_rayon_when_one_product() {
        // Given
        val viewModel = ClosedRayonAlertDialogViewModel(resources = androidResources, context = context, onDialogClickListener = mock(), rayonsLabel = rayonsLabelsOne, items = oneItemList, selectedSlot = mock())

        //Then
        Truth.assertThat(viewModel.setupTitle()).contains("Un produit")
        Truth.assertThat(viewModel.setupTitle()).contains("du rayon")
    }

    @Test
    fun should_show_many_product_one_rayon_when_many_product_one_rayon() {
        // Given
        val viewModel = ClosedRayonAlertDialogViewModel(resources = androidResources, context = context, onDialogClickListener = mock(), rayonsLabel = rayonsLabelsOne, items = twoItemList, selectedSlot = mock())

        //Then
        Truth.assertThat(viewModel.setupTitle()).contains("Des produits")
        Truth.assertThat(viewModel.setupTitle()).contains("du rayon")
    }

    @Test
    fun should_show_many_product_many_rayon_when_many_product_many_rayon() {
        // Given
        val viewModel = ClosedRayonAlertDialogViewModel(resources = androidResources, context = context, onDialogClickListener = mock(), rayonsLabel = rayonsLabelTwo, items = twoItemList, selectedSlot = mock())

        //Then
        Truth.assertThat(viewModel.setupTitle()).contains("Des produits")
        Truth.assertThat(viewModel.setupTitle()).contains("des rayon")
        Truth.assertThat(viewModel.setupTitle()).contains("pain et poisson")
    }

    @Test
    fun should_show_many_product_many_rayon_when_many_product_many_rayon_labels() {
        // Given
        val viewModel = ClosedRayonAlertDialogViewModel(resources = androidResources, context = context, onDialogClickListener = mock(), rayonsLabel = rayonsLabelThree, items = twoItemList, selectedSlot = mock())

        //Then
        Truth.assertThat(viewModel.setupTitle()).contains("Des produits")
        Truth.assertThat(viewModel.setupTitle()).contains("des rayon")
        Truth.assertThat(viewModel.setupTitle()).contains("pain , poisson et viande")
    }

}
