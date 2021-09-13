package com.intermarche.moninter.ui.product.universes.view

import com.intermarche.moninter.R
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
        3516 -> R.drawable.l_bio
        288 -> R.drawable.l_bebe
        2212 -> R.drawable.l_produits_laitiers_oeufs_vegetal
        2214 -> R.drawable.l_fruits_et_legumes
        262 -> R.drawable.l_surgeles_ete
        2213 -> R.drawable.l_epicerie_salee
        2874 -> R.drawable.l_epicerie_sucree
        159 -> R.drawable.l_boissons
        486 -> R.drawable.l_animaux
        2875 -> R.drawable.l_hygiene_et_beaute
        2215 -> R.drawable.l_entretien_et_nettoyage
        10060 -> R.drawable.l_saison_du_barbecue
        9255 -> R.drawable.l_viandes_et_poissons
        9426 -> R.drawable.l_charcuterie_et_traiteur
        9546 -> R.drawable.l_pains_et_patisseries
        10344 -> R.drawable.l_maison
        10560 -> R.drawable.l_jardin_bricolage_et_auto
        10756 -> R.drawable.l_electromenager
        10891 -> R.drawable.l_high_tech
        10962 -> R.drawable.l_jouets_sports_et_loisirs
        11184 -> R.drawable.l_rentree_des_classes_et_culture
        11283 -> R.drawable.l_mode_accessoires_et_bagagerie
        10022 -> R.drawable.l_vrac
        else -> R.drawable.rectangle_with_light_grey_radius
    }

val ProductCategory.localGridImageResId: Int
    get() = when (id) {
        3516 -> R.drawable.univers_ic_nes_app_2
        288 -> R.drawable.univers_ic_nes_app_14
        2212 -> R.drawable.univers_ic_nes_app_9
        2214 -> R.drawable.univers_ic_nes_app_4
        262 -> R.drawable.univers_ic_nes_app_10
        2213 -> R.drawable.univers_ic_nes_app_11
        2874 -> R.drawable.univers_ic_nes_app_12
        159 -> R.drawable.univers_ic_nes_app_13
        486 -> R.drawable.univers_ic_nes_app_15
        2875 -> R.drawable.univers_ic_nes_app_16
        2215 -> R.drawable.univers_ic_nes_app_17
        10060 -> R.drawable.univers_ic_nes_app_5
        9255 -> R.drawable.univers_ic_nes_app_6
        9426 -> R.drawable.univers_ic_nes_app_7
        9546 -> R.drawable.univers_ic_nes_app_8
        10344 -> R.drawable.univers_ic_nes_app_18
        10560 -> R.drawable.univers_ic_nes_app_19
        10756 -> R.drawable.univers_ic_nes_app_20
        10891 -> R.drawable.univers_ic_nes_app_21
        10962 -> R.drawable.univers_ic_nes_app_22
        11184 -> R.drawable.univers_ic_nes_app_23
        11283 -> R.drawable.univers_ic_nes_app_24
        10022 -> R.drawable.univers_ic_nes_app_3
        //To modify later when having the right resources
        11599 -> R.drawable.univers_ic_nes_app_25
        else -> R.drawable.rectangle_with_light_grey_radius
    }

fun categoryIdToSmallImageRes(idCategory: Int): Int? {
    return when (idCategory) {
        3516 -> R.drawable.bg_rayon_tout_le_bio_small
        288 -> R.drawable.bg_rayon_bebe_small
        2212 -> R.drawable.bg_rayon_produits_laitiers_small
        2214 -> R.drawable.bg_rayon_fruits_legumes_small
        2217 -> R.drawable.bg_rayon_marchefrais_small
        262 -> R.drawable.bg_rayon_surgeles_small
        2213 -> R.drawable.bg_rayon_epicerie_sale_small
        2874 -> R.drawable.bg_rayon_epicerie_sucree_small
        159 -> R.drawable.bg_rayon_boissons_small
        486 -> R.drawable.bg_rayon_animaux_small
        2875 -> R.drawable.bg_rayon_beaute_small
        2215 -> R.drawable.bg_rayon_entretien_small
        637 -> R.drawable.bg_rayon_maison_small
        7748 -> R.drawable.bg_rayon_high_teck_small
        else -> null
    }

}
