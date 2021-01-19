package com.intermarche.moninter.domain.store.prospectus

import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProspectusProductsInteractorTest {

    @Mock private lateinit var repository: ProspectusRepository

    private val interactor by lazy {
        ProspectusProductsInteractor(repository)
    }

    @Test
    fun should_get_products_from_repository_when_no_filter_is_set() {
        // Given
        val prospectusProducts = listOf(
                prosp(1),
                prosp(2)
        ).toProducts()
        given(repository.getProspectusProductsAndFilters(eq(1), any(), eq("query"), eq(listOf(1)), eq(listOf("brand")))).willReturn(Single.just(prospectusProducts))

        // When
        val test = interactor.getProductsAndFilters(1, "query", listOf(1), listOf("brand")).test()

        // Then
        test.assertNoErrors()
                .assertValue(prospectusProducts)

    }

}

private fun List<ProspectusProduct>.toProducts() = ProspectusProducts(this, ProspectusFilters(this.mapNotNull { it.brand }, this.map { ProspectusUniverse(it.universeId?:0, it.universe ?: "") }))

private fun prosp(id: Long, ean13: String="product_$id", label: String = "label", brand: String = "brand", oldPrice: Double? = null, price: Double = 1.0, universeId: Int = 1, universe: String = "Universe", description: String = "description", zoomImageUrl: String? = null, thumbnailUrl: String? = null, origin: String? = null, conditioning: String? = null, benefit: Benefit? = null, mentions: String? = null) = ProspectusProduct(
        id = id,
        ean13 = ean13,
        label = label,
        brand = brand,
        oldPrice = oldPrice,
        price = price,
        universeId = universeId,
        universe = universe,
        description = description,
        zoomImageUrl = zoomImageUrl,
        thumbnailUrl = thumbnailUrl,
        origin = origin,
        conditioning = conditioning,
        advantage = benefit,
        mentions = mentions
)
