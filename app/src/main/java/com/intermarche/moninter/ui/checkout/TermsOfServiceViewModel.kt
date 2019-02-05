package com.intermarche.moninter.ui.checkout

import android.widget.CompoundButton
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.Listener
import com.intermarche.moninter.utils.android.toHtmlSpanned

class TermsOfServiceViewModel(private val userProfile: UserProfile, var listener: Listener?, val resources: AndroidResources) {

    val hasTosError = ObservableBoolean(false)
    val isTosChecked = ObservableBoolean(false)

    fun validateTos(): Boolean {
        hasTosError.set(!isTosChecked.get())
        return isTosChecked.get()
    }

    val termsOfService = resources.getString(R.string.payment_tos).toHtmlSpanned()

    fun showTermsOfSale() {
        //TODO à modifier quand on pourra enregistrer dans le storeId en prod
        val storeId = userProfile.getAccount()?.storeId ?: return
        listener?.onRequestTermsOfSale("${BuildConfig.TOS_BASE_URL}/$storeId")
    }

    fun onCheckedChanged(view: CompoundButton, isChecked: Boolean) {
        isTosChecked.set(isChecked) // onCheckChanged appelé avant la mise à jour du champ
        validateTos()
    }
}
