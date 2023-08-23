package com.intermarche.moninter.ui.account.legal.notice.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.legal.notice.AccountLegalNoticeActivity.Companion.SCREEN_NAME_LEGAL_NOTICE_ITM
import com.intermarche.moninter.ui.account.legal.notice.AccountLegalNoticeActivity.Companion.SCREEN_NAME_LEGAL_NOTICE_MKP
import javax.inject.Inject

data class LegalNoticeItem(
    @StringRes
    val title: Int,
    @DrawableRes val icon: Int,
    val action: LegalNoticeAction,
)

sealed class LegalNoticeAction(open val type: WebLegalNoticeType) {
    data class NavigateToWebTab(val url: String, override val type: WebLegalNoticeType) :
        LegalNoticeAction(type = type)

    data class NavigateToCguFid(override val type: WebLegalNoticeType) :
        LegalNoticeAction(type = type)

    enum class WebLegalNoticeType(val screenName: String? = null, val interactionTag: String) {
        ITM(
            SCREEN_NAME_LEGAL_NOTICE_ITM,
            "mentions_légales::conditions_générale_de_vente",
        ),
        MKP(
            SCREEN_NAME_LEGAL_NOTICE_MKP,
            "mentions_légales::conditions_générale_marketplace",
        ),
        FID(
            interactionTag = "mentions_légales::conditions_générale_utilisation_fidélité",
        ),
    }
}

interface LegalNoticeMapper {
    fun map(itmCgvUrl: String, marketPlaceCguUrl: String?): List<LegalNoticeItem>
}

class LegalNoticeMapperImpl @Inject constructor() : LegalNoticeMapper {

    override fun map(itmCgvUrl: String, marketPlaceCguUrl: String?): List<LegalNoticeItem> =
        listOfNotNull(
            LegalNoticeItem(
                title = R.string.account_legal_notice_cgv_title,
                icon = R.drawable.ic_account_legal_notice_form,
                action = LegalNoticeAction.NavigateToWebTab(
                    itmCgvUrl,
                    LegalNoticeAction.WebLegalNoticeType.ITM,
                ),
            ),
            marketPlaceCguUrl?.let {
                LegalNoticeItem(
                    title = R.string.account_legal_notice_market_place_title,
                    icon = R.drawable.ic_account_legal_notice_market_place,
                    action = LegalNoticeAction.NavigateToWebTab(
                        marketPlaceCguUrl,
                        LegalNoticeAction.WebLegalNoticeType.MKP,
                    ),
                )
            },
            LegalNoticeItem(
                title = R.string.account_legal_notice_cgu_fid_title,
                icon = R.drawable.ic_account_legal_notice_fidelity_card,
                action = LegalNoticeAction.NavigateToCguFid(
                    LegalNoticeAction.WebLegalNoticeType.FID,
                ),
            ),
        )
}
