package com.intermarche.moninter.ui.mkpSellerInfo

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.Loader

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
                Loader()
            }
            mkpSellerInfoState.value?.error != null -> {
                EmptyState(
                    title = mkpSellerInfoState.value?.error ?: 0,
                    desc = null,
                    primaryActionLabel = R.string.retry,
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
