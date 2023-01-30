package com.intermarche.moninter.ui.account.management.smartconso.optin

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.UpdateAccountInformationsUseCase
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.ONBORDING
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.QUESTIONNAIRE
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.RECAP

class SmartConsoOptinViewModel(
    accountService: AccountService,
    userProfile: UserProfile,
    onlinePreferences: OnlinePreferences,
    updateAccountInformationsUseCase: UpdateAccountInformationsUseCase
) : BaseSmartConsoOptinViewModel(
    accountService, userProfile, onlinePreferences, updateAccountInformationsUseCase
) {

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
        val redirection = if (optin) {
            if (!onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()) ONBORDING
            else QUESTIONNAIRE
        } else {
            RECAP
        }
        redirectionLiveData.postValue(redirection)
    }

    override fun onOptinUpdateFailed(optin: Boolean, throwable: Throwable) {
        super.onOptinUpdateFailed(optin, throwable)
        updateOptinFailed.value = throwable
    }
}
