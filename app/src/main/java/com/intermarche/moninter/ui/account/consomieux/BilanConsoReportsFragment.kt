package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.BilanReportsFragmentBinding
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportEntry
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.account.consomieux.bilanconso.BilanConsoProductByScoreActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class BilanConsoReportsFragment : BaseFragment() {

    companion object {
        fun createIntent(source: Context) = source.intentFor<BilanConsoReportsFragment>()
    }

    private lateinit var bindings: BilanReportsFragmentBinding

    private val viewModelActivity by lazy {
        ViewModelProvider(requireActivity()).get(BilanConsoReportsViewModel::class.java)
    }

    @Inject
    lateinit var factory: BilanConsoReportsFragmentViewModelFactory
    private val viewModel by viewModels<BilanConsoReportsFragmentViewModel> { factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        injector.appComponent().inject(this)
        bindings =
            DataBindingUtil.inflate(inflater, R.layout.bilan_reports_fragment, container, false)
        bindings.modelActivity = viewModelActivity
        bindings.model = viewModel
        return bindings.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.ordersSorted.observe(viewLifecycleOwner, {
            setData(it)
        })
        viewModel.scoreClicked.observe(viewLifecycleOwner, {
            if (FeatureFlippingConfig.isProduitsCategoriesConsomieuxEnabled()) {
                activity?.let { safeActivity ->
                    goTo(
                        BilanConsoProductByScoreActivity.createIntent(
                            safeActivity,
                            it,
                            viewModelActivity.lastDateRequested
                                ?: BilanConsoDateSelected.CURRENT_MONTH,
                            viewModel.getReportEntryFromScoreLevel(it)
                        )
                    )
                }
            }
        })
        arguments?.takeIf { it.containsKey(TAB_OBJECT) }?.apply {
            (getSerializable(TAB_OBJECT) as? ReportsNavigationTabs)?.let {
                viewModel.currentTab = it
                if (it == ReportsNavigationTabs.SCORE) {
                    initChart()
                }
                viewModel.updateData(viewModelActivity.currentReports)
            }
        }
    }

    private fun initChart() {
        bindings.pieChart.apply {
            isDrawHoleEnabled = true
            setDrawEntryLabels(false)
            description.isEnabled = false
            legend.isEnabled = false
            isRotationEnabled = false
            holeRadius = 65f
        }
    }

    private fun setData(count: List<Pair<ScoreLevel, BilanConsoReportEntry>>) {
        val entries: ArrayList<PieEntry> = ArrayList()
        val colorsSet: ArrayList<Int> = ArrayList()

        count.forEach {
            val pieEntry = PieEntry(it.second.value.toFloat(), it.first.labelHeader)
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
}
