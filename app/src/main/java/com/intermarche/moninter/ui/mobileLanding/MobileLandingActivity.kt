package com.intermarche.moninter.ui.mobileLanding

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountMobileLandingActivityBinding
import com.intermarche.moninter.system.CGU_PATH
import com.intermarche.moninter.system.DATA_PATH
import com.intermarche.moninter.system.SMART_CONSO_RECAP_PATH
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import timber.log.Timber
import javax.inject.Inject

class MobileLandingActivity : BaseActivity(R.layout.account_mobile_landing_activity) {

    companion object {
        const val LANDING_KEY = "landing_key"

        fun createIntent(source: Context, key: String) =
            source.intentFor<MobileLandingActivity>().apply {
                putExtra(LANDING_KEY, key)
            }
    }

    @Inject
    lateinit var factory: MobileLandingViewModelFactory
    private val viewModel by viewModels<MobileLandingViewModel> { factory }

    private val bindings by bind<AccountMobileLandingActivityBinding>(R.id.mobile_landing_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        bindings.model = viewModel
        viewModel.getMobileLandingInfos(
            (
                intent.getStringExtra(LANDING_KEY)
                    ?: ""
                ),
        )
        viewModel.redirectLivedata.observe(
            this,
        ) {
            trackCtaIfEligible(it)
            redirectTo(it)
        }
        viewModel.landingFullyLoaded.observe(
            this,
        ) { loaded ->
            if (loaded) {
                invalidateOptionsMenu()
            } else {
                onBackPressed()
            }
        }
    }

    private fun trackCtaIfEligible(it: String?) {
        if (it?.contains(SMART_CONSO_RECAP_PATH) == true) {
            tagManager.tagEvent(
                appellant = getString(R.string.interaction_score_innit_perso_score),
                eventLabel = getString(R.string.interaction_score_innit_perso_score_mobile),
            )
        }
    }

    override fun sendScreenTag() {
        screenName = when (intent.getStringExtra(LANDING_KEY)) {
            "smartconso" -> "screen_mobile_landing_consomieux"
            "localProducer" -> "screen_landing_page_local_producer"
            else -> MobileLandingActivity::class.simpleName ?: ""
        }
        super.sendScreenTag()
    }

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private fun redirectTo(value: String?) {
        value?.let {
            try {
                when {
                    value.endsWith(CGU_PATH) -> {
                        goToCGU()
                    }
                    value.endsWith(DATA_PATH) -> {
                        goToPersonalData()
                    }
                    else -> {
                        redirect(Uri.parse(it))
                    }
                }
            } catch (exception: Exception) {
                Timber.e("NPE triggered while clicking on a mobile landing element")
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menu.clear()
        viewModel.getMenuItems().forEach {
            menu.add(it.value)
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> {
                val matchingItem = viewModel.getMenuItemFromName(item.title.toString())
                if (matchingItem != null) {
                    redirectTo(matchingItem.actionValue)
                    true
                } else {
                    super.onOptionsItemSelected(item)
                }
            }
        }
    }

    override fun onBackPressed() {
        if (isTaskRoot) {
            goTo(HomeActivity.createIntent(this))
            finish()
        } else {
            super.onBackPressed()
        }
    }
}
