package com.intermarche.moninter.ui.product.universes.view

import android.content.Context
import android.graphics.drawable.Drawable
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.shared.widget.MixedDelegate

data class UiCategory(val category: ProductCategory) : MixedDelegate.Item {
    val name: String = category.name
    val imageResId: Int = category.localImageResId
    val imageUrl: String? = category.imageUrl
    override val viewType = R.id.type_universe_regular
}

val ProductCategory.localImageResId: Int
    get() = when (id) {
        3516 -> R.drawable.bg_rayon_tout_le_bio
        288 -> R.drawable.bg_rayon_bebe
        2212 -> R.drawable.bg_rayon_produits_laitiers
        2214 -> R.drawable.bg_rayon_fruits_legumes
        2217 -> R.drawable.bg_rayon_marchefrais
        262 -> R.drawable.bg_rayon_surgeles
        2213 -> R.drawable.bg_rayon_epicerie_sale
        2874 -> R.drawable.bg_rayon_epicerie_sucree
        159 -> R.drawable.bg_rayon_boissons
        486 -> R.drawable.bg_rayon_animaux
        2875 -> R.drawable.bg_rayon_beaute
        2215 -> R.drawable.bg_rayon_entretien
        637 -> R.drawable.bg_rayon_maison
        7748 -> R.drawable.bg_rayon_high_teck
        else -> R.drawable.bg_empty
    }

fun getHomeImageUniverse(context: Context, idCategory: Int): Drawable? {
    return when (idCategory) {
        3516 -> context.getDrawable(R.drawable.bg_rayon_tout_le_bio_small)
        288 -> context.getDrawable(R.drawable.bg_rayon_bebe_small)
        2212 -> context.getDrawable(R.drawable.bg_rayon_produits_laitiers_small)
        2214 -> context.getDrawable(R.drawable.bg_rayon_fruits_legumes_small)
        2217 -> context.getDrawable(R.drawable.bg_rayon_marchefrais_small)
        262 -> context.getDrawable(R.drawable.bg_rayon_surgeles_small)
        2213 -> context.getDrawable(R.drawable.bg_rayon_epicerie_sale_small)
        2874 -> context.getDrawable(R.drawable.bg_rayon_epicerie_sucree_small)
        159 -> context.getDrawable(R.drawable.bg_rayon_boissons_small)
        486 -> context.getDrawable(R.drawable.bg_rayon_animaux_small)
        2875 -> context.getDrawable(R.drawable.bg_rayon_beaute_small)
        2215 -> context.getDrawable(R.drawable.bg_rayon_entretien_small)
        637 -> context.getDrawable(R.drawable.bg_rayon_maison_small)
        7748 -> context.getDrawable(R.drawable.bg_rayon_high_teck_small)
        else -> null
    }

}
