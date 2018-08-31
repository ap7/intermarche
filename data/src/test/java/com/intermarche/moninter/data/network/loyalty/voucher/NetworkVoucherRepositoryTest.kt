package com.intermarche.moninter.data.network.loyalty.voucher

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.loyalty.voucher.DownloadableVoucher
import com.intermarche.moninter.domain.loyalty.voucher.PartialLoadException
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
    private val catalinaEncrypter: CatalinaEncrypter = mock()
    private lateinit var repository: NetworkVoucherRepository

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        doReturn("__encrypted__").`when`(catalinaEncrypter).encrypt(any())
        repository = NetworkVoucherRepository(api, vouchersCache, userSelectedVouchersCache, catalinaEncrypter)
    }

    @Test
    fun should_get_unique_voucher_available_and_none_loaded_when_api_answered_correctly_with_1_voucher() {
        // Given
        given(api.getAllVouchers(any())).willReturn(Single.just(listOf(
                voucher(id = "voucher1", headline = "headline", description = "description", imageUrl = "http://image.com/img")
        )))
        given(api.getOrder(any())).willReturn(Single.just(listOf("voucher1", "0")))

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
        given(api.getAllVouchers(any())).willReturn(Single.just(listOf(
                voucher(id = "voucher1"),
                voucher(id = "voucher2"),
                voucher(id = "voucher3")
        )))
        given(api.getOrder(any())).willReturn(Single.just(listOf("voucher2", "voucher1", "voucher3", "0")))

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
        given(api.getAllVouchers(any())).willReturn(Single.just(listOf(
                voucher(id = "voucher1"),
                voucher(id = "voucher2"),
                voucher(id = "voucher3"),
                voucher(id = "voucher4"),
                voucher(id = "voucher5"),
                voucher(id = "voucher6")
        )))
        given(api.getOrder(any())).willReturn(Single.just(listOf("voucher2", "voucher1", "voucher3", "voucher5", "voucher4", "voucher6", "3")))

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
        given(userSelectedVouchersCache.get(eq("storeId:loyaltyId"))).willReturn(UserVouchersStatus(emptyList(), emptyList()))
        given(vouchersCache.get(any())).willReturn(emptyArray())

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
        given(api.getAllVouchers(any())).willReturn(Single.just(listOf(
                voucher(id = "voucher1")
        )))
        given(api.getOrder(any())).willReturn(Single.just(listOf("voucher1", "0")))

        // When
        val test = repository.getAvailableVouchers("storeId", "loyaltyId", force = true).test()

        // Then
        test.assertValueCount(1)
                .assertNoErrors()

        verify(userSelectedVouchersCache, never()).get(any())
        verify(vouchersCache, never()).get(any())
        verify(userSelectedVouchersCache).put(eq("storeId:loyaltyId"), any(), any())
        verify(vouchersCache).put(any(), any(), any())
    }

    @Test
    fun should_not_reinvoke_voucher_list_when_user_simply_loaded_one_voucher() {
        // Given
        given(vouchersCache.get(any())).willReturn(emptyArray())
        given(api.getOrder(any())).willReturn(Single.just(listOf("0")))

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
        val test = repository.submitVouchers("storeId","loyaltyCard", "email", listOf()).test()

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
        val test = repository.submitVouchers("storeId", "loyaltyCard", "email", listOf("v1", "v2", "v3")).test()

        // Then
        test.assertError(PartialLoadException::class.java)
        verify(userSelectedVouchersCache).drop(eq("storeId:loyaltyCard"))
    }

    /* *********************************************
     * Helper methods
     * *********************************************/

    private fun voucher(id: String,
                        start: Long = 0,
                        end: Long = 0,
                        amount: Double = 0.0,
                        imageUrl: String? = null,
                        name: String = "name",
                        thumbUrl: String? = null,
                        headline: String? = null,
                        description: String? = null): VoucherJson {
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
                brands = listOf(1, 2, 3),
                categories = listOf(4, 5, 6),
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