package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchSignInFragment
import javax.inject.Inject

class AccountNotConnectedFragment : BaseFragment(), SignInDialog.Callbacks {

    // ================================================
    // Companion object
    // ================================================

    companion object {
        fun newInstance() = AccountNotConnectedFragment()
    }

    /* *********************************************
     * Interactions with activity
     * *********************************************/
    interface Callbacks {
        fun onSigninSuccess()
    }

    var callbacks: Callbacks? = null

    // ================================================
    // Fields
    // ================================================

    @Inject
    lateinit var viewModel: AccountViewModel

    private val signInButton by bindView<Button>(R.id.sign_in_button)
    private val signUpButton by bindView<Button>(R.id.sign_up_button)
    private val goToHelpButton by bindView<Button>(R.id.sign_in_go_to_help_button)

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.account_not_connected_fragment, container, false)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        callbacks = context as Callbacks
    }

    override fun onDetach() {
        super.onDetach()
        callbacks = null
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        initViews()
        setHasOptionsMenu(false)
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountAuthenticationViewTag()
    }

    // ================================================
    // Private
    // ================================================

    private fun initViews() {
        signInButton.setOnClickListener {
            tagManager.sendAccountAuthenticationTouchTag()
            (activity as? BaseActivity)?.checkLocalCartAndSignIn() ?: launchSignInFragment()
        }
        signUpButton.setOnClickListener {
            context?.run {
                goTo(
                    SignUpCredentialsActivity.createIntent(
                        this
                    )
                )
            }
        }
        goToHelpButton.setOnClickListener {
            context?.run {
                goTo(
                    AccountHelpActivity.createIntent(
                        this,
                        true
                    )
                )
            }
        }
    }

    // ================================================
    // SignInFragment Callbacks
    // ================================================

    override fun onSignInSuccess() {
        callbacks?.onSigninSuccess()
        tagManager.sendSignInSuccess()
        tagContext.getDataLayer()
    }

    override fun onSignInFailure() {
        activity?.displaySnackbar(
            R.string.signin_email_error_dialog_unknown_msg,
            Snackbar.LENGTH_LONG
        )
    }
}
