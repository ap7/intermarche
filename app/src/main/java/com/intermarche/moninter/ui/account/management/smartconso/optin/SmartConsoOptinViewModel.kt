package com.intermarche.moninter.ui.account.management.smartconso.optin

import androidx.lifecycle.MutableLiveData
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.smartconso.SmartConsoPreferencesRepository
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.ONBORDING
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.QUESTIONNAIRE
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.RECAP

class SmartConsoOptinViewModel(accountService: AccountService,
                               userProfile: UserProfile,
                               onlinePreferences: OnlinePreferences) : BaseSmartConsoOptinViewModel(accountService, userProfile, onlinePreferences) {


    val updateOptinFieldLiveData: MutableLiveData<Throwable> = MutableLiveData()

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
            redirectionLiveData.value = if (!onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()) ONBORDING() else QUESTIONNAIRE()
        } else {
            redirectionLiveData.value = RECAP()
        }
    }

    override fun onOptinUpdateFailed(optin: Boolean, throwable: Throwable) {
        super.onOptinUpdateFailed(optin, throwable)
        updateOptinFieldLiveData.value = throwable
    }

}
