package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.intermarche.moninter.R
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.databinding.BilanReportsActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.product.GaugeExplanationDialogFragment
import com.intermarche.moninter.ui.product.ScoreInnitExplanationDialogFragment
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class BilanConsoReportsActivity : NavigableActivity(R.layout.bilan_reports_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<BilanConsoReportsActivity>()
    }

    @Inject
    lateinit var factory: BilanConsoReportsViewModelFactory
    private val viewModel by viewModels<BilanConsoReportsViewModel> { factory }

    private val bindings by bind<BilanReportsActivityBinding>(R.id.bilan_reports_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        bindings.model = viewModel
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel.livedataRedirection.observe(
            this,
            Observer {
                it?.let { redirection ->
                    when (redirection) {
                        SavingsRedirection.QUESTIONNAIRE -> {
                            goTo(SmartConsoPrefencesRecapActivity.createIntent(this))
                        }
                        SavingsRedirection.SHOPPING -> {
                            goTo(ProductUniversesActivity.createIntent(this))
                        }
                        SavingsRedirection.FID -> Unit
                    }
                }
            }
        )
        viewModel.tabsToDisplay.observe(
            this,
            Observer {
                val previousTab = viewModel.tabsToDisplay.value?.indexOf(viewModel.currentTab) ?: 0
                initViewPager(it)
                bindings.pager.setCurrentItem(previousTab, false)
            }
        )
        viewModel.centerPieClicked.observe(
            this,
            Observer {
                ScoreInnitExplanationDialogFragment.newInstance(customScore = it, bilanConso = true)
                    .apply {
                        this.show(supportFragmentManager, "InnitExplanationDialogFragment")
                    }
            }
        )
        viewModel.gaugeClicked.observe(
            this,
            Observer {
                GaugeExplanationDialogFragment.newInstance(it).apply {
                    this.show(supportFragmentManager, "GaugeExplanationDialogFragment")
                }
            }
        )
        viewModel.trackingScreen.observe(
            this,
            Observer {
                tagContext.updateConsumptionTypeKey(getString(viewModel.currentTab.readableNameID).toSlugify())
                tagManager.tagScreenView(it)
            }
        )
        viewModel.trackingInteraction.observe(
            this,
            Observer {
                tagManager.tagEvent(
                    getString(it.first),
                    if (it.second.isNotEmpty()) it.second else null
                )
            }
        )
        viewModel.dateSelected.observe(
            this,
            Observer {
                if (viewModel.hasDateChanged()) {
                    tagManager.tagEvent(
                        getString(R.string.interaction_details_conso_date),
                        getString(it.wording).toSlugify()
                    )
                    bindings.spinnerEmptyState.setSelection(
                        BilanConsoDateSelected.values().indexOf(it)
                    )
                    viewModel.loadInfos()
                }
            }
        )
        initViewPager()
        lifecycle.addObserver(viewModel)
    }

    private fun initViewPager(listTabs: List<ReportsNavigationTabs> = emptyList()) {
        bindings.pager.adapter = BilanConsoReportAdapter(this, listTabs)
        if (listTabs.isNotEmpty()) {
            bindings.pager.offscreenPageLimit = listTabs.size
        }
        TabLayoutMediator(bindings.tabLayout, bindings.pager) { tab, position ->
            viewModel.tabsToDisplay.value?.get(position)?.let {
                tab.text = getString(it.readableNameID)
                tab.tag = it
            }
        }.attach()
        bindings.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabReselected(tab: TabLayout.Tab?) {}

            override fun onTabUnselected(tab: TabLayout.Tab?) {}

            override fun onTabSelected(tab: TabLayout.Tab?) {
                val navTab = tab?.tag as? ReportsNavigationTabs
                viewModel.tabChanged(
                    navTab,
                    getString(navTab?.readableNameID ?: R.string.conso_mieux_reports_tab_score)
                )
            }
        })
    }

    override fun sendScreenTag() {
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}

const val TAB_OBJECT = "report_tab_value"

class BilanConsoReportAdapter(
    activity: BaseActivity,
    private var listTabs: List<ReportsNavigationTabs>
) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = listTabs.size

    override fun createFragment(position: Int): Fragment {
        val fragment = BilanConsoReportsFragment()
        fragment.arguments = Bundle().apply {
            putSerializable(TAB_OBJECT, listTabs[position])
        }
        return fragment
    }
}
