package com.intermarche.moninter.ui.prospectus.prosprectusList.components

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSSB
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.skydoves.landscapist.CircularReveal

@Composable
fun ProspectusItem(
    uiHomeProspectus: UiHomeProspectus,
    onProspectusClick: (prospectus: UiHomeProspectus) -> Unit
) {
    Card(
        elevation = CardDefaults.elevatedCardElevation(0.dp),
        border = BorderStroke(1.dp, colorResource(id = R.color.grey200)),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier
            .clickable {
                onProspectusClick(uiHomeProspectus)
            }
            .height(300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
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
            .height(220.dp)
    ) {
        LoadImage(
            modifier = Modifier.fillMaxWidth(),
            imageUrl = uiHomeProspectus.thumbnailUrl,
            placeHolder = R.drawable.bg_product_placeholder,
            error = R.drawable.ic_product_error,
            contentScale = ContentScale.Fit,
            circularReveal = CircularReveal(duration = 800),
            previewPlaceHolder = R.drawable.ic_product_error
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
            .padding(8.dp)
    ) {
        TextContentSR(
            uiHomeProspectus.validity,
            color = ItmColors.grey600,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(alignment = Alignment.CenterHorizontally)
        )
        TextContentSSB(
            uiHomeProspectus.name,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
            textAlign = TextAlign.Center,
            color = ItmColors.grey900,
            modifier = Modifier
                .fillMaxSize()
                .align(alignment = Alignment.CenterHorizontally)
                .padding(start = 16.dp, end = 16.dp)
        )
    }
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun ProspectusImagePreview(
    @PreviewParameter(ProspectusDataProviderPreview::class) fakeHomeProspectus: HomeProspectus
) {
    val fakeUiHomeProspectus = UiHomeProspectus(
        homeProspectus = fakeHomeProspectus,
        name = "",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "uploads/catalog/3255/images/3/0.jpg",
        validity = "",
        catalogUrl = "",
        catalogId = 17
    )

    ProspectusImage(fakeUiHomeProspectus)
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun ProspectusInfoPreview(
    @PreviewParameter(ProspectusDataProviderPreview::class) fakeHomeProspectus: HomeProspectus
) {
    val fakeUiHomeProspectus = UiHomeProspectus(
        homeProspectus = fakeHomeProspectus,
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "",
        validity = "Du 16/01 au 21/01",
        catalogUrl = "",
        catalogId = 17
    )

    ProspectusInfo(fakeUiHomeProspectus)
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun ProspectusItemPreview(
    @PreviewParameter(ProspectusDataProviderPreview::class) fakeHomeProspectus: HomeProspectus
) {
    val fakeUiHomeProspectus = UiHomeProspectus(
        homeProspectus = fakeHomeProspectus,
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "uploads/catalog/3255/images/3/0.jpg",
        validity = "Du 16/01 au 21/01",
        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "0118GRJanvier2?v=v01",
        catalogId = 17
    )
    ProspectusItem(fakeUiHomeProspectus) {}
}
