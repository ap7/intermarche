package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.lifecycle.Observer
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.google.android.material.tabs.TabLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_REPORTS_INNIT
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.databinding.BilanReportsActivityBinding
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.store.shop.PROMOTION_SHOP_ID
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.product.ScoreInnitExplanationDialogFragment
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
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

    private val listenerTabsNavigation = object : TabLayout.OnTabSelectedListener {
        override fun onTabSelected(tab: TabLayout.Tab?) {
            (tab?.tag as? ReportsNavigationTabs)?.let {
                viewModel.tabChanged(it)
            }
        }

        override fun onTabUnselected(tab: TabLayout.Tab?) {
        }

        override fun onTabReselected(tab: TabLayout.Tab?) {

        }
    }

    private val bindings by bind<BilanReportsActivityBinding>(R.id.bilan_reports_layout)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        bindings.model = viewModel
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel.livedataRedirection.observe(this, Observer {
            it?.let { redirection ->
                when (redirection) {
                    SavingsRedirection.QUESTIONNAIRE -> {
                        goTo(SmartConsoPrefencesRecapActivity.createIntent(this))
                    }
                    SavingsRedirection.SHOPPING -> {
                        goTo(ShopActivity.createIntent(this, PROMOTION_SHOP_ID, contextType = Type.ACCOUNT))
                    }
                }
            }
        })

        viewModel.centerPieClicked.observe(this, Observer {
            ScoreInnitExplanationDialogFragment.newInstance(customScore = it, bilanConso = true).apply {
                this.show(supportFragmentManager, "InnitExplanationDialogFragment")
            }
        })

        viewModel.ordersSorted.observe(this, Observer {
            setData(it)
        })

        lifecycle.addObserver(viewModel)
        viewModel.trackingScreen.observe(this, Observer {
            tagContext.updateConsumptionTypeKey(getString(viewModel.currentTab.readableNameID).toSlugify())
            tagManager.tagScreenView(this, it)
        })
        viewModel.trackingInteraction.observe(this, Observer {
            tagManager.tagEvent(this, getString(it.first), if (it.second.isNotEmpty()) it.second else null)
        })
        viewModel.tabsToDisplay.observe(this, Observer {
            bindings.navBarSectionsReports.removeAllTabs()
            bindings.navBarSectionsReports.addOnTabSelectedListener(listenerTabsNavigation)
            it.forEachIndexed { index, reportsNavigationTabs ->
                bindings.navBarSectionsReports.addTab(bindings.navBarSectionsReports.newTab())
                bindings.navBarSectionsReports.getTabAt(index)?.apply {
                    text = getString(reportsNavigationTabs.readableNameID)
                    tag = reportsNavigationTabs
                }

            }
        })
        initChart()
    }

    private fun initChart() {
        bindings.pieChart.apply {
            isDrawHoleEnabled = true
            setDrawEntryLabels(false)
            description.isEnabled = false
            legend.isEnabled = false
            isRotationEnabled = false
            rotationAngle = 0f
            holeRadius = 65f
        }
    }

    private fun setData(count: List<Pair<ScoreLevel, Int>>) {
        val entries: ArrayList<PieEntry> = ArrayList()
        val colorsSet: ArrayList<Int> = ArrayList()

        count.forEach {
            val pieEntry = PieEntry(it.second.toFloat(), it.first.labelHeader)
            entries.add(pieEntry)
            colorsSet.add(Color.parseColor(it.first.color))
        }

        val dataSet = PieDataSet(entries, "").apply {
            setDrawIcons(false)
            sliceSpace = 2f
            selectionShift = 0f
            colors = colorsSet
            setDrawValues(false)
        }

        bindings.pieChart.apply {
            data = PieData(dataSet)
            highlightValues(null)
            invalidate()
        }
    }


    override fun sendScreenTag() {
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) onBackPressed()
        return super.onOptionsItemSelected(item)
    }
}
