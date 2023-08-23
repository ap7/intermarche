package com.intermarche.moninter.ui.mkp.sellerinfo

import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerEvaluation
import com.intermarche.moninter.domain.mkpsellerinfo.MkpSellerInfo
import com.intermarche.moninter.ui.mkp.selleroffer.SellerOfferUiData

data class SellerInfoContent(
    val listOfTabs: List<TabMkpInfo> = emptyList(),
    val headerUiData: SellerOfferUiData,
    val evaluationList: List<MkpSellerEvaluation> = emptyList(),
    val mkpSellerInfo: MkpSellerInfo,
    val showFooter: Boolean,
)

fun buildTabsList(
    mkpSellerInfo: MkpSellerInfo,
    evaluationList: List<MkpSellerEvaluation> = emptyList(),
): List<TabMkpInfo> {
    return with(mkpSellerInfo) {
        val mutableList = mutableListOf<TabMkpInfo>()
        if (shippingMkpSellerInfoList.isNotEmpty()) {
            mutableList.add(
                TabMkpInfo.SHIPPING_MODES,
            )
        }
        if (!description.isNullOrBlank()) mutableList.add(TabMkpInfo.DESCRIPTION)
        if (!returnPolicy.isNullOrBlank()) mutableList.add(TabMkpInfo.RETURN_POLICY)
        if (evaluationList.isNotEmpty()) mutableList.add(TabMkpInfo.REVIEWS)
        mutableList.toList()
    }
}
