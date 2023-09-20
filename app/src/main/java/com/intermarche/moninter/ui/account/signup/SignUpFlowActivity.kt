package com.intermarche.moninter.ui.account.signup

import android.content.Context
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.navigation.fragment.NavHostFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.signup.credentials.legacy.SignUpCredentialsActivity
import com.intermarche.moninter.ui.checkout.signup.CheckoutSignUpCredentialsActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import proguard.annotation.Keep

class SignUpFlowActivity : BaseActivity(R.layout.signup_flow_activity) {

    companion object {
        const val ARG_IS_FIRST_STARTUP = "isFirstStartup"
        const val ARG_FLOW_TYPE = "flowType"
        fun createIntent(
            source: Context,
            isFirstStartup: Boolean = false,
            flowType: FlowType = FlowType.ACCOUNT,
        ) = if (FeatureFlippingConfig.isNewAccountCreationUiEnabled()) {
            source.intentFor<SignUpFlowActivity>().apply {
                putExtras(
                    bundleOf(
                        ARG_IS_FIRST_STARTUP to isFirstStartup,
                        ARG_FLOW_TYPE to flowType,
                    ),
                )
            }
        } else {
            if (flowType == FlowType.CHECKOUT) {
                CheckoutSignUpCredentialsActivity.createIntent(source)
            } else {
                SignUpCredentialsActivity.createIntent(source, isFirstStartup)
            }
        }
    }

    private val navHostFragment: NavHostFragment by lazy {
        supportFragmentManager.findFragmentById(R.id.signup_flow_fragment_container)
            as NavHostFragment
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        navHostFragment.navController
            .setGraph(R.navigation.signup_flow_nav_graph, intent.extras)
    }
}

@Keep
enum class FlowType(val numberOfSteps: Int) {
    CHECKOUT(SIGNUP_FOUR_STEPS), ACCOUNT(SIGNUP_FOUR_STEPS)
}

const val SIGNUP_FOUR_STEPS = 4
