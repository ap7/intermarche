package com.intermarche.moninter.ui.prospectus.prosprectusList.components

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.ProspectusSummary
import com.intermarche.moninter.ui.ImageLoadingAnimation
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.atoms.ItmOutlineCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSSB
import com.intermarche.moninter.ui.home.UiHomeProspectus

@Composable
fun ProspectusItem(
    uiHomeProspectus: UiHomeProspectus,
    modifier: Modifier = Modifier,
    onProspectusClick: (prospectus: UiHomeProspectus) -> Unit,
) {
    ItmOutlineCard(
        modifier = modifier,
        onClick = {
            onProspectusClick(uiHomeProspectus)
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            ProspectusImage(uiHomeProspectus = uiHomeProspectus)
            ProspectusInfo(uiHomeProspectus = uiHomeProspectus)
        }
    }
}

@Composable
fun ProspectusImage(uiHomeProspectus: UiHomeProspectus) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp),
    ) {
        LoadImage(
            imageUrl = uiHomeProspectus.thumbnailUrl,
            imageOptions = ImageLoadingOptions(contentScale = ContentScale.Fit),
            imagePlaceholders = ImageLoadingPlaceholders(
                previewPlaceHolder = R.drawable.ic_product_error,
                error = R.drawable.ic_product_error,
            ),
            imageAnimation = ImageLoadingAnimation.CircularReveal(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun ProspectusInfo(uiHomeProspectus: UiHomeProspectus) {
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .background(Color.White)
            .padding(8.dp),
    ) {
        TextContentSR(
            uiHomeProspectus.validity,
            color = ItmColors.grey600,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(alignment = Alignment.CenterHorizontally),
        )
        TextContentSSB(
            uiHomeProspectus.name,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
            textAlign = TextAlign.Center,
            color = ItmColors.defaultTextColor,
            modifier = Modifier
                .fillMaxSize()
                .align(alignment = Alignment.CenterHorizontally)
                .padding(start = 16.dp, end = 16.dp),
        )
    }
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun ProspectusImagePreview(
    @PreviewParameter(ProspectusDataProviderPreview::class) fakeProspectusSummary: ProspectusSummary,
) {
    val fakeUiHomeProspectus = UiHomeProspectus(
        prospectusSummary = fakeProspectusSummary,
        name = "",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "uploads/catalog/3255/images/3/0.jpg",
        validity = "",
        catalogUrl = "",
        catalogId = 17,
    )

    ProspectusImage(fakeUiHomeProspectus)
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun ProspectusInfoPreview(
    @PreviewParameter(ProspectusDataProviderPreview::class) fakeProspectusSummary: ProspectusSummary,
) {
    val fakeUiHomeProspectus = UiHomeProspectus(
        prospectusSummary = fakeProspectusSummary,
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "",
        validity = "Du 16/01 au 21/01",
        catalogUrl = "",
        catalogId = 17,
    )

    ProspectusInfo(fakeUiHomeProspectus)
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun ProspectusItemPreview(
    @PreviewParameter(ProspectusDataProviderPreview::class) fakeProspectusSummary: ProspectusSummary,
) {
    val fakeUiHomeProspectus = UiHomeProspectus(
        prospectusSummary = fakeProspectusSummary,
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "uploads/catalog/3255/images/3/0.jpg",
        validity = "Du 16/01 au 21/01",
        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "0118GRJanvier2?v=v01",
        catalogId = 17,
    )
    ProspectusItem(fakeUiHomeProspectus) {}
}
