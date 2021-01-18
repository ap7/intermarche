package com.intermarche.moninter.domain.store.prospectus

import com.intermarche.moninter.domain.product.Benefit

data class ProspectusProduct(val id: Long,
                             val ean13: String?,
                             val label: String?,
                             val brand: String?,
                             val oldPrice: Double?,
                             val price: Double?,
                             val universeId: Int?,
                             val universe: String?,
                             val description: String,
                             val origin: String?,
                             val conditioning: String?,
                             val thumbnailUrl: String?,
                             val zoomImageUrl: String?,
                             val mentions: String?,
                             val advantage: Benefit?)

data class ProspectusFilters(val brands: List<String>, val universes: List<ProspectusUniverse>)

data class ProspectusUniverse(val id: Int, val name: String)

data class ProspectusProducts(val products: List<ProspectusProduct>, val filters: ProspectusFilters)
