package com.intermarche.moninter.domain.product.details

import android.content.SharedPreferences
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.store.Data.store
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.deepMock
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class GetProductDetailsInteractorTest {

    @Mock private lateinit var repository: ProductDetailsRepository
    @Mock private lateinit var storesManager: UserStoresManager
    @Mock private lateinit var scoreLevelsRepository: ScoreLevelsRepository
    @Mock private lateinit var mockPrefs :SharedPreferences
    private lateinit var interactor: GetProductDetailsInteractor

    private val product = Product(idProduit = "idProduit",
                                  brand = "Tipiak",
                                  type = PU,
                                  label = "label",
                                  conditioning = "conditioning",
                                  benefits = emptyList(),
                                  firstQuantityIncrement = 1,
                                  imageUrl = null,
                                  initialPrice = 12.0,
                                  isCumbersome = true,
                                  maxQuantityIncrementCount = 1,
                                  pricePerUnit = 12.0,
                                  priceUnitLabel = "kg",
                                  privateData = null,
                                  quantityIncrement = 1,
                                  stock = 12,
                                  universeId = 123456,
                                  volume = 12,
                                  pictograms = emptyList(),
                                  shelveId = 12,
                                  familyId = 13,
                                  isAvailableInStore = true,
                                  collector = null,
                                  imageUrls = emptyList(),
                                  idProduitNtf = "")

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mockPrefs)
        interactor = GetProductDetailsInteractor(repository, storesManager, scoreLevelsRepository)
    }

    @Test
    fun should_get_an_error_when_store_is_not_set() {
        // Given
        given(storesManager.getStoreOrError()).willReturn(Single.error(StoreStatusException(UserShouldChoose)))
        given(scoreLevelsRepository.getScoreLevels()).willAnswer{Single.just(emptyList<ScoreLevel>())}
        // When
        val test = interactor.get(product).test()

        // Then
        test.assertError(StoreStatusException::class.java)
    }

    @Test
    fun should_defer_to_repository_when_both_account_store_and_externalId_are_set() {
        // Given
        val productDetails = deepMock<ProductDetails>()
        val myProduct = product.copy(idProduit = "myProductId")
        given(storesManager.getStoreOrError()).willReturn(Single.just(store.copy(id = "myStoreId")))
        given(scoreLevelsRepository.getScoreLevels()).willAnswer{Single.just(emptyList<ScoreLevel>())}
        given(repository.getProductDetails(eq("myStoreId"), eq("myProductId"), eq(false), eq(emptyList()), any(), any()))
                .willReturn(Single.just(Optional(productDetails)))

        // When
        val test = interactor.get(myProduct).test()

        // Then
        test.assertNoErrors()
                .assertComplete()
                .assertValueAt(0) { it === productDetails }
    }
}
