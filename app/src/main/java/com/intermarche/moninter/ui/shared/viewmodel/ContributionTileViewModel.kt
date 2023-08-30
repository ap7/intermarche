package com.intermarche.moninter.ui.shared.viewmodel

import android.net.Uri
import android.view.View
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.tools.analytics.LocalImpressionState
import com.intermarche.moninter.tools.analytics.LocalTagManager
import com.intermarche.moninter.tools.analytics.rememberDefaultImpressionState
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.shelves.view.ContributionTileBlocComposable
import com.intermarche.moninter.ui.product.shelves.view.ContributionTileUi
import com.intermarche.moninter.ui.shared.views.product.ItemListModels
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ContributionTileViewModel(
    val contributionTile: ContributionTileUi,
    val redirectHandler: (Uri) -> Unit = {},
    val tagManager: TagManager,
    override val layout: Int = R.layout.contribution_tile_bloc_layout,
    override val variable: Int = BR.model,
) : AutobindedViewModel, ItemListModels {

    override fun equals(other: Any?): Boolean =
        other === this ||
            (other is ContributionTileViewModel && contributionTile == other.contributionTile)

    override fun hashCode(): Int {
        return contributionTile.hashCode()
    }
}

@BindingAdapter("bindContributionTile", requireAll = false)
fun bindContributionTile(
    view: View?,
    viewModel: ContributionTileViewModel?,
) {
    if (view is ComposeView && viewModel != null) {
        view.setContent {
            MonInterTheme {
                CompositionLocalProvider(
                    LocalImpressionState provides rememberDefaultImpressionState(),
                    LocalTagManager provides viewModel.tagManager,
                ) {
                    ContributionTileBlocComposable(
                        onNavigationTileClick = viewModel.redirectHandler,
                        navigationTile = viewModel.contributionTile,
                    )
                }
            }
        }
    }
}
