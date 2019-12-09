package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.FullFormFragment
import com.intermarche.moninter.ui.account.signup.FullFormModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject


class AccountCompletionFragment : FullFormFragment(isDisplayingTermsOfService = false, actionLabel = R.string.account_completion_cta) {


    companion object {
        fun newInstance() = AccountCompletionFragment()
    }


    override lateinit var form: FullFormModel

    @Inject lateinit var viewModel: AccountCompletionViewModel

    override val validationAction = { viewModel.updateAccount() }

    override val validationCallback = {
        activity.injector.releaseSignUpComponent()
        activity.setResult(Activity.RESULT_OK)
        activity.finish()
    }

    override val errorCallback: () -> Unit = {
    }
    val activity: Activity
        get() = requireActivity()

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.signUpComponent().inject(this)
        form = viewModel.form
    }
}