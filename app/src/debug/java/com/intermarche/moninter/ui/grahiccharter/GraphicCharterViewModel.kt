package com.intermarche.moninter.ui.grahiccharter

import android.app.Activity
import android.content.res.Resources
import android.graphics.Color
import android.view.View
import androidx.databinding.ObservableBoolean
import androidx.databinding.library.baseAdapters.BR
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.shared.viewmodel.LoaderAutobindedViewModel
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.displaySnackbar

class GraphicCharterViewModel(resources: Resources) {
    private val charterColors = listOf(
            R.color.intermarche_red,
            R.color.intermarche_red_picto_push,
            R.color.intermarche_black,
            R.color.grey_border,
            R.color.grey_separator,
            R.color.grey_header,
            R.color.grey_text,
            R.color.black_header_title,
            R.color.light_grey,
            R.color.very_light_grey,
            R.color.light_separtor,
            R.color.off_white,
            R.color.white,
            R.color.white_eighty,
            R.color.black,
            R.color.black_score,
            R.color.red_promo,
            R.color.yellow_promo,
            R.color.orange_flash_sell,
            R.color.green_preorder,
            R.color.green_customisation_home,
            R.color.purple_promo,
            R.color.blue_new_top,
            R.color.soft_red,
            R.color.golden,
            R.color.text_strong_shade,
            R.color.text_normal_shade,
            R.color.text_light_shade,
            R.color.text_grey_shade,
            R.color.text_disabled,
            R.color.background_Image_tint,
            R.color.green_open,
            R.color.orange_closed
    )

    private val otherColors = listOf(
            R.color.primary,
            R.color.primary_dark,
            R.color.accent,
            R.color.transparent,
            R.color.transparent_white,
            R.color.semi_transparent_shadow,
            R.color.intermarche_basket_red,
            R.color.light_border,
            R.color.background_grey,
            R.color.light_background_grey,
            R.color.background_grey_darker,
            R.color.divider_white,
            R.color.product_placeholder,
            R.color.background_raz,
            R.color.black_shade,
            R.color.intermarche_grey,
            R.color.universes_item_bg,
            R.color.grey_shade,
            R.color.home_prospectuses_validity,
            R.color.optin_radio_button,
            R.color.prospectus_header_background,
            R.color.text_warning,
            R.color.ac_warrning_background,
            R.color.ac_warrning_border,
            R.color.benefit_immediate_reduction,
            R.color.benefit_loyalty_card,
            R.color.benefit_voucher,
            R.color.benefit_voucher_badge,
            R.color.benefit_bundle_discount,
            R.color.benefit_bundle_discount_highlight_text,
            R.color.benefit_prospectus,
            R.color.benefit_currently,
            R.color.order_status_pending,
            R.color.order_status_confirmed,
            R.color.order_status_canceled,
            R.color.order_status_contact_store,
            R.color.shopping_cart_benefit_loyalty,
            R.color.shopping_cart_benefit_discount,
            R.color.shopping_cart_reveal_effect,
            R.color.payment_card_selected,
            R.color.map_pin_store,
            R.color.filter_brand,
            R.color.filter_category,
            R.color.filter_criteria,
            R.color.filter_promo,
            R.color.filter_group,
            R.color.filter_item,
            R.color.filter_item_divider,
            R.color.page_indicator,
            R.color.selected_page_indicator,
            R.color.payment_discounts,
            R.color.home_loyalty,
            R.color.hint_search,
            R.color.feedback_button,
            R.color.see_more_separator,
            R.color.comment_separator,
            R.color.online_course_background,
            R.color.text_color_cell_market_place,
            R.color.background_similar_offer,
            R.color.gray_animation,
            R.color.flash_sale_background,
            R.color.tgtg_red,
            R.color.red_innit_avoid,
            R.color.red_innit,
            R.color.orange_dark_innit,
            R.color.green_dark_innit,
            R.color.green_opacity_innit,
            R.color.green_custom_innit,
            R.color.red_init_explanation,
            R.color.grey_init,
            R.color.grey_init_background,
            R.color.red_itm,
            R.color.score_max_text,
            R.color.shortcut_fill_color,
            R.color.score_innit_text_background,
            R.color.smart_conso_feature_discovery,
            R.color.smart_conso_usabilla,
            R.color.additive_level_name_text_color,
            R.color.none_additives_text_color,
            R.color.scan_green,
            R.color.scan_red,
            R.color.scan_orange,
            R.color.stroke_score_color,
            R.color.smart_conso_progression_start_color,
            R.color.smart_conso_progression_end_color,
            R.color.smart_conso_accent_color,
            R.color.text_smart_conso_title,
            R.color.end_color_smart_conso,
            R.color.start_color_smart_conso,
            R.color.text_color_title_score,
            R.color.flash_sale_text_color_alternative,
            R.color.suggestions_divider,
            R.color.green_valid,
            R.color.red_error,
            R.color.gray_default,
            R.color.cart_footer_enabled,
            R.color.package_header_background,
            R.color.package_price_free,
            R.color.gas_SP95_E10,
            R.color.gas_SP98,
            R.color.gas_SP95,
            R.color.gas_E85,
            R.color.gas_GAZOLE,
            R.color.gas_GPL,
            R.color.bg_memo
            )


    val charterColorItems: List<AutobindedViewModel> = charterColors.map {
            GraphicCharterColorItem(it, resources.getResourceName(it).split("/").last(),
              resources.getColor(it))
    }

    val otherColorItems: List<AutobindedViewModel> = otherColors.map {
        GraphicCharterColorItem(it, resources.getResourceName(it).split("/").last(),
                                resources.getColor(it))
    }

    // iterate over all existing : https://stackoverflow.com/questions/3221603/retrieving-all-drawable-resources-from-resources-object

    val isButtonValid = ObservableBoolean(false)
    val isButtonLoading = ObservableBoolean(false)

    val emptyStates: List<AutobindedViewModel> = listOf(
            LoaderAutobindedViewModel(),
            EmptyStateViewModel(
                    titleRes = R.string.error_no_network_title,
                    actions = listOf(ActionViewModel(string.retry, { }))
            )
    )


    fun showTwoButtonsDialog(view: View) {
        view.context.showAlertDialog {
            setIcon(R.drawable.img_delete)
            setTitle("Alert dialog deux boutons")
            setMessage("Utilisée pour vider le panier sur la vue panier, ...")
            setPositiveButton("Primaire") { dialog, _ -> dialog.dismiss() }
            setNegativeButton("Secondaire") { dialog, _ -> dialog.dismiss() }
        }
    }

    fun showOneButtonDialog(view: View) {
        view.context.showAlertDialog {
            setTitle("Alert dialog information")
            setMessage("Utilisée pour informer l'utilisateur (erreur impactantes sur son parcours, ...)")
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    fun showSnackBar(view: View) {
        (view.context as? Activity)?.displaySnackbar(
                message = "Un message d'erreur",
                duration = Snackbar.LENGTH_SHORT)
    }

    fun showSnackBarWithRetry(view: View) {
        (view.context as? Activity)?.displaySnackbar(
                message = "Un message d'erreur avec retry",
                actionResId = R.string.retry) {}
    }
}

class GraphicCharterColorItem(val color: Int, val name: String, colorInt: Int): AutobindedViewModel {
    override val layout: Int = R.layout.debug_graphic_charter_color_item
    override val variable: Int = BR.model

    val hex: String = "#" + Color.alpha(colorInt).toString(16).toUpperCase() +
            Color.red(colorInt).toString(16).toUpperCase() +
            Color.green(colorInt).toString(16).toUpperCase() +
            Color.blue(colorInt).toString(16).toUpperCase()
}