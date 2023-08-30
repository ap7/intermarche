package com.intermarche.moninter.ui.home.view.bloc

import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.BLOC_HOME_PROMO_IMPRESSION_PREFIX
import com.intermarche.moninter.core.analytics.BLOC_PROMO
import com.intermarche.moninter.core.analytics.ConsumerPromotionType
import com.intermarche.moninter.core.analytics.HOME_PROMOTION_SLIDER_IMPRESSION
import com.intermarche.moninter.tools.analytics.LocalImpressionState
import com.intermarche.moninter.tools.analytics.LocalTagManager
import com.intermarche.moninter.tools.analytics.ProvideImpressionState
import com.intermarche.moninter.tools.analytics.impression
import com.intermarche.moninter.tools.analytics.rememberDefaultImpressionState
import com.intermarche.moninter.tools.analytics.rememberImpressionState
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleR
import com.intermarche.moninter.ui.designsystem.utils.DP_16
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder.StringData
import com.intermarche.moninter.ui.home.ConsumerPromotionProductUiData
import com.intermarche.moninter.ui.home.PromotionType
import com.intermarche.moninter.ui.home.PromotionType.NEUTRAL_PROMOTION_PRODUCT
import com.intermarche.moninter.ui.home.PromotionType.PROMOTION_PRODUCT
import com.intermarche.moninter.ui.home.PromotionType.WITHOUT_PROMOTION
import com.intermarche.moninter.ui.home.view.HOME_HORIZONTAL_PADDING
import com.intermarche.moninter.ui.home.view.bloc.HomeProspectusSliderUiConfig.BigImageSize
import com.intermarche.moninter.ui.home.view.bloc.HomeProspectusSliderUiConfig.DefaultImageSize
import com.intermarche.moninter.ui.home.view.bloc.HomeProspectusSliderUiConfig.homeSliderProspectusSize

private object HomeProspectusSliderUiConfig {
    val homeSliderProspectusSize = 128.dp
    val BigImageSize = 56.dp
    val DefaultImageSize = 32.dp
}

@Composable
fun HomePromotionProspectusSliderBlocCompose(
    modifier: Modifier = Modifier,
    promotionUiData: ConsumerPromotionProductUiData,
    onItemClicked: (HomePromotionItemAction) -> Unit = { _ -> },
) {
    val tagManager = LocalTagManager.current
    Row(
        modifier = modifier
            .impression(HOME_PROMOTION_SLIDER_IMPRESSION) {
                tagManager?.tagScreenBlocView(it)
            }
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = HOME_HORIZONTAL_PADDING),
        horizontalArrangement = Arrangement.spacedBy(DP_16),
    ) {
        HomeConsumerPromotionProductItemCompose(
            promotionUiData = promotionUiData,
            onItemClicked = onItemClicked,
        )
        HomeProspectusSliderItemCompose(onItemClicked = onItemClicked)
        HomeGameSliderItemCompose(onItemClicked = onItemClicked)
    }
}

// region Promotion slider item

@Composable
private fun HomeConsumerPromotionProductItemCompose(
    modifier: Modifier = Modifier,
    promotionUiData: ConsumerPromotionProductUiData,
    onItemClicked: (HomePromotionItemAction) -> Unit = { _ -> },
) {
    val tagManager = LocalTagManager.current
    SliderItemCompose(
        modifier = modifier.impression(promotionUiData.blocType) {
            val promotionTypeLabel = when (it) {
                PROMOTION_PRODUCT -> ConsumerPromotionType.WITH_PROMOTION_PRODUCT
                NEUTRAL_PROMOTION_PRODUCT -> ConsumerPromotionType.NEUTRAL_PROMOTION_PRODUCT
                WITHOUT_PROMOTION -> ConsumerPromotionType.WITHOUT_PROMOTION_PRODUCT
            }
            tagManager?.tagScreenBlocView(
                technicalLabel = BLOC_PROMO,
                overrideTagName = "$BLOC_HOME_PROMO_IMPRESSION_PREFIX${promotionTypeLabel.value}",
            )
        },
        containerColor = ItmColors.benefitColor,
        onClick = {
            onItemClicked.invoke(ConsumerPromotionItemAction(type = promotionUiData.blocType))
        },
    ) {
        val iconSize = if (promotionUiData.blocType == WITHOUT_PROMOTION) {
            BigImageSize
        } else {
            DefaultImageSize
        }
        Icon(
            modifier = Modifier.size(iconSize),
            painter = painterResource(id = R.drawable.ic_promotion_percent),
            contentDescription = null,
            tint = ItmColors.defaultTextColor,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SubtitleB(
                modifier = Modifier
                    .fillMaxWidth(),
                labelResData = promotionUiData.title,
                textAlign = TextAlign.Center,
                color = ItmColors.defaultTextColor,
            )
            if (promotionUiData.description != null) {
                SubtitleR(
                    modifier = Modifier
                        .fillMaxWidth(),
                    labelResData = promotionUiData.description,
                    textAlign = TextAlign.Center,
                    color = ItmColors.defaultTextColor,
                )
            }
        }
    }
}

@Preview
@Composable
private fun PreviewHomeConsumerPromotionProductItemCompose() {
    val consumerPromotionProductUiFakeData =
        ConsumerPromotionProductUiData(
            title = StringData("Nos promotions"),
            description = StringData("sur une large sélection de produits"),
            blocType = PROMOTION_PRODUCT,
        )

    val defaultPromotionUiData =
        ConsumerPromotionProductUiData(
            title = StringData("Toutes nos promotions"),
            description = null,
            blocType = PromotionType.WITHOUT_PROMOTION,
        )
    MonInterTheme {
        ProvideImpressionState(rememberImpressionState()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                HomeConsumerPromotionProductItemCompose(promotionUiData = consumerPromotionProductUiFakeData)
                Spacer(modifier = Modifier.size(24.dp))
                HomeConsumerPromotionProductItemCompose(promotionUiData = defaultPromotionUiData)
            }
        }
    }
}
//endregion

//region Slider Game Item

@Composable
private fun HomeGameSliderItemCompose(
    modifier: Modifier = Modifier,
    onItemClicked: (HomePromotionItemAction) -> Unit = { _ -> },
) {
    SliderItemCompose(
        modifier = modifier,
        containerColor = ItmColors.purple400,
        onClick = {
            onItemClicked.invoke(GameItemAction)
        },
    ) {
        Icon(
            modifier = Modifier.size(BigImageSize),
            painter = painterResource(id = R.drawable.ic_home_games),
            contentDescription = null,
            tint = ItmColors.white,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            SubtitleB(
                modifier = Modifier
                    .fillMaxWidth(),
                labelRes = R.string.home_games_bloc_item_title,
                textAlign = TextAlign.Center,
                color = ItmColors.white,
            )
        }
    }
}

@Composable
private fun SliderItemCompose(
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    onClick: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    ItmCard(
        modifier = modifier
            .size(homeSliderProspectusSize),
        onClick = onClick,
        withElevation = true,
        containerColor = containerColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            content()
        }
    }
}

@Preview
@Composable
private fun PreviewForHomeGameSliderItemCompose() {
    MonInterTheme {
        LocalImpressionState provides rememberDefaultImpressionState()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            HomeGameSliderItemCompose()
        }
    }
}

// endregion
// region Prospectus Slider item
@Composable
private fun HomeProspectusSliderItemCompose(
    modifier: Modifier = Modifier,
    onItemClicked: (HomePromotionItemAction) -> Unit = { _ -> },
) {
    SliderItemCompose(
        modifier = modifier,
        containerColor = ItmColors.red400,
        onClick = {
            onItemClicked.invoke(ProspectusItemAction)
        },
    ) {
        Image(
            modifier = Modifier
                .height(BigImageSize),
            painter = painterResource(id = R.drawable.img_home_prospectus),
            contentDescription = null,
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            SubtitleB(
                modifier = Modifier.fillMaxWidth(),
                labelRes = R.string.home_prospectus_bloc_item_title,
                textAlign = TextAlign.Center,
                color = ItmColors.white,
            )
        }
    }
}

@Preview
@Composable
private fun PreviewForHomeProspectusSliderItemCompose() {
    MonInterTheme {
        LocalImpressionState provides rememberDefaultImpressionState()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            HomeProspectusSliderItemCompose()
        }
    }
}
//endregion

sealed class HomePromotionItemAction
data class ConsumerPromotionItemAction(val type: PromotionType) : HomePromotionItemAction()
object GameItemAction : HomePromotionItemAction()
object ProspectusItemAction : HomePromotionItemAction()
