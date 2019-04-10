package com.intermarche.moninter.ui.account.management

import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.sav.SavTheme
import com.intermarche.moninter.ui.account.management.SavThemeType.APPLICATION
import com.intermarche.moninter.ui.account.management.SavThemeType.AUTRE
import com.intermarche.moninter.ui.account.management.SavThemeType.LIVRAISON
import com.intermarche.moninter.ui.account.management.SavThemeType.PAIEMENT_COMMANDE
import com.intermarche.moninter.ui.account.management.SavThemeType.PROBLEME_TECHNIQUE
import com.intermarche.moninter.ui.account.management.SavThemeType.RECLAMATION_COMMANDE
import com.intermarche.moninter.ui.account.management.SavThemeType.SERVICE
import com.intermarche.moninter.ui.account.management.SavThemeType.SUIVI_COMMANDE
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class AccountSavThemeViewModel(val savTheme: SavTheme,
                               private val onItemClick: ((SavTheme) -> Unit)? = null,
                               override val layout: Int = R.layout.account_sav_theme_item_layout,
                               override val variable: Int = BR.model) : AutobindedViewModel {

    val label = savTheme.label
    var picto = savTheme.pictoRes()

    fun onSavThemeClick(view: View) {
        onItemClick?.invoke(savTheme)
    }
}


fun SavTheme.pictoRes(): Int = when (this.type) {
    SUIVI_COMMANDE.toString() -> R.drawable.ic_sav_suivie_commande
    RECLAMATION_COMMANDE.toString() -> R.drawable.ic_sav_reclamation
    PAIEMENT_COMMANDE.toString() -> R.drawable.ic_sav_payement_facture
    SERVICE.toString() -> R.drawable.ic_sav_demande_client
    LIVRAISON.toString() -> R.drawable.ic_sav_cout_livraison
    APPLICATION.toString() -> R.drawable.ic_sav_remarque
    PROBLEME_TECHNIQUE.toString() -> R.drawable.ic_sav_prob_technique
    AUTRE.toString() -> R.drawable.ic_sav_autre_demande
    else -> R.drawable.ic_sav_empty_state
}

enum class SavThemeType {
    SUIVI_COMMANDE,
    RECLAMATION_COMMANDE,
    PAIEMENT_COMMANDE,
    SERVICE,
    LIVRAISON,
    APPLICATION,
    PROBLEME_TECHNIQUE,
    AUTRE
}