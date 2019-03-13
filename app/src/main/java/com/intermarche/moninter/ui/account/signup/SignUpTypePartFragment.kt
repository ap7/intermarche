package com.intermarche.moninter.ui.account.signup

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.databinding.FullFormLayoutBinding
import com.intermarche.moninter.ui.account.activation.EmailActivationActivity
import com.intermarche.moninter.ui.account.signup.SignUpViewModel.Listener
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject


class SignUpTypePartFragment : Fragment(), Listener {

    companion object {
        fun newInstance() = SignUpTypePartFragment()
    }

    val activity: Activity
        get() = requireActivity()

    @Inject
    lateinit var viewModel: SignUpViewModel

    @Inject
    lateinit var tagManager: TagManager

    private lateinit var binding: FullFormLayoutBinding
    private var alertDialog: AlertDialog? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = DataBindingUtil.inflate(inflater, R.layout.full_form_layout, container, true)
        tagManager.sendSecondViewCreateAccountParticular()
        return binding.root
    }

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.signUpComponent().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding.model = viewModel
    }

    override fun onResume() {
        super.onResume()
        viewModel.listener = this
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.listener === this) {
            viewModel.listener = null
        }
        alertDialog?.dismiss()
    }

    override fun onAccountCreated() {
        activity.goTo(EmailActivationActivity.createFirstStepIntent(activity, viewModel.form.email!!))
        activity.injector.releaseSignUpComponent()
        activity.finish()
    }

    override fun onError(error: Throwable) {
        activity.displaySnackbar(error.toCommonErrorStringRes(true))
    }

    override fun onMissingMandatoryInfoError() {
        alertDialog = activity.showAlertDialog {
            setTitle(R.string.signup_form_alert_title)
            setMessage(R.string.signup_form_alert_body)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }

}
