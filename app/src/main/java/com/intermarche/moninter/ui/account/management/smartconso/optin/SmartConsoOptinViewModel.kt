package com.intermarche.moninter.ui.account.management.smartconso.optin

import android.net.Uri
import androidx.databinding.ObservableField
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.ONBORDING
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.QUESTIONNAIRE
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.RECAP
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.CGU
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.URL
import com.intermarche.moninter.ui.utils.databinding.TextViewLinkHandler

class SmartConsoOptinViewModel(accountService: AccountService,
                               userProfile: UserProfile,
                               onlinePreferences: OnlinePreferences) : BaseSmartConsoOptinViewModel(accountService, userProfile, onlinePreferences) {



    val linkClickInterceptor = ObservableField<TextViewLinkHandler>().apply {
        this.set(object : TextViewLinkHandler() {
            override fun onLinkClick(url: String?) {
                url?.let{ it ->
                    redirectionLiveData.value= if (it=="tos") CGU else URL(Uri.parse(it))
                }
            }

        })
    }
    init {
        onlinePreferences.onSmartConsoConsetShowed()
    }

    fun onAcceptOptin() {
        loading.set(true)
        updateOptinSmartConso(true)
    }

    fun onDeclineOptin() {
        onOptinUpdateComplete(false)
    }


    override fun onOptinUpdateComplete(optin: Boolean) {
        super.onOptinUpdateComplete(optin)
        if (optin) {
            redirectionLiveData.value = if (!onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()) ONBORDING else QUESTIONNAIRE
        } else {
            redirectionLiveData.value = RECAP
        }
    }

    override fun onOptinUpdateFailed(optin: Boolean, throwable: Throwable) {
        super.onOptinUpdateFailed(optin, throwable)
        updateOptinFailed.value = throwable
    }

}
