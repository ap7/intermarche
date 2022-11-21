package com.intermarche.moninter.ui.mkp.sellerinfo

import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerEvaluation
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerInfo

data class MkpSellerInfoState(
    val isLoading: Boolean = false,
    val mkpSellerInfo: MkpSellerInfo? = null,
    val error: Int? = null,
    val evaluationList: List<MkpSellerEvaluation> = emptyList(),
) {
    private fun buildTabsList(): List<TabMkpInfo> {
        return mkpSellerInfo?.let {
            val mutableList = mutableListOf<TabMkpInfo>()
            if (it.shippingMkpSellerInfoList.isNotEmpty()) mutableList.add(TabMkpInfo.SHIPPING_MODES)
            if (!it.description.isNullOrBlank()) mutableList.add(TabMkpInfo.DESCRIPTION)
            if (!it.returnPolicy.isNullOrBlank()) mutableList.add(TabMkpInfo.RETURN_POLICY)
            if (this.evaluationList.isNotEmpty()) mutableList.add(TabMkpInfo.REVIEWS)
            mutableList.toList()
        } ?: emptyList()
    }

    val listOfTabs: List<TabMkpInfo> = buildTabsList()
}
