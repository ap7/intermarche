package com.intermarche.moninter.ui.account.management.smartconso.optin

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SmartConsoOptinActivityBinding
import com.intermarche.moninter.system.USABILLA_EVENT_REQUEST_CODE
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.smartconso.onboarding.SmartConsoOnBoardingActivity
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.ONBORDING
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.OPTIN
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.QUESTIONNAIRE
import com.intermarche.moninter.ui.account.management.smartconso.optin.SmartConsoRedirection.RECAP
import com.intermarche.moninter.ui.account.management.smartconso.questionnaire.SmartConsoPreferencesQuestionnaireActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoOptinViewModelFactory
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import timber.log.Timber
import javax.inject.Inject

class SmartConsoOptinActivity : BaseActivity(R.layout.smart_conso_optin_activity) {

    @Inject
    lateinit var factory: SmartConsoOptinViewModelFactory
    val binding by bind<SmartConsoOptinActivityBinding>(R.id.smart_conso_optin)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        displayUpAsBack(true)
        with(factory.supplyOptinView()) {
            binding.model = this
            redirectionLiveData.observe(this@SmartConsoOptinActivity, androidx.lifecycle.Observer {
                when (it) {
                    is OPTIN -> Timber.e("redirection unknown")
                    is ONBORDING -> {
                        goTo(SmartConsoOnBoardingActivity.createIntent(this@SmartConsoOptinActivity))
                        finish()
                    }
                    is QUESTIONNAIRE -> {
                        goTo(SmartConsoPreferencesQuestionnaireActivity.createIntent(this@SmartConsoOptinActivity, smartConsoPreferences = null), USABILLA_EVENT_REQUEST_CODE)
                        finish()
                    }
                    is RECAP -> {
                        finish()
                    }
                    else -> {
                        Timber.e("redirection unknown")
                    }
                }

            })
        }


    }

    /* ***************** */
/*       Static      */
/* ***************** */

    companion object {
        fun createIntent(source: Context) = source.intentFor<SmartConsoOptinActivity>()
    }
}


