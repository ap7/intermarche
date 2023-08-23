package com.intermarche.moninter.ui.account.signout

import android.app.Activity
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.SignOutActivity
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.goTo

interface SocialAccountSignoutDelegate {
    fun handleSocialAccountSignOutPopup(
        activity: Activity,
        fromAccountCreation: Boolean,
    )
}

class SocialAccountSignoutDelegateImpl : SocialAccountSignoutDelegate {
    override fun handleSocialAccountSignOutPopup(
        activity: Activity,
        fromAccountCreation: Boolean,
    ) {
        if (fromAccountCreation) {
            activity.showAlertDialog {
                setTitle(R.string.signup_account_incomplete_back_popup_title)
                setMessage(R.string.signup_account_incomplete_back_popup_message)
                setPositiveButton(
                    R.string.cancel,
                ) { dialog, _ ->
                    dialog.dismiss()
                }
                setNegativeButton(R.string.quitter) { dialog, _ ->
                    activity.goTo(
                        SocialAccountCompletionActivity.finishSocialAccountCompletion(
                            activity,
                            false,
                        ),
                    )
                    dialog.dismiss()
                }
            }
        } else {
            activity.showAlertDialog {
                setTitle(R.string.signup_account_incomplete_completion_popup_title)
                setMessage(R.string.signup_account_incomplete_completion_popup_message)
                setPositiveButton(
                    R.string.common_continue,
                ) { dialog, _ ->
                    activity.goTo(SocialAccountCompletionActivity.createIntent(activity))
                    dialog.dismiss()
                }
                setNegativeButton(R.string.giveup) { dialog, _ ->
                    activity.goTo(
                        SignOutActivity.createIntent(activity),
                    )
                    dialog.dismiss()
                }
            }
        }
    }
}
