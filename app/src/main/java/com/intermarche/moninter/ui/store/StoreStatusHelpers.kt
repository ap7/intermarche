package com.intermarche.moninter.ui.store

import androidx.fragment.app.FragmentManager
import androidx.appcompat.app.AppCompatActivity
import android.view.View
import androidx.fragment.app.FragmentActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.loyalty.LoyaltyException
import com.intermarche.moninter.domain.loyalty.LoyaltyException.Type.CANCELED
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserShouldChooseBetween
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.status.ChooseBetweenStoresDialogFragment
import com.intermarche.moninter.ui.store.status.GotoStoreLocatorDialogFragment
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.rootView

fun BaseActivity.handleStoreStatus(storeStatus: StoreStatus, snackbarLocation: View = rootView) {
    when (storeStatus) {
        is UserShouldChoose -> showStoreLocatorDialog(supportFragmentManager)
        is UserShouldChooseBetween -> showChooserDialog(supportFragmentManager, storeStatus)
        is StoreStatusUnknown -> showErrorSnackbar(snackbarLocation, storeStatus)
        is StorePresent -> {
            storeStatus.loyaltyException?.let {
                if (it.type == CANCELED) {
                    showLoyaltyCardCanceled()
                }
            }
        }
    }
}

fun BaseActivity.showLoyaltyCardCanceled() {
    if (!(dialogLoyaltyCanceled != null && dialogLoyaltyCanceled?.isShowing == true)) {
        tagManager.sendAlertTag(TagManager.ALERT_CARD_CANCELED)
        if (!isFinishing) {
            this.showAlertDialog {
                setTitle(getString(R.string.card_loyalty_canceled_title_dialog))
                setMessage(getString(R.string.card_loyalty_canceled_message_dialog))
                setPositiveButton(getString(R.string.card_loyalty_canceled_button_positive_dialog)) { _, _ ->
                    startActivity(LoyaltyActivity.createIntent(this@showLoyaltyCardCanceled))

                }
                setNegativeButton(getString(R.string.card_loyalty_canceled_button_cancel)) { dialog, _ ->
                    dialog.dismiss()
                }
                setCancelable(true)
            }
        }
    }
}


private const val TAG_STORE_LOCATOR_DIALOG = "TAG_STORE_LOCATOR_DIALOG"
private const val TAG_CHOOSER_DIALOG = "TAG_STORE_CHOOSER_DIALOG"

private fun showStoreLocatorDialog(supportFragmentManager: FragmentManager) {
    if (supportFragmentManager.findFragmentByTag(TAG_STORE_LOCATOR_DIALOG) == null) {
        GotoStoreLocatorDialogFragment.newInstance().show(supportFragmentManager, TAG_STORE_LOCATOR_DIALOG)
    }
}


private fun showChooserDialog(supportFragmentManager: FragmentManager, storeStatus: UserShouldChooseBetween) {
    if (supportFragmentManager.findFragmentByTag(TAG_CHOOSER_DIALOG) == null) {
        ChooseBetweenStoresDialogFragment.newInstance(storeStatus.stores)
                .apply {
                    val loyaltyException = storeStatus.loyaltyException
                    if (loyaltyException != null && loyaltyException.type == CANCELED) {
                        dialog?.setOnDismissListener {
                            val activityParent = activity
                            if (activityParent is BaseActivity)
                                activityParent.showLoyaltyCardCanceled()
                        }
                    }

                    show(supportFragmentManager, TAG_CHOOSER_DIALOG)
                }
    }
}

private fun AppCompatActivity.showErrorSnackbar(snackbarLocation: View, storeStatus: StoreStatusUnknown) {
    displaySnackbar(storeStatus.throwable.toCommonErrorStringRes(), com.google.android.material.snackbar.Snackbar.LENGTH_LONG, snackbarLocation)
}

