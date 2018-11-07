package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchSignInFragment
import javax.inject.Inject


class AccountNotConnectedFragment : Fragment(), SignInDialog.Callbacks {

    //================================================
    // Companion object
    //================================================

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

    //================================================
    // Fields
    //================================================

    @Inject lateinit var tagManager: TagManager

    @Inject lateinit var viewModel: AccountViewModel

    private val signInButton by bindView<Button>(R.id.sign_in_button)
    private val signUpButton by bindView<Button>(R.id.sign_up_button)

    //================================================
    // Lifecycle
    //================================================

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.account_not_connected_fragment, container, false)
    }

    override fun onAttach(context: Context?) {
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
        setHasOptionsMenu(true)
    }

    override fun onResume() {
        super.onResume()
        tagManager.sendAccountAuthenticationViewTag()
    }

    override fun onCreateOptionsMenu(menu: Menu?, inflater: MenuInflater?) {
        inflater?.inflate(R.menu.authentication_account_menu, menu)
        return super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.authentication_beta -> context?.run { goTo(AccountBetaActivity.createIntent(this)) }
        }
        return super.onOptionsItemSelected(item)
    }

    //================================================
    // Private
    //================================================

    private fun initViews() {
        signInButton.setOnClickListener {
            tagManager.sendAccountAuthenticationTouchTag()
            launchSignInFragment()
        }
        signUpButton.setOnClickListener { context?.run { goTo(SignUpCredentialsActivity.createIntent(this)) } }
    }

    //================================================
    // SignInFragment Callbacks
    //================================================

    override fun onSignInSuccess() {
        callbacks?.onSigninSuccess()
    }

    override fun onSignInFailure() {
        activity?.displaySnackbar(R.string.signin_email_error_dialog_unknown_msg, Snackbar.LENGTH_LONG)
    }
}