package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchSignInFragment

class AccountNotConnectedFragment : BaseFragment() {

    // ================================================
    // Companion object
    // ================================================

    companion object {
        fun newInstance() = AccountNotConnectedFragment()
    }

    // ================================================
    // Fields
    // ================================================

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
}
