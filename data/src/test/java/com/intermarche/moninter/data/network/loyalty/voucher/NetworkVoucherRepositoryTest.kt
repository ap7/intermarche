package com.intermarche.moninter.data.network.loyalty.voucher

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.BRAND
import com.intermarche.moninter.domain.loyalty.voucher.FilterType.CATEGORY
import com.intermarche.moninter.domain.loyalty.voucher.PartialLoadException
import com.intermarche.moninter.domain.loyalty.voucher.VoucherFilter
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions

class NetworkVoucherRepositoryTest {

    private val api: VoucherApi = mock()
    private val vouchersCache: Cache<Array<DownloadableVoucher>> = mock()
    private val userSelectedVouchersCache: Cache<UserVouchersStatus> = mock()
    private val voucherFiltersCache: Cache<Array<VoucherFilter>> = mock()
    private val catalinaEncrypter: CatalinaEncrypter = mock()
    private lateinit var repository: NetworkVoucherRepository

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        doReturn("__encrypted__").`when`(catalinaEncrypter).encrypt(any())
        repository = NetworkVoucherRepository(
            api,
            vouchersCache,
            userSelectedVouchersCache,
            voucherFiltersCache,
            catalinaEncrypter
        )
    }

    @Test
    fun should_get_unique_voucher_available_and_none_loaded_when_api_answered_correctly_with_1_voucher() {
        // Given
        given(api.getAllVouchers(any())).willReturn(
            Single.just(
                listOf(
                    voucher(
                        id = "voucher1",
                        headline = "headline",
                        description = "description",
                        imageUrl = "http://image.com/img"
                    )
                )
            )
        )
        given(api.getOrder(any())).willReturn(Single.just(listOf("voucher1", "0")))
        given(api.getBrands()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "brand1",
                        countOffers = 2
                    )
                )
            )
        )
        given(api.getCategories()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "filter1",
                        countOffers = 2
                    )
                )
            )
        )

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyId").test()

        // Then
        test.assertValueAt(0) {
            it.available.size == 1 && it.loaded.isEmpty() && it.available[0].headline == "headline" && it.available[0].description == "description"
        }

        verify(vouchersCache).put(any(), any(), any())
        verify(userSelectedVouchersCache).put(eq("storeId:loyaltyId"), any(), any())
    }

    @Test
    fun should_keep_ws_order_when_multiple_vouchers() {
        // Given
        given(api.getAllVouchers(any())).willReturn(
            Single.just(
                listOf(
                    voucher(id = "voucher1"),
                    voucher(id = "voucher2"),
                    voucher(id = "voucher3")
                )
            )
        )
        given(api.getOrder(any())).willReturn(
            Single.just(
                listOf(
                    "voucher2",
                    "voucher1",
                    "voucher3",
                    "0"
                )
            )
        )
        given(api.getBrands()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "brand1",
                        countOffers = 2
                    )
                )
            )
        )
        given(api.getCategories()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "filter1",
                        countOffers = 2
                    )
                )
            )
        )

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyId").test()

        // Then
        test.assertValueCount(1)
        val vouchers = test.values()[0]
        assertThat(vouchers.loaded).isEmpty()
        assertThat(vouchers.available).hasSize(3)
        assertThat(vouchers.available[0].id).isEqualTo("voucher2")
        assertThat(vouchers.available[1].id).isEqualTo("voucher1")
        assertThat(vouchers.available[2].id).isEqualTo("voucher3")
    }

    @Test
    fun should_consider_loaded_vouchers_when_some_exist() {
        // Given
        given(api.getAllVouchers(any())).willReturn(
            Single.just(
                listOf(
                    voucher(id = "voucher1"),
                    voucher(id = "voucher2"),
                    voucher(id = "voucher3"),
                    voucher(id = "voucher4"),
                    voucher(id = "voucher5"),
                    voucher(id = "voucher6")
                )
            )
        )
        given(api.getOrder(any())).willReturn(
            Single.just(
                listOf(
                    "voucher2",
                    "voucher1",
                    "voucher3",
                    "voucher5",
                    "voucher4",
                    "voucher6",
                    "3"
                )
            )
        )
        given(api.getBrands()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "brand1",
                        countOffers = 2
                    )
                )
            )
        )
        given(api.getCategories()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "filter1",
                        countOffers = 2
                    )
                )
            )
        )

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyId").test()

        // Then
        test.assertValueCount(1)
        val vouchers = test.values()[0]

        assertThat(vouchers.available).hasSize(3)
        assertThat(vouchers.available[0].id).isEqualTo("voucher2")
        assertThat(vouchers.available[1].id).isEqualTo("voucher1")
        assertThat(vouchers.available[2].id).isEqualTo("voucher3")

        assertThat(vouchers.loaded).hasSize(3)
        assertThat(vouchers.loaded[0].id).isEqualTo("voucher5")
        assertThat(vouchers.loaded[1].id).isEqualTo("voucher4")
        assertThat(vouchers.loaded[2].id).isEqualTo("voucher6")
    }

    @Test
    fun should_get_result_from_cache_when_already_in_cache() {
        // Given
        given(userSelectedVouchersCache.get(eq("storeId:loyaltyId"))).willReturn(
            UserVouchersStatus(
                emptyList(),
                emptyList()
            )
        )
        given(vouchersCache.get(any())).willReturn(emptyArray())
        given(voucherFiltersCache.get(eq("VOUCHER_BRANDS_CACHE_KEY"))).willReturn(emptyArray())
        given(voucherFiltersCache.get(eq("VOUCHER_CATEGORIES_CACHE_KEY"))).willReturn(emptyArray())

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyId", force = false).test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
            .assertValueAt(0) { it.available.isEmpty() && it.loaded.isEmpty() }

        verifyZeroInteractions(api)
    }

    @Test
    fun should_not_fetch_cache_when_force_is_true() {
        // Given
        given(api.getAllVouchers(any())).willReturn(
            Single.just(
                listOf(
                    voucher(id = "voucher1")
                )
            )
        )
        given(api.getOrder(any())).willReturn(Single.just(listOf("voucher1", "0")))
        given(api.getBrands()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "brand1",
                        countOffers = 2
                    )
                )
            )
        )
        given(api.getCategories()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "filter1",
                        countOffers = 2
                    )
                )
            )
        )

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyId", force = true).test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()

        verify(userSelectedVouchersCache, never()).get(any())
        verify(vouchersCache, never()).get(any())
        verify(voucherFiltersCache, never()).get(eq("VOUCHER_BRANDS_CACHE_KEY"))
        verify(voucherFiltersCache, never()).get(eq("VOUCHER_CATEGORIES_CACHE_KEY"))
        verify(userSelectedVouchersCache).put(eq("storeId:loyaltyId"), any(), any())
        verify(vouchersCache).put(any(), any(), any())
        verify(voucherFiltersCache).put(eq("VOUCHER_BRANDS_CACHE_KEY"), any(), any())
        verify(voucherFiltersCache).put(eq("VOUCHER_CATEGORIES_CACHE_KEY"), any(), any())
    }

    @Test
    fun should_not_reinvoke_voucher_list_when_user_simply_loaded_one_voucher() {
        // Given
        given(vouchersCache.get(any())).willReturn(emptyArray())
        given(api.getOrder(any())).willReturn(Single.just(listOf("0")))
        given(api.getBrands()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "brand1",
                        countOffers = 2
                    )
                )
            )
        )
        given(api.getCategories()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "filter1",
                        countOffers = 2
                    )
                )
            )
        )

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyId").test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)

        verify(vouchersCache, never()).put(any(), any(), any())
        verify(userSelectedVouchersCache).put(eq("storeId:loyaltyId"), any(), any())
    }

    @Test
    fun should_complete_and_remove_loaded_cache_when_post_succeeded() {
        // Given
        val response = VoucherSubmitResponseJson(
            alreadyLoaded = emptyList(),
            loaded = listOf("v1", "v2"),
            failed = emptyList(),
            message = "It was success ! Me is happy."
        )
        given(api.submitUserVouchers(any())).willReturn(Single.just(response))

        // When
        val test = repository.submitVouchers("storeId", "loyaltyCard", "email", listOf()).test()

        // Then
        test.assertNoErrors()
            .assertComplete()

        verify(userSelectedVouchersCache).drop(eq("storeId:loyaltyCard"))
    }

    @Test
    fun should_fail_with_exact_exception_when_post_failed() {
        val exception = RuntimeException("Test error")
        given(api.submitUserVouchers(any())).willReturn(Single.error(exception))

        // When
        val test = repository.submitVouchers("storeId", "loyaltyCard", "email", listOf()).test()

        // Then
        test.assertError(exception)
        // Even when POST fails, cache should be emptied because --maybe-- operation was successful in reality
        verify(userSelectedVouchersCache).drop(eq("storeId:loyaltyCard"))
    }

    @Test
    fun should_fail_with_partial_exception_when_post_succeeded_but_some_failed() {
        val response = VoucherSubmitResponseJson(
            alreadyLoaded = emptyList(),
            loaded = emptyList(),
            failed = listOf("v1", "v2"),
            message = "Error : an error is happened => fail"
        )
        given(api.submitUserVouchers(any())).willReturn(Single.just(response))

        // When
        val test =
            repository.submitVouchers("storeId", "loyaltyCard", "email", listOf("v1", "v2", "v3"))
                .test()

        // Then
        test.assertError(PartialLoadException::class.java)
        verify(userSelectedVouchersCache).drop(eq("storeId:loyaltyCard"))
    }

    @Test
    fun should_get_vouchers_brands_from_api_when_some_exist() {
        // Given
        val voucherBrandJson = VoucherFilterJson(id = "id", name = "brand1", countOffers = 2)
        val voucherBrand = VoucherFilter(id = "id", name = "brand1", type = BRAND)
        given(api.getAllVouchers(any())).willReturn(
            Single.just(
                listOf(
                    voucher(id = "voucher1"),
                    voucher(id = "voucher2"),
                    voucher(id = "voucher3")
                )
            )
        )
        given(api.getOrder(any())).willReturn(
            Single.just(
                listOf(
                    "voucher2",
                    "voucher1",
                    "voucher3",
                    "0"
                )
            )
        )
        given(api.getCategories()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "filter1",
                        countOffers = 2
                    )
                )
            )
        )

        given(api.getBrands()).willReturn(Single.just(listOf(voucherBrandJson)))

        // When

        val test = repository.getAvailableVouchers("storeId", "loyaltyCardId", true).test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
        val brandsList = test.values()[0]
        assertThat(brandsList.brands.size).isEqualTo(1)
        assertThat(brandsList.brands[0]).isEqualTo(voucherBrand)
        verify(api).getBrands()
        verify(voucherFiltersCache).put(eq("VOUCHER_BRANDS_CACHE_KEY"), any(), any())
    }

    @Test
    fun should_get_vouchers_and_brand_empty_list_when_brand_api_return_error() {
        // Given
        given(api.getAllVouchers(any())).willReturn(
            Single.just(
                listOf(
                    voucher(id = "voucher1"),
                    voucher(id = "voucher2"),
                    voucher(id = "voucher3")
                )
            )
        )
        given(api.getOrder(any())).willReturn(
            Single.just(
                listOf(
                    "voucher2",
                    "voucher1",
                    "voucher3",
                    "0"
                )
            )
        )
        given(api.getBrands()).willReturn(Single.error(Throwable()))
        given(api.getCategories()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "filter1",
                        countOffers = 2
                    )
                )
            )
        )

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyCardId", true).test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
        val downloadableVouchers = test.values()[0]
        assertThat(downloadableVouchers.brands.size).isEqualTo(0)
        assertThat(downloadableVouchers.available.isNotEmpty())
        assertThat(downloadableVouchers.loaded.isNotEmpty())
        verify(api).getBrands()
        verify(voucherFiltersCache, never()).put(eq("VOUCHER_BRANDS_CACHE_KEY"), any(), any())
    }

    @Test
    fun should_get_vouchers_categories_from_api_when_exist() {
        // Given
        val voucherCategoryJson = VoucherFilterJson(id = "id", name = "filter1", countOffers = 2)
        val voucherCategory = VoucherFilter(id = "id", name = "filter1", type = CATEGORY)
        given(api.getAllVouchers(any())).willReturn(
            Single.just(
                listOf(
                    voucher(id = "voucher1"),
                    voucher(id = "voucher2"),
                    voucher(id = "voucher3")
                )
            )
        )
        given(api.getOrder(any())).willReturn(
            Single.just(
                listOf(
                    "voucher2",
                    "voucher1",
                    "voucher3",
                    "0"
                )
            )
        )
        given(api.getBrands()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "brand1",
                        countOffers = 2
                    )
                )
            )
        )
        given(api.getCategories()).willReturn(Single.just(listOf(voucherCategoryJson)))

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyCardId", true).test()

        // Then
        test.assertValueCount(1)
            .assertNoErrors()
        val downloadableVouchers = test.values()[0]
        assertThat(downloadableVouchers.categories.size).isEqualTo(1)
        assertThat(downloadableVouchers.categories[0]).isEqualTo(voucherCategory)
        verify(api).getCategories()
        verify(voucherFiltersCache).put(eq("VOUCHER_CATEGORIES_CACHE_KEY"), any(), any())
    }

    @Test
    fun should_return_empty_categories_when_api_is_return_error() {
        // Given
        given(api.getAllVouchers(any())).willReturn(
            Single.just(
                listOf(
                    voucher(id = "voucher1"),
                    voucher(id = "voucher2"),
                    voucher(id = "voucher3")
                )
            )
        )
        given(api.getOrder(any())).willReturn(
            Single.just(
                listOf(
                    "voucher2",
                    "voucher1",
                    "voucher3",
                    "0"
                )
            )
        )
        given(api.getBrands()).willReturn(
            Single.just(
                listOf(
                    VoucherFilterJson(
                        id = "id",
                        name = "brand1",
                        countOffers = 2
                    )
                )
            )
        )
        given(api.getCategories()).willReturn(Single.error(Throwable()))

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyCardId", true).test()

        // Then
        test.assertNoErrors()
            .assertValueCount(1)
        val downloadableVouchers = test.values()[0]
        assertThat(downloadableVouchers.categories.size).isEqualTo(0)
        assertThat(downloadableVouchers.available.isNotEmpty())
        assertThat(downloadableVouchers.loaded.isNotEmpty())
        verify(api).getCategories()
        verify(voucherFiltersCache, never()).put(eq("VOUCHER_CATEGORIES_CACHE_KEY"), any(), any())
    }

    /* *********************************************
     * Helper methods
     * *********************************************/

    private fun voucher(
        id: String,
        start: Long = 0,
        end: Long = 0,
        amount: Double = 0.0,
        imageUrl: String? = null,
        name: String = "name",
        thumbUrl: String? = null,
        headline: String? = null,
        description: String? = null,
        brands: List<String>? = listOf("1", "2", "3"),
        categories: List<String>? = listOf("4", "5", "6")
    ): VoucherJson {
        return VoucherJson(
            id = id,
            deliveryId = "internalId",
            offerType = 1L,
            precedence = 1,
            start = start,
            end = end,
            internalDptCode = "internalDptCode",
            amount = amount,
            ageRequired = false,
            brandId = 1L,
            brands = brands,
            categories = categories,
            created = 12345L,
            description = description,
            hasAward = false,
            headline = headline,
            imageUrl = imageUrl,
            internalRefCode = "internalRefCode",
            internalUrl = "http://internal.com/url",
            isAward = false,
            isCarried = false,
            isGeo = false,
            isVisibleUntargeted = false,
            itmCode = "99949871345",
            name = name,
            prints = 1L,
            printsCap = 1L,
            textCart = "textCart",
            thumbUrl = thumbUrl,
            updated = 1L,
            uri = "http://uri.net"
        )
    }
}
