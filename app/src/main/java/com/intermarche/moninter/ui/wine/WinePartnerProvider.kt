package com.intermarche.moninter.ui.wine

import android.os.Parcelable
import androidx.annotation.Keep
import androidx.compose.ui.platform.ComposeView
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.pdm.OrderPurchaseTagInfos
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.product.productcell.WineProposalUiData
import com.intermarche.moninter.ui.wine.BeverageConfigWorld.BEER
import com.intermarche.moninter.ui.wine.BeverageConfigWorld.SPIRIT
import com.intermarche.moninter.ui.wine.BeverageConfigWorld.WINE
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.parcelize.Parcelize

interface WinePartnerProvider {

    val backNavigationResultFlow: SharedFlow<Boolean>
    fun fetchWineProposal(
        idCategory: String? = null,
        idFamille: String? = null,
        idShop: String? = null,
    ): WineShelfItem?

    fun trackWineProposalImpression()

    fun trackPurchaseEnds(orderPurchaseTagInfos: OrderPurchaseTagInfos)

    fun updateCurrentItem(configWorld: WineShelfItem, container: ComposeView)

    fun navigateBack()
}

@Keep
class WineProposalFatalException(override val message: String?) : UnsupportedOperationException()

@Parcelize
@Keep
data class WineShelfItem(val shelfId: String, val type: BeverageConfigWorld) : Parcelable

fun WineShelfItem?.mapToUi(): WineProposalUiData? = this?.let { wineItem ->
    val (label, icon) = when (wineItem.type) {
        BEER -> R.string.shelf_wine_proposal_beer_cta to R.drawable.ic_wine_proposal_beer
        SPIRIT -> R.string.shelf_wine_proposal_spirit_cta to R.drawable.ic_wine_proposal_spirits
        WINE -> R.string.shelf_wine_proposal_wine_cta to R.drawable.ic_wine_proposal_wine
    }
    WineProposalUiData(
        actionLabel = stringRes(label),
        icon = icon,
        wineShelfItem = wineItem,
    )
}

@Keep
enum class BeverageConfigWorld {
    BEER, SPIRIT, WINE
}
