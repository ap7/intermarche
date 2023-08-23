package com.intermarche.moninter.ui.prospectus.prosprectusList.components

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.intermarche.moninter.domain.store.prospectus.ProspectusSummary
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

class ProspectusDataProviderPreview : PreviewParameterProvider<ProspectusSummary> {
    override val values: Sequence<ProspectusSummary> = sequenceOf(
        ProspectusSummary(
            name = "Les 4 semaines les moins chères de France",
            thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/" +
                "proximite/uploads/catalog/3255/images/3/0.jpg",
            validityStartDate = ZonedDateTime.of(
                2018,
                1,
                16,
                0,
                0,
                6,
                0,
                ZoneId
                    .of("+01:00"),
            ),
            validityEndDate = ZonedDateTime.of(
                2018,
                1,
                21,
                23,
                55,
                6,
                0,
                ZoneId
                    .of("+01:00"),
            ),
            catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite" +
                "/0118GRJanvier2?v=v01",
            catalogId = 17,
            campaignDesignation = "",
        ),
    )
}
