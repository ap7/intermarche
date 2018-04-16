package com.intermarche.moninter.data.network.product.shops

import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test

class NetworkShopRepositoryTest {
    private lateinit var api: ProductSearchApi
    private lateinit var repository: NetworkShopRepository
    private lateinit var data: Data

    @Before
    fun before() {
        api = mock()
        repository = NetworkShopRepository(api)
        data = Data()
    }

    @Test
    fun should_get_home_shops() {
        // Given
        given(api.shopsLight("storeId")).willReturn(Single.create<ShopsLightJson> { emitter -> emitter.onSuccess(data.json.shopsLightResponse) })
        // Then
        repository.getHomeShops("storeId")
                .test()
                .assertValue(data.domain.homeShops)
                .assertNoErrors()
                .assertComplete()
    }

    @Test
    fun should_get_shop() {
        // Given
        given(api.shop("storeId", "PROMOTIONS")).willReturn(Single.create<ShopJson> { emitter -> emitter.onSuccess(data.json.shopResponse) })
        // Then
        repository.getShop("storeId", "PROMOTIONS", data.json.benefits.imageUrls?.get(0))
                .test()
                .assertValue(data.domain.shop)
                .assertNoErrors()
                .assertComplete()
    }

    @Test
    fun should_get_products_by_category() {
        // Given
        given(api.shopProductsByCategory("storeId", "PROMOTIONS", "2875", 0, 20))
                .willReturn(Single.create<ShopJson.CategoryJson> { emitter -> emitter.onSuccess(data.json.shopProductsByCategory) })
        // Then
        repository.getProductsByCategory("storeId", Query(shopCategory = Query.ShopCategory("PROMOTIONS", "2875")))
                .test()
                .assertValue(data.domain.productList)
                .assertNoErrors()
                .assertComplete()
    }
}
