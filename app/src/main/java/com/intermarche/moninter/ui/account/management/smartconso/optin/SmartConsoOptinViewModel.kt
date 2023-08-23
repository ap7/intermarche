package com.intermarche.moninter.ui.account.management.smartconso.optin

import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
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
    private val tagManager: TagManager,
    updateAccountInformationsUseCase: UpdateAccountInformationsUseCase,
) : BaseSmartConsoOptinViewModel(
    accountService,
    userProfile,
    onlinePreferences,
    updateAccountInformationsUseCase,
) {

    init {
        onlinePreferences.onSmartConsoConsetShowed()
    }

    fun onAcceptOptin(view: View?) {
        view?.context?.let {
            tagManager.tagEvent(
                it.getString(R.string.interaction_my_score_optin),
                it.getString(R.string.event_label_accept),
            )
        }
        loading.set(true)
        updateOptinSmartConso(true)
    }

    fun onDeclineOptin(view: View?) {
        view?.context?.let {
            tagManager.tagEvent(
                it.getString(R.string.interaction_my_score_optin),
                it.getString(R.string.event_label_decline),
            )
        }
        onOptinUpdateComplete(false)
    }

    override fun onOptinUpdateComplete(optin: Boolean) {
        super.onOptinUpdateComplete(optin)
        val redirection = if (optin) {
            if (!onlinePreferences.isSmartConsoQuestionnaireOnBoardingShowed()) {
                ONBORDING
            } else {
                QUESTIONNAIRE
            }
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
