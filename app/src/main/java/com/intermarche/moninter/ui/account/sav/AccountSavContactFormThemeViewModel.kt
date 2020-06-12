package com.intermarche.moninter.ui.account.sav

import android.view.View
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.sav.ContactFormTheme
import com.intermarche.moninter.domain.sav.SavContactFormThemeType
import com.intermarche.moninter.domain.sav.SavContactFormThemeType.*
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class AccountSavContactFormThemeViewModel(private val contactFormTheme: ContactFormTheme,
                                          private val onItemClick: ((ContactFormTheme) -> Unit)? = null,
                                          override val layout: Int = R.layout.account_sav_contact_form_theme_item_layout,
                                          override val variable: Int = BR.model) : AutobindedViewModel {

    val label = contactFormTheme.name
    var picto = contactFormTheme.pictoRes()

    fun onThemeClick(view: View) {
        onItemClick?.invoke(contactFormTheme)
    }
}

fun ContactFormTheme.pictoRes(): Int = when (this.pictogramName) {
    User -> R.drawable.ic_contact_form_user
    BasktClick -> R.drawable.ic_contact_form_achat_ligne
    Loyalty -> R.drawable.ic_contact_form_carte_fid
    Promo -> R.drawable.ic_contact_form_partenaire
    Store -> R.drawable.ic_contact_form_store
    Gift -> R.drawable.ic_contact_form_cadeau
    Conso -> R.drawable.ic_contact_form_contact_us
    Services -> R.drawable.ic_contact_form_services
    RentCar -> R.drawable.ic_contact_form_services_location_de_vehicule
    Ticket -> R.drawable.ic_contact_form_billetterie
    Camera -> R.drawable.ic_contact_form_services_developpement_photo
    else -> R.drawable.ic_sav_empty_state
}
