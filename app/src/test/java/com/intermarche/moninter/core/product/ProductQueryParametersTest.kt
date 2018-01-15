package com.intermarche.moninter.core.product

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import org.junit.Before
import org.junit.Test

class ProductQueryParametersTest {

    private lateinit var queryParams: ProductQueryParameters
    private lateinit var localPreferences: LocalPreferences

    @Before
    fun before() {
        localPreferences = mock()
        queryParams = ProductQueryParameters(localPreferences)
    }

    @Test
    fun should_init_pagination() {
        // Then
        queryParams.observePagination()
                .test()
                .assertValueCount(1)
                .assertValue(0)
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_trigger_pagination() {
        // Given
        val observer = queryParams.observePagination().test()
        // When
        queryParams.nextPage()
        // Then
        observer.assertValueCount(2)
                .assertValues(0, 1)
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_init_sort_order() {
        // Then
        queryParams.observeSort()
                .test()
                .assertValueCount(1)
                .assertValue(ProductQuerySort.DEFAULT)
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_trigger_sort_order() {
        // When
        queryParams.setSort(ProductQuerySort.PRICE_ASCENDING)
        // Then
        queryParams.observeSort()
                .test()
                .assertValueCount(2)
                .assertValues(ProductQuerySort.DEFAULT, ProductQuerySort.PRICE_ASCENDING)
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_init_filters() {
        // Then
        queryParams.observeFilters()
                .test()
                .assertValueCount(1)
                .assertValue(listOf())
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_trigger_filters() {
        // Given
        val filter = Query.Filter(0, Query.Filter.Type.BRAND, "nom", 12)
        // When
        queryParams.setFilters(listOf(filter))
        // Then
        queryParams.observeFilters()
                .test()
                .assertValueCount(2)
                .assertValues(listOf(), listOf(filter))
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_init_store_id() {
        // Given
        given(localPreferences.getDriveStore()).willReturn(store)
        // Then
        queryParams.observeStore()
                .test()
                .assertValueCount(1)
                .assertValue { it == "50302" }
                .assertNoErrors()
    }

    @Test
    fun should_init_retry() {
        // Then
        queryParams.observeRetry()
                .test()
                .assertValueCount(0)
                .assertNotComplete()
                .assertNoErrors()
    }

    @Test
    fun should_trigger_retry() {
        // Given
        val observer = queryParams.observePagination().test()
        // When
        queryParams.retry()
        // Then
        observer.assertValueCount(1)
                .assertNotComplete()
                .assertNoErrors()
    }


    @Test
    fun should_sort_be_price_ascending() {
        Truth.assertThat(ProductQuerySort.PRICE_ASCENDING.criteria).isEqualTo(Query.SortCriteria.PRICE)
        Truth.assertThat(ProductQuerySort.PRICE_ASCENDING.order).isEqualTo(Query.SortOrder.ASCENDING)
    }

    @Test
    fun should_sort_be_price_descending() {
        Truth.assertThat(ProductQuerySort.PRICE_DESCENDING.criteria).isEqualTo(Query.SortCriteria.PRICE)
        Truth.assertThat(ProductQuerySort.PRICE_DESCENDING.order).isEqualTo(Query.SortOrder.DESCENDING)
    }


    @Test
    fun should_sort_be_price_per_kilo_ascending() {
        Truth.assertThat(ProductQuerySort.PRICE_PER_KILO_ASCENDING.criteria).isEqualTo(Query.SortCriteria.PRICE_PER_KILO)
        Truth.assertThat(ProductQuerySort.PRICE_PER_KILO_ASCENDING.order).isEqualTo(Query.SortOrder.ASCENDING)
    }

    @Test
    fun should_sort_be_price_per_kilo_descending() {
        Truth.assertThat(ProductQuerySort.PRICE_PER_KILO_DESCENDING.criteria).isEqualTo(Query.SortCriteria.PRICE_PER_KILO)
        Truth.assertThat(ProductQuerySort.PRICE_PER_KILO_DESCENDING.order).isEqualTo(Query.SortOrder.DESCENDING)
    }

    @Test
    fun should_sort_be_relevance() {
        Truth.assertThat(ProductQuerySort.DEFAULT.criteria).isEqualTo(Query.SortCriteria.RELEVANCE)
    }
}

private val store = Store(id = "50302",
                          tradeNameLabel = "Intermarche",
                          modelLabel = "Contact",
                          address = Store.Address(address = "Avenue de lorraine",
                                                  additionalAddress = "Le reperoux",
                                                  postCode = "87290",
                                                  latLon = LatLon(46.13396, 1.27541),
                                                  townLabel = "Chateauponsac"),
                          services = listOf(Store.Service("bou", "Boucherie"),
                                            Store.Service("ess24", "Station service 24/24"),
                                            Store.Service("D", "Drive"),
                                            Store.Service("D24", "Drive 24")),
                          contact = Store.Contact(tel = "0555765758",
                                                  mail = "PDV50302@MOUSQUETAIRES.COM",
                                                  fax = "0555765900",
                                                  mobile = null),
                          distance = 22834,
                          eCommerceServices = listOf(Store.ECommerceService(Store.AccessMode.DRIVE), Store.ECommerceService(Store.AccessMode.DRIVE24)),
                          openingDays = linkedMapOf(Pair("monday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("tuesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))),
                                                    Pair("wednesday", mutableListOf(Store.TimeSlot("09:00", "20:00"))))
)