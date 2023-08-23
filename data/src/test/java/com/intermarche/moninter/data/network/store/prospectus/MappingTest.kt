package com.intermarche.moninter.data.network.store.prospectus

import com.google.common.truth.Truth
import org.junit.Before
import org.junit.Test

class MappingTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_map_prospectus1() {
        Truth.assertThat(data.json.prospectus1.toDomain())
            .isEqualTo(data.domain.prospectus1)
    }

    @Test
    fun should_map_prospectus2() {
        Truth.assertThat(data.json.prospectus2.toDomain())
            .isEqualTo(data.domain.prospectus2)
    }

    @Test
    fun should_map_prospectus3() {
        Truth.assertThat(data.json.prospectus3.toDomain())
            .isEqualTo(data.domain.prospectus3)
    }

    @Test
    fun should_map_prospectus_detail() {
        Truth.assertThat(data.json.prospectusDetailResponse.catalog.toProspectus())
            .isEqualTo(data.domain.prospectusDetail)
    }

    @Test
    fun should_map_ipaper_prospectus() {
        Truth.assertThat(data.json.prospectusIpaperItemJson.toDomain())
            .isEqualTo(data.domain.prospectusIpaper)
    }

    @Test
    fun should_drop_ipaper_prospectus_when_url_missing() {
        Truth.assertThat(data.json.prospectusIpaperItemJson.copy(url = null).toDomain())
            .isNull()
    }

    @Test
    fun should_drop_ipaper_prospectus_when_url_blank() {
        Truth.assertThat(data.json.prospectusIpaperItemJson.copy(url = "").toDomain())
            .isNull()
    }

    @Test
    fun should_drop_ipaper_prospectus_when_title_missing() {
        Truth.assertThat(data.json.prospectusIpaperItemJson.copy(title = null).toDomain())
            .isNull()
    }

    @Test
    fun should_drop_ipaper_prospectus_when_title_blank() {
        Truth.assertThat(data.json.prospectusIpaperItemJson.copy(title = "").toDomain())
            .isNull()
    }

    @Test
    fun should_drop_ipaper_prospectus_when_end_date_missing() {
        Truth.assertThat(data.json.prospectusIpaperItemJson.copy(endDate = null).toDomain())
            .isNull()
    }

    @Test
    fun should_drop_ipaper_prospectus_when_end_date_blank() {
        Truth.assertThat(data.json.prospectusIpaperItemJson.copy(endDate = "").toDomain())
            .isNull()
    }

    @Test
    fun should_drop_ipaper_prospectus_when_start_date_missing() {
        Truth.assertThat(
            data.json.prospectusIpaperItemJson.copy(startDate = null).toDomain(),
        )
            .isNull()
    }

    @Test
    fun should_drop_ipaper_prospectus_when_start_date_blank() {
        Truth.assertThat(
            data.json.prospectusIpaperItemJson.copy(startDate = "").toDomain(),
        )
            .isNull()
    }

    @Test
    fun should_map_ipaper_prospectus_when_cover_missing() {
        Truth.assertThat(data.json.prospectusIpaperItemJson.copy(cover = null).toDomain())
            .isEqualTo(data.domain.prospectusIpaper.copy(thumbnailUrl = ""))
    }
}
