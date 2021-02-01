package com.intermarche.moninter.ui.checkout.payment

import android.widget.CompoundButton
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.UserProfile

class TermsOfServiceViewModel(
        private val userProfile: UserProfile,
        private val urlOpener: (url: String) -> Unit) {
    val hasTosError = ObservableBoolean(false)
    val isTosChecked = MutableLiveData(false)

    fun validateTos(): Boolean {
        hasTosError.set(!(isTosChecked.value?: false))
        return isTosChecked.value?: false
    }

    fun showTermsOfSale() {
        //TODO à modifier quand on pourra enregistrer dans le storeId en prod
        val storeId = userProfile.getAccount()?.storeId ?: return
        urlOpener("${BuildConfig.TOS_BASE_URL}/$storeId")
    }

    fun onCheckedChanged(view: CompoundButton, isChecked: Boolean) {
        isTosChecked.value = isChecked // onCheckChanged appelé avant la mise à jour du champ
        validateTos()
    }
}
