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
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.ui.platform.ComposeView
import androidx.core.view.doOnLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.USABILLA_FORM_ID_SES_SURVEY
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActionDelegate
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenActionDelegateImpl
import com.intermarche.moninter.ui.account.management.offline.OfflineScreenCompose
import com.intermarche.moninter.ui.account.signup.credentials.SignUpCredentialsActivity
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.usabilla.UsabillaViewWrapper
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchSignInFragment
import com.intermarche.moninter.utils.show
import kotlin.math.abs

class AccountNotConnectedFragment :
    BaseFragment(),
    OfflineScreenActionDelegate by OfflineScreenActionDelegateImpl() {

    // ================================================
    // Companion object
    // ================================================

    companion object {
        fun newInstance() = AccountNotConnectedFragment()
    }

    // ================================================
    // Fields
    // ================================================
    private val composeContainer by bindView<ComposeView>(R.id.account_not_connected_compose)
    private val legacyContainer by bindView<LinearLayout>(R.id.account_not_connected_container)
    private val savContainer by bindView<LinearLayout>(R.id.help_center_container)
    private val signInButton by bindView<Button>(R.id.sign_in_button)
    private val signUpButton by bindView<Button>(R.id.sign_up_button)
    private val goToHelpButton by bindView<Button>(R.id.sign_in_go_to_help_button)
    private val usabillaCta by bindView<TextView>(R.id.usabilla_cta)

    // ================================================
    // Lifecycle
    // ================================================

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.account_not_connected_fragment, container, false)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews()
        setHasOptionsMenu(true)
        if (FeatureFlippingConfig.isUsabillaIdEnabled()) {
            usabillaCta.doOnLayout {
                it.apply {
                    rotation = 270.toFloat()
                    translationX = ((abs(width - height) / 2)).toFloat()
                    if (visibility != View.VISIBLE) {
                        visibility = View.GONE
                    }
                }
            }
            addUsabillaVerticalCta()
        }
    }

    private fun addUsabillaVerticalCta() {
        (requireActivity() as? BaseActivity)?.let {
            it.usabillaCta = UsabillaViewWrapper(usabillaCta)
            it.loadUsabilla(USABILLA_FORM_ID_SES_SURVEY)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.account_not_connected_menu, menu)
        menu.findItem(AccountActivity.MoreMenuItems.SAV.itemId)?.isVisible =
            (
                FeatureFlippingConfig.isSocialLoginWithGoogleEnabled() ||
                    FeatureFlippingConfig.isSocialLoginWithAppleEnabled()
                ) &&
            FeatureFlippingConfig.isGlobalHelpCenterEnabled()
        return super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            AccountActivity.MoreMenuItems.SAV.itemId -> {
                tagManager.tagAccountMoreMenuInteraction(
                    AccountActivity.MoreMenuItems.SAV.interactionLabel,
                )
                goTo(
                    AccountHelpActivity.createIntent(
                        requireActivity(),
                        true,
                    ),
                )
            }
        }
        return super.onOptionsItemSelected(item)
    }

    // ================================================
    // Private
    // ================================================

    private fun initViews() {
        if (FeatureFlippingConfig.isSocialLoginWithGoogleEnabled() ||
            FeatureFlippingConfig.isSocialLoginWithAppleEnabled()
        ) {
            composeContainer.show()
            legacyContainer.go()
            composeContainer.setContent {
                OfflineScreenCompose(
                    providers = listOf(
                        LoginProvider.Google(),
                        LoginProvider.Apple(),
                        LoginProvider.ITM(),
                    ).filter { it.isActivated },
                    onUserAction = {
                        handleActions(requireActivity(), it, tagManager = tagManager)
                    },
                )
            }
        } else {
            savContainer.apply {
                if (!FeatureFlippingConfig.isGlobalHelpCenterEnabled()) {
                    this.go()
                } else {
                    this.show()
                }
            }
            signInButton.setOnClickListener {
                launchSignInFragment()
            }
            signUpButton.setOnClickListener {
                context?.run {
                    goTo(
                        SignUpCredentialsActivity.createIntent(
                            this,
                        ),
                    )
                }
            }
            goToHelpButton.setOnClickListener {
                context?.run {
                    goTo(
                        AccountHelpActivity.createIntent(
                            this,
                            true,
                        ),
                    )
                }
            }
        }
    }
}
