package com.intermarche.moninter.ui.home.view

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.buttonShape
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.utils.DP_16
import com.intermarche.moninter.ui.designsystem.utils.DP_8
import com.intermarche.moninter.ui.home.v3.homepromotion.SliderSeeMoreProductBloc
import com.intermarche.moninter.ui.home.view.QuadriptiqueUiConfig.BRAND_CARD_BLOC_WIDTH
import com.intermarche.moninter.ui.home.view.QuadriptiqueUiConfig.MORE_PRODUCT_CARD_WIDTH
import com.intermarche.moninter.ui.home.view.QuadriptiqueUiConfig.QUADRIPTIQUE_BLOC_HEIGHT
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering.QUADRIPTIQUE_SLIDER
import com.intermarche.moninter.ui.product.productcell.ProductItemViewCompose
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel

@Composable
fun QuadriptiqueV2Compose(
    redirectionUiModel: QuadriptiqueRedirectionUiModel,
    productUiList: List<ProductItemViewModel>,
    bannerBackgroundImage: String? = null,
    bannerBackgroundColor: Color? = null,
    onClick: (() -> Unit)? = null,
    onScrollChangeListener: (scrollDirection: ScrollDirection, offset: Int) -> Unit = { _, _ -> },
) {
    val modifier = bannerBackgroundColor?.takeIf { bannerBackgroundImage.isNullOrBlank() }?.let {
        Modifier.background(bannerBackgroundColor)
    } ?: Modifier

    Box(
        modifier = modifier
            .fillMaxWidth()
            .requiredHeight(QUADRIPTIQUE_BLOC_HEIGHT),
    ) {
        bannerBackgroundImage?.let {
            LoadImage(
                modifier = Modifier.fillMaxSize(),
                imageUrl = it,
                imageOptions = ImageLoadingOptions(contentScale = ContentScale.Crop),
            )
        }
        val hasForeground = redirectionUiModel.foregroundImage.isNotBlank()
        val scrollState = rememberScrollState()
        Row(
            modifier = Modifier
                .requiredHeight(QUADRIPTIQUE_BLOC_HEIGHT)
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(all = DP_16)
                .align(Alignment.Center),
            horizontalArrangement = if (productUiList.size == 1 && !hasForeground) {
                Arrangement.Center
            } else {
                Arrangement.spacedBy(DP_8)
            },
        ) {
            if (hasForeground) {
                QuadriptiqueRedirectionBloc(uiData = redirectionUiModel, onClick = onClick)
            }
            if (productUiList.isNotEmpty()) {
                productUiList.forEach {
                    ProductItemViewCompose(
                        productItemViewModel = it,
                        cellProductCartRendering = QUADRIPTIQUE_SLIDER,
                    )
                }
                if (redirectionUiModel.isRedirectionEnabled) {
                    SliderSeeMoreProductBloc(
                        modifier = Modifier
                            .width(MORE_PRODUCT_CARD_WIDTH)
                            .fillMaxHeight(),
                    ) {
                        onClick?.invoke()
                    }
                }
            }
        }
        ScrollListenerDirection(
            scrollState = scrollState,
            onScrollChangeListener = onScrollChangeListener,
        )
    }
}

@Composable
fun QuadriptiqueRedirectionBloc(
    modifier: Modifier = Modifier,
    uiData: QuadriptiqueRedirectionUiModel,
    onClick: (() -> Unit)? = null,
) {
    ItmCard(
        modifier = modifier
            .fillMaxHeight()
            .requiredWidth(BRAND_CARD_BLOC_WIDTH),
        containerColor = Color.Transparent,
        withElevation = true,
        onClick = onClick?.takeIf { uiData.isRedirectionEnabled },
    ) {
        Box(Modifier.fillMaxSize()) {
            LoadImage(
                modifier = Modifier.fillMaxSize(),
                imageUrl = uiData.foregroundImage,
                imageOptions = ImageLoadingOptions(contentScale = ContentScale.Crop),
            )
            if (uiData.isRedirectionEnabled) {
                val colors = if (uiData.redirectionBackground != null &&
                    uiData.redirectionTextColor != null
                ) {
                    ButtonDefaults.buttonColors(
                        contentColor = uiData.redirectionTextColor,
                        containerColor = uiData.redirectionBackground,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                }
                Button(
                    modifier = Modifier
                        .wrapContentSize()
                        .padding(DP_16)
                        .align(Alignment.BottomCenter),
                    shape = buttonShape,
                    colors = colors,
                    elevation = null,
                    onClick = { onClick?.invoke() },
                ) {
                    Text(
                        text = uiData.redirectionText,
                        style = ItmTextStyles.buttonM,
                    )
                }
            }
        }
    }
}

private object QuadriptiqueUiConfig {
    val MORE_PRODUCT_CARD_WIDTH = 158.dp
    val BRAND_CARD_BLOC_WIDTH = 224.dp
    val QUADRIPTIQUE_BLOC_HEIGHT = 300.dp
}

data class QuadriptiqueRedirectionUiModel(
    val isRedirectionEnabled: Boolean,
    val foregroundImage: String,
    val redirectionTextColor: Color? = null,
    val redirectionText: String,
    val redirectionBackground: Color? = null,
)
