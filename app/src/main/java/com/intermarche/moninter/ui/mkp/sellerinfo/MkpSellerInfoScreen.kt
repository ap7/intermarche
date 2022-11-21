package com.intermarche.moninter.ui.mkp.sellerinfo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState

@Composable
fun MkpSellerInfoScreen(
    viewModel: MkpSellerInfoViewModel,
    onRetry: () -> Unit,
    seeAllReviews: (Double?) -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        val mkpSellerInfoState = viewModel.state.observeAsState()
        when {
            mkpSellerInfoState.value?.isLoading == true -> {
                ItmLoaderLarge()
            }
            mkpSellerInfoState.value?.error != null -> {
                EmptyState(
                    titleRes = mkpSellerInfoState.value?.error ?: 0,
                    primaryActionLabelRes = R.string.retry,
                    primaryAction = { onRetry() }
                )
            }
            else -> {
                mkpSellerInfoState.value?.let {
                    MkpSellerInfoItem(it, seeAllReviews)
                }
            }
        }
    }
}
