package com.intermarche.moninter.ui.mkp.selleroffer

import androidx.compose.runtime.Composable
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState

@Composable
fun MkpSellerOfferScreen(
    sellerScreenState: State<MkpSellerOfferState>,
    onSellerOfferReviewClick: () -> Unit,
    retrySellerInfo: () -> Unit
) {
    when (sellerScreenState) {
        is State.Error -> ErrorState(
            throwable = sellerScreenState.throwable,
            onClickPrimaryAction = {
                retrySellerInfo()
            }
        )
        is State.Loading -> ItmLoaderLarge()
        is State.Success -> MkpSellerOfferHeader(
            sellerInfo = sellerScreenState.data.mkpSellerInfo,
            onSellerOfferReviewClick = onSellerOfferReviewClick
        )
    }
}
