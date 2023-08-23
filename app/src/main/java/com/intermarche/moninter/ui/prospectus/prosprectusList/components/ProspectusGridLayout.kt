package com.intermarche.moninter.ui.prospectus.prosprectusList

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.domain.store.prospectus.ProspectusSummary
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.prospectus.prosprectusList.components.ProspectusDataProviderPreview
import com.intermarche.moninter.ui.prospectus.prosprectusList.components.ProspectusItem

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ProspectusGridLayout(
    prospectusList: List<UiHomeProspectus>,
    onProspectusClick: (prospectus: UiHomeProspectus) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp),
    ) {
        items(prospectusList.size) { prospectusItem ->
            ProspectusItem(
                uiHomeProspectus = prospectusList[prospectusItem],
                modifier = Modifier.height(300.dp),
                onProspectusClick = { onProspectusClick(it) },
            )
        }
    }
}

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun ProspectusGridLayoutPreview(
    @PreviewParameter(ProspectusDataProviderPreview::class) fakeProspectusSummary: ProspectusSummary,
) {
    val p1 = UiHomeProspectus(
        prospectusSummary = fakeProspectusSummary,
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "uploads/catalog/3255/images/3/0.jpg",
        validity = "Du 16/01 au 21/01",
        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "0118GRJanvier2?v=v01",
        catalogId = 17,
    )

    val p2 = UiHomeProspectus(
        prospectusSummary = fakeProspectusSummary,
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "uploads/catalog/3255/images/3/0.jpg",
        validity = "Du 16/01 au 21/01",
        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "0118GRJanvier2?v=v01",
        catalogId = 17,
    )
    val p3 = UiHomeProspectus(
        prospectusSummary = fakeProspectusSummary,
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "uploads/catalog/3255/images/3/0.jpg",
        validity = "Du 16/01 au 21/01",
        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "0118GRJanvier2?v=v01",
        catalogId = 17,
    )
    val p4 = UiHomeProspectus(
        prospectusSummary = fakeProspectusSummary,
        name = "Les 4 semaines les moins chères de France",
        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "uploads/catalog/3255/images/3/0.jpg",
        validity = "Du 16/01 au 21/01",
        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/" +
            "0118GRJanvier2?v=v01",
        catalogId = 17,
    )
    val fakeProspectusList = listOf(p1, p2, p3, p4)
    ProspectusGridLayout(fakeProspectusList) {}
}
