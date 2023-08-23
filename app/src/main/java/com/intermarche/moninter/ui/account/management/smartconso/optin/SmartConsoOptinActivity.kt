package com.intermarche.moninter.ui.account.management.smartconso.optin

import android.content.Context
import android.os.Bundle
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SmartConsoOptinActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.account.management.smartconso.BaseSmartConsoActivity
import com.intermarche.moninter.ui.account.management.smartconso.onboarding.SmartConsoOnBoardingActivity
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.CGU
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.ONBORDING
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.OPTIN
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.QUESTIONNAIRE
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.RECAP
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.URL
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoPreferencesQuestionnaireActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoOptinViewModelFactory
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import timber.log.Timber
import javax.inject.Inject

class SmartConsoOptinActivity : BaseSmartConsoActivity(R.layout.smart_conso_optin_activity) {

    @Inject
    lateinit var factory: SmartConsoOptinViewModelFactory
    val binding by bind<SmartConsoOptinActivityBinding>(R.id.smart_conso_optin)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        displayUpAsBack(true)
        with(factory.supplyOptinView()) {
            binding.model = this
            redirectionLiveData.observe(
                this@SmartConsoOptinActivity,
                Observer {
                    when (it) {
                        is OPTIN -> Timber.e("redirection unknown")
                        is ONBORDING -> {
                            goTo(SmartConsoOnBoardingActivity.createIntent(this@SmartConsoOptinActivity, null))
                            finish()
                        }
                        is QUESTIONNAIRE -> {
                            goTo(
                                SmartConsoPreferencesQuestionnaireActivity.createIntent(
                                    this@SmartConsoOptinActivity,
                                    smartConsoPreferences = null,
                                ),
                            )
                            finish()
                        }
                        is RECAP -> {
                            finish()
                        }
                        is URL -> {
                            openCustomTab(uri = it.url)
                        }
                        is CGU -> {
                            goToCGU()
                        }
                        else -> {
                            Timber.e("redirection unknown")
                        }
                    }
                },
            )
            updateOptinFailed.observe(
                this@SmartConsoOptinActivity,
                Observer { throwable ->
                    throwable?.let {
                        displaySnackbar(
                            messageString = it.toCommonErrorString(
                                resources,
                                true,
                                showServiceMessage = true,
                            ),
                        )
                    }
                },
            )
        }
    }

    /* ***************** */
/*       Static      */
/* ***************** */

    companion object {
        fun createIntent(source: Context) = source.intentFor<SmartConsoOptinActivity>()
    }
}
