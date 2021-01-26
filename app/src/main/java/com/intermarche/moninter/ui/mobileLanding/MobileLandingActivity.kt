package com.intermarche.moninter.ui.mobileLanding

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.AccountMobileLandingActivityBinding
import com.intermarche.moninter.system.CGU_PATH
import com.intermarche.moninter.system.DATA_PATH
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import timber.log.Timber
import java.util.*
import javax.inject.Inject

const val LANDING_KEY = "landing_key"

class MobileLandingActivity : BaseActivity(R.layout.account_mobile_landing_activity) {

    companion object {
        fun createIntent(source: Context, key: String) = source.intentFor<MobileLandingActivity>().apply {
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
        viewModel.getMobileLandingInfos((intent.getStringExtra(LANDING_KEY)
                ?: "").toLowerCase(Locale.getDefault()))
        viewModel.redirectLivedata.observe(this, Observer {
            redirectTo(it)
        })
        viewModel.landingFullyLoaded.observe(this, Observer { loaded ->
            if (loaded) {
                invalidateOptionsMenu()
            } else {
                onBackPressed()
            }
        })
    }

    private fun redirectTo(value: String?) {
        value?.let {
            try {
                when {
                    value.endsWith(CGU_PATH) -> {
                        goToCGU()
                    }
                    value.endsWith(DATA_PATH) -> {
                        goToCookies()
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

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menu?.clear()
        viewModel.getMenuItems().forEach {
            menu?.add(it.value)
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                return true
            }
            else -> {
                val matchingItem = viewModel.getMenuItemFromName(item.title.toString())
                if (matchingItem != null) {
                    redirectTo(matchingItem.actionValue)
                    return true
                } else {
                    super.onOptionsItemSelected(item)
                }
            }
        }
    }

    override fun onBackPressed() {
        goTo(HomeActivity.createIntent(this))
    }
}

@Suppress("unused")
enum class MobileLandingType(val layoutID: Int) {
    TITLE(-1),
    BANNER(R.layout.mobile_landing_banner_tile),
    HEADERTITLE(R.layout.mobile_landing_header_title_tile),
    HEADER(R.layout.mobile_landing_header_tile),
    PARAGRAPH(R.layout.mobile_landing_paragraph_tile),
    IMAGE(R.layout.mobile_landing_image_tile),
    PRIMARYACTION(R.layout.mobile_landing_cta_tile),
    SECONDARYACTION(R.layout.mobile_landing_link_tile),
    MOREMENU(-1),
    NONE(-1);

    companion object {
        fun getEnum(value: String): MobileLandingType {
            return try {
                valueOf(value.toUpperCase(Locale.getDefault()))
            } catch (exception: java.lang.Exception) {
                NONE
            }
        }
    }
}

