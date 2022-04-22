package com.intermarche.moninter.ui.prospectus.prosprectusList.components

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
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
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.skydoves.landscapist.CircularReveal

@Composable
fun ProspectusItem(
    uiHomeProspectus: UiHomeProspectus,
    onProspectusClick: (prospectus: UiHomeProspectus) -> Unit
) {
    Card(
        elevation = 0.dp,
        border = BorderStroke(1.dp, colorResource(id = R.color.grey200)),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier
            .clickable {
                onProspectusClick(uiHomeProspectus)
            }
            .height(290.dp)
    ) {
        ConstraintLayout(Modifier.fillMaxSize()) {
            val (image, column) = createRefs()
            LoadImage(
                modifier = Modifier.constrainAs(image) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                },
                imageUrl = uiHomeProspectus.thumbnailUrl,
                placeHolder = R.drawable.bg_product_placeholder,
                error = R.drawable.ic_product_error,
                contentScale = ContentScale.Crop,
                circularReveal = CircularReveal(duration = 800),
                previewPlaceHolder = R.drawable.ic_product_error
            )
            Column(
                modifier = Modifier
                    .constrainAs(column) {
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    }
                    .height(72.dp)
                    .background(Color.White)
                    .padding(2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                TextContentSB(uiHomeProspectus.validity)
                TextContentMR(
                    uiHomeProspectus.name,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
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
