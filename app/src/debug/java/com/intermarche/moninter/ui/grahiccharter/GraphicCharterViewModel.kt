package com.intermarche.moninter.ui.grahiccharter

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.view.View
import androidx.core.content.ContextCompat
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

class GraphicCharterViewModel(private var context: Context?) {
    private val otherColors = listOf(
        R.color.red_innit_avoid,
        R.color.grey_init,
        R.color.grey_init_background,
        R.color.smart_conso_progression_start_color,
        R.color.smart_conso_progression_end_color,
        R.color.orange_dark_innit,
        R.color.ext_innit,
        R.color.green_dark_innit,

        R.color.scan_orange,

        R.color.gas_SP95_E10,
        R.color.gas_SP98,
        R.color.gas_SP95,
        R.color.gas_E85,
        R.color.gas_GAZOLE,
        R.color.gas_GPL,

        R.color.tgtg_red,
        R.color.transparent,
        R.color.transparent_white,
        R.color.benefit_voucher_transparent,
        R.color.cart_footer_disabled,
        R.color.white_unavailable,
    )

    val otherColorItems: List<AutobindedViewModel> by lazy {
        context?.let { safeContext ->
            otherColors.map {
                GraphicCharterColorItem(
                    it, safeContext.resources.getResourceName(it).split("/").last(),
                    ContextCompat.getColor(safeContext, it),
                )
            }
        } ?: emptyList()
    }

    // iterate over all existing : https://stackoverflow.com/questions/3221603/retrieving-all-drawable-resources-from-resources-object

    val isButtonValid = ObservableBoolean(false)
    val isButtonLoading = ObservableBoolean(false)

    val emptyStates: List<AutobindedViewModel> by lazy {
        listOf(
            LoaderAutobindedViewModel(),
            EmptyStateViewModel(
                titleRes = R.string.error_no_network_title,
                actions = listOf(ActionViewModel(string.retry, { })),
            ),
        )
    }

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
            setMessage(
                "Utilisée pour informer l'utilisateur (erreur impactantes sur son parcours, ...)",
            )
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

    fun showSnackBar(view: View) {
        (view.context as? Activity)?.displaySnackbar(
            messageString = "Un message d'erreur",
            duration = Snackbar.LENGTH_SHORT,
        )
    }

    fun showSnackBarWithRetry(view: View) {
        (view.context as? Activity)?.displaySnackbar(
            messageString = "Un message d'erreur avec retry",
            actionLabelRes = R.string.retry,
        ) {}
    }

    fun dispose() {
        context = null
    }
}

class GraphicCharterColorItem(val color: Int, val name: String, colorInt: Int) :
    AutobindedViewModel {
    override val layout: Int = R.layout.debug_graphic_charter_color_item
    override val variable: Int = BR.model

    val hex: String = "#" + Color.alpha(colorInt).toString(16).uppercase() +
        Color.red(colorInt).toString(16).uppercase() +
        Color.green(colorInt).toString(16).uppercase() +
        Color.blue(colorInt).toString(16).uppercase()
}
