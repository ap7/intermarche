package com.intermarche.moninter.ui.mkp.sellerinfo

import androidx.compose.runtime.Composable
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.State.Error
import com.intermarche.moninter.ui.State.Loading
import com.intermarche.moninter.ui.State.Success
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes

@Composable
fun MkpSellerInfoScreen(
    sellerInfoContentState: State<SellerInfoContent>,
    onRetry: () -> Unit,
    seeAllReviews: (Double?) -> Unit,
    seeSellerShop: () -> Unit = {},
) {
    when (sellerInfoContentState) {
        is Error -> EmptyState(
            titleRes = sellerInfoContentState.throwable.toCommonErrorStringRes(),
            primaryActionLabelRes = R.string.retry,
            primaryAction = { onRetry() },
        )
        is Loading -> ItmLoaderLarge()
        is Success -> MkpSellerInfoContentScreen(
            mkpSellerInfoState = sellerInfoContentState.data,
            seeAllReview = seeAllReviews,
            seeSellerShop = seeSellerShop,
        )
    }
}
