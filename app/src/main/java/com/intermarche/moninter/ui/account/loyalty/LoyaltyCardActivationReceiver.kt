package com.intermarche.moninter.ui.account.loyalty

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.ext.rx.ItmSchedulers
import timber.log.Timber

class LoyaltyCardActivationReceiver(val localPreferences: LocalPreferences, val accountService: AccountService, val userProfile: UserProfile, val activationAction: () -> Unit) : BroadcastReceiver() {

    companion object {
        const val ACTION_ACTIVATION_COLLAPSED = "com.intermarche.action.ACTIVATION_TIME_COLLAPSED"
    }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == ACTION_ACTIVATION_COLLAPSED) {
            requestAccountUpdate()
        }
    }


    private fun requestAccountUpdate() {
        userProfile.getAuthProfile()?.let {
            accountService.fetchAccount(it.accountId)
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .subscribe({
                        localPreferences.removeLsUpdateRequest()
                        activationAction()
                    }, {
                        Timber.e(it)
                        localPreferences.removeLsUpdateRequest()
                    })
        }
    }
}
