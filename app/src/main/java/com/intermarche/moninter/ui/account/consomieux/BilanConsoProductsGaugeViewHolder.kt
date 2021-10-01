package com.intermarche.moninter.ui.account.consomieux

import android.content.Context
import androidx.core.content.ContextCompat
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.app.MonInterApplication.Companion.getQuantityStringI18N
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.domain.bilanconso.BilanConsoReportEntry
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

const val MATCH_KEY = "match"

class BilanConsoProductsGaugeViewHolder(val entry: BilanConsoReportEntry,
                                        tabSelected: ReportsNavigationTabs,
                                        override val layout: Int = R.layout.bilan_conso_gauge_recap_item,
                                        override val variable: Int = BR.model) : AutobindedViewModel {

    fun getQuantityProducts() = getQuantityStringI18N(
            R.plurals.product_list_header_results_nbr, entry.totalQuantity, entry.totalQuantity
    )

    val wording = if (entry.id == MATCH_KEY) tabSelected.readableListNameID else R.string.conso_mieux_reports_tab_other_desc

    fun getColor(context: Context): Int {
        val color = if (entry.id == MATCH_KEY) R.color.green_dark_innit else R.color.background_grey
        return ContextCompat.getColor(context, color)
    }

}
