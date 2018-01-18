package com.intermarche.moninter.data.store.prospectus

import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.store.prospectus.toProspectus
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
        Truth.assertThat(data.json.prospectus1.toProspectus()).isEqualTo(data.domain.prospectus1)
    }

    @Test
    fun should_map_prospectus2() {
        Truth.assertThat(data.json.prospectus2.toProspectus()).isEqualTo(data.domain.prospectus2)
    }

    @Test
    fun should_map_prospectus3() {
        Truth.assertThat(data.json.prospectus3.toProspectus()).isEqualTo(data.domain.prospectus3)
    }
}