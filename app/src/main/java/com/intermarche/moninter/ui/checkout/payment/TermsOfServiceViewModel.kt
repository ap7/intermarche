package com.intermarche.moninter.ui.checkout.payment

import android.content.Context
import android.view.View
import android.widget.CompoundButton
import androidx.databinding.ObservableBoolean
import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.tools.AppVariantConfig
import com.intermarche.moninter.ui.utils.databinding.showMoreMenu

class TermsOfServiceViewModel(
    private val parentViewModel: PaymentViewModel,
    private val userProfile: UserProfile,
    val hasItmCart: Boolean,
    val hasMkpCart: Boolean,
    private val urlOpener: (url: String) -> Unit,
) {
    val hasTosError = ObservableBoolean(false)
    val isTosChecked = MutableLiveData(false)

    fun validateTos(): Boolean {
        hasTosError.set(!(isTosChecked.value ?: false))
        return isTosChecked.value ?: false
    }

    fun showTermsOfSale() {
        if (isMultipleCartsPresent()) {
            return
        }
        // TODO à modifier quand on pourra enregistrer dans le storeId en prod
        if (hasItmCart) {
            openItmCgv()
        } else {
            openMkpCgv()
        }
    }

    fun onCheckedChanged(view: CompoundButton, isChecked: Boolean) {
        isTosChecked.value = isChecked // onCheckChanged appelé avant la mise à jour du champ
        if (validateTos()) {
            parentViewModel.scrollToPaymentMethod()
        }
    }

    fun isMultipleCartsPresent() = hasItmCart && hasMkpCart

    fun getCgvText(context: Context): String {
        val textRes = when {
            isMultipleCartsPresent() -> R.string.payment_tos_mixed

            hasItmCart -> R.string.payment_tos_itm

            else -> R.string.payment_tos_mkp
        }

        return context.getString(textRes)
    }

    private fun openItmCgv() {
        val storeId = userProfile.getAccount()?.storeId ?: return
        urlOpener("${BuildConfig.TOS_BASE_URL}/$storeId")
    }

    private fun openMkpCgv() {
        urlOpener(BuildConfig.TOS_MKP_URL)
    }

    fun onMoreMenuClicked(view: View) {
        view.showMoreMenu(
            if (AppVariantConfig.isMkpEnabled) {
                R.menu.cgv_more_menu
            } else {
                R.menu.cgv_itm_only_more_menu
            },
        ) { itemId ->
            when (itemId) {
                id.cgv_itm -> {
                    openItmCgv()
                    true
                }
                id.cgv_mkp -> {
                    openMkpCgv()
                    true
                }
                else -> false
            }
        }
    }
}
