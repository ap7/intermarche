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
        Truth.assertThat(data.json.prospectus1.toHomeProspectus())
            .isEqualTo(data.domain.prospectus1)
    }

    @Test
    fun should_map_prospectus2() {
        Truth.assertThat(data.json.prospectus2.toHomeProspectus())
            .isEqualTo(data.domain.prospectus2)
    }

    @Test
    fun should_map_prospectus3() {
        Truth.assertThat(data.json.prospectus3.toHomeProspectus())
            .isEqualTo(data.domain.prospectus3)
    }

    @Test
    fun should_map_prospectus_detail() {
        Truth.assertThat(data.json.prospectusDetailResponse.catalog.toProspectus())
            .isEqualTo(data.domain.prospectusDetail)
    }
}
