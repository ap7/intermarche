package com.intermarche.moninter.ui.account.legal.notice.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.intermarche.moninter.R
import javax.inject.Inject

data class LegalNoticeItem(
    @StringRes
    val title: Int,
    @DrawableRes val icon: Int,
    val action: LegalNoticeAction
)

sealed class LegalNoticeAction {
    data class NavigateToWebTab(val url: String) : LegalNoticeAction()
    object NavigateToCguFid : LegalNoticeAction()
}

interface LegalNoticeMapper {
    fun map(itmCgvUrl: String, marketPlaceCguUrl: String): List<LegalNoticeItem>
}

class LegalNoticeMapperImpl @Inject constructor() : LegalNoticeMapper {

    override fun map(itmCgvUrl: String, marketPlaceCguUrl: String): List<LegalNoticeItem> = listOf(
        LegalNoticeItem(
            title = R.string.account_legal_notice_cgv_title,
            icon = R.drawable.ic_account_legal_notice_form,
            action = LegalNoticeAction.NavigateToWebTab(itmCgvUrl)
        ),
        LegalNoticeItem(
            title = R.string.account_legal_notice_market_place_title,
            icon = R.drawable.ic_account_legal_notice_market_place,
            action = LegalNoticeAction.NavigateToWebTab(marketPlaceCguUrl)
        ),
        LegalNoticeItem(
            title = R.string.account_legal_notice_cgu_fid_title,
            icon = R.drawable.ic_account_legal_notice_fidelity_card,
            action = LegalNoticeAction.NavigateToCguFid
        )
    )
}
