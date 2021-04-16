package com.intermarche.moninter.ui.grahiccharter

import android.app.Activity
import android.content.res.Resources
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

    val charterColorItems: List<AutobindedViewModel> = charterColors.map {
        GraphicCharterColorItem(it, resources.getResourceName(it).split("/").last())
    }

    // iterate over all existing : https://stackoverflow.com/questions/3221603/retrieving-all-drawable-resources-from-resources-object

    val isButtonValid = ObservableBoolean(false)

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

class GraphicCharterColorItem(val color: Int, val name: String): AutobindedViewModel {
    override val layout: Int = R.layout.debug_graphic_charter_color_item
    override val variable: Int = BR.model
}