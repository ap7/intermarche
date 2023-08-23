package com.intermarche.moninter.ui.shared.viewmodel

import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.productcell.MatchaWineBlocCompose
import com.intermarche.moninter.ui.product.productcell.WineProposalUiData
import com.intermarche.moninter.ui.shared.views.product.ItemListModels
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.wine.WineShelfItem

class WineProposalViewModel(
    val wineProposalUiData: WineProposalUiData,
    val redirectHandler: (WineShelfItem) -> Unit = {},
    override val layout: Int = R.layout.contribution_tile_bloc_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel, ItemListModels {

    override fun equals(other: Any?): Boolean =
        other === this ||
            (other is WineProposalViewModel && wineProposalUiData == other.wineProposalUiData)

    override fun hashCode(): Int {
        return wineProposalUiData.hashCode()
    }
}

@BindingAdapter("bindWineProposal", requireAll = false)
fun bindWineProposal(
    view: View?,
    viewModel: WineProposalViewModel?,
) {
    if (view is ComposeView && viewModel != null) {
        view.setContent {
            MonInterTheme {
                MatchaWineBlocCompose(
                    data = viewModel.wineProposalUiData,
                    onClick = viewModel.redirectHandler,
                )
            }
        }
    }
}
