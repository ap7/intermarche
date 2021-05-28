package com.intermarche.moninter.domain.store.prospectus

import android.os.Parcelable
import com.intermarche.moninter.domain.AddToCartRules
import com.intermarche.moninter.domain.product.Benefit
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ProspectusProduct(val id: Long,
                             val ean13: String?,
                             val label: String?,
                             val brand: String?,
                             val oldPrice: Double?,
                             val price: Double?,
                             val universeId: Int?,
                             val universe: String?,
                             val fullDescription: String,
                             val description: String?=null,
                             val origin: String?,
                             val conditioning: String?,
                             val thumbnailUrl: String?,
                             val zoomImageUrl: String?,
                             val mentions: String? = null,
                             val advantage: Benefit? = null,
                             val benefitUi: BenefitUiFlutter? = null,
                             val stock: Int? = null,
                             val addToCartRules: AddToCartRules? = null,
                             val legalMention: String? = null,
                             val pictograms: List<String>? = emptyList()) : Parcelable

@Parcelize
data class ProspectusFilters(val brands: List<String>, val universes: List<ProspectusUniverse>) : Parcelable

@Parcelize
data class ProspectusUniverse(val id: Int, val name: String) : Parcelable

@Parcelize
data class ProspectusProducts(val products: List<ProspectusProduct>, val filters: ProspectusFilters) : Parcelable


@Parcelize
data class BenefitUiFlutter(val leftText: String?, val rightText: String, val background: String?) : Parcelable