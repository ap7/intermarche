package com.intermarche.moninter.domain.store.shop


import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.Data
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.ShopCategory
import com.intermarche.moninter.domain.store.Data.store
import com.intermarche.moninter.domain.store.shop.Shop.ShopImg
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class GetProductsByCategoryUseCaseTest {

    @Mock lateinit var shopRepository: ShopRepository
    @Mock lateinit var storesManager: UserStoresManager

    val data = Data()

    lateinit var getProductsByCategoryUseCase: GetProductsByCategoryUseCase

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        getProductsByCategoryUseCase = GetProductsByCategoryUseCase(shopRepository, storesManager)

    }

    @Ignore("While pagination is not available server side")
    @Test
    fun should_return_default_pageAll_and_totalCount_when_first_page_and_default_page_and_size_less_default() {
        //Given
        val shop = shop.copy(defaultCategoryProducts = listOf(data.puProduct))
        val lastTotalCountProduct = 0
        val query = query.copy(shopCategory = shopCategoryMain, pageIndex = 1)
        val expected = productList.copy(lastPageIndex = 1, totalCount = 1)
        //When
        val test = getProductsByCategoryUseCase.execute(query).test()
        //Then
        val result = test.assertNoErrors()
                .assertValueCount(1)
                .values()[0]

        Truth.assertThat(result.products).isEqualTo(expected.products)
        Truth.assertThat(result.lastPageIndex).isEqualTo(expected.lastPageIndex)
        Truth.assertThat(result.totalCount).isEqualTo(expected.totalCount)

    }

    @Ignore("While pagination is not available server side")
    @Test
    fun should_return_default_pageAll_and_totalCountPlus1_when_first_page_and_default_page_and_size_is_default() {
        //Given
        val listProducts = listOf(data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct)
        val shop = shop.copy(defaultCategoryProducts = listProducts)
        val lastTotalCountProduct = 0
        val query = query.copy(shopCategory = shopCategoryMain, pageIndex = 1)
        val expected = productList.copy(products = listProducts, lastPageIndex = 1, totalCount = 21)
        //When
        val test = getProductsByCategoryUseCase.execute(query).test()
        //Then
        val result = test.assertNoErrors()
                .assertValueCount(1)
                .values()[0]

        Truth.assertThat(result.products).isEqualTo(expected.products)
        Truth.assertThat(result.lastPageIndex).isEqualTo(expected.lastPageIndex)
        Truth.assertThat(result.totalCount).isEqualTo(expected.totalCount)

    }

    @Test
    fun should_return_second_page_default_all_when_second_page_and_default_page() {
        //Given
        val listProducts = listOf(data.pviProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct)
        val listProductsThatShouldNotBeReturned = listOf(data.puProduct)
        val shop = shop.copy(defaultCategoryProducts = listProductsThatShouldNotBeReturned)
        val lastTotalCountProduct = 21
        val query = query.copy(shopCategory = shopCategoryMain, pageIndex = 2)
        val expected = productList.copy(products = listProducts, lastPageIndex = 2, totalCount = 41)
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(shopRepository.getProductsByCategory(any(), any())).willReturn(Single.just(expected))
        //When
        val test = getProductsByCategoryUseCase.execute(query).test()
        //Then
        val result = test.assertNoErrors()
                .assertValueCount(1)
                .values()[0]

        Truth.assertThat(result.products).isEqualTo(expected.products)
        Truth.assertThat(result.lastPageIndex).isEqualTo(expected.lastPageIndex)
        Truth.assertThat(result.totalCount).isEqualTo(expected.totalCount)

    }

    @Test
    fun should_return_page_drink_when_drink_page() {
        //Given
        val listProducts = listOf(data.pviProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct, data.puProduct)
        val listProductsThatShouldNotBeReturned = listOf(data.puProduct)
        val shop = shop.copy(defaultCategoryProducts = listProductsThatShouldNotBeReturned)
        val lastTotalCountProduct = 0
        val query = query.copy(shopCategory = shopCategoryDrinks, pageIndex = 1)
        val expected = productList.copy(products = listProducts, lastPageIndex = 1, totalCount = 20)
        given(storesManager.getStoreOrError()).willReturn(Single.just(store))
        given(shopRepository.getProductsByCategory(any(), any())).willReturn(Single.just(expected))
        //When
        val test = getProductsByCategoryUseCase.execute(query).test()
        //Then
        val result = test.assertNoErrors()
                .assertValueCount(1)
                .values()[0]

        Truth.assertThat(result.products).isEqualTo(expected.products)
        Truth.assertThat(result.lastPageIndex).isEqualTo(expected.lastPageIndex)
        Truth.assertThat(result.totalCount).isEqualTo(expected.totalCount)

    }


    /**
     * DATA
     */
    private val shopCategoryMain = ShopCategory(shopId = "PROMOTIONS", categoryId = "-1")
    private val shopCategoryDrinks = ShopCategory(shopId = "PROMOTIONS", categoryId = "159")

    private val query = Query(shopCategory = shopCategoryMain, pageIndex = 1)


    private val categoryAll = Shop.Category(id = "-1", title = "Tous", productsCount = 0)
    private val categoryDrinks = Shop.Category(id = "159", title = "Boissons", productsCount = 0)

    val categories = listOf(categoryAll, categoryDrinks)
    val shop = Shop(shopId = "PROMOTIONS",
                    title = "Toutes nos promotions",
                    categories = categories,
                    defaultCategoryProducts = listOf(data.puProduct),
                    imageUrl = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png",
                    images = ShopImg("http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png",
                                     "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png"))

    val productList = ProductList(1,
                                  1,
                                  1,
                                  listOf(data.puProduct),
                                  emptyList())


}