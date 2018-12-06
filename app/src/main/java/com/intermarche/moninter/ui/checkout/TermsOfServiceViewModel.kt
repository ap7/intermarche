package com.intermarche.moninter.ui.checkout

import android.widget.CompoundButton
import androidx.databinding.ObservableBoolean
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.ui.checkout.payment.PaymentViewModel.Listener

class TermsOfServiceViewModel(private val userProfile: UserProfile, var listener: Listener?) {

    val hasTosError = ObservableBoolean(false)
    val isTosChecked = ObservableBoolean(false)

    fun validateTos(): Boolean {
        hasTosError.set(!isTosChecked.get())
        return isTosChecked.get()
    }

    fun showTermsOfSale() {
        //TODO à modifier quand on pourra enregistrer dans le storeId en prod
        val storeId = userProfile.getAccount()?.driveStoreId ?: return
        listener?.onRequestTermsOfSale("${BuildConfig.TOS_BASE_URL}/$storeId")
    }

    fun onCheckedChanged(view: CompoundButton, isChecked: Boolean) {
        isTosChecked.set(isChecked) // onCheckChanged appelé avant la mise à jour du champ
        validateTos()
    }
}
