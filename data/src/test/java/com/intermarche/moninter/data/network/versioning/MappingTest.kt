package com.intermarche.moninter.data.network.versioning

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
    fun should_map_up_to_date() {
        Truth.assertThat(data.json.updateToDate.toVersionInfos())
            .isEqualTo(data.domain.updateToDate)
    }

    @Test
    fun should_map_optional_update() {
        Truth.assertThat(data.json.optionalUpdate.toVersionInfos())
            .isEqualTo(data.domain.optionalUpdate)
    }

    @Test
    fun should_map_mandatory_update() {
        Truth.assertThat(data.json.mandatoryUpdate.toVersionInfos())
            .isEqualTo(data.domain.mandatoryUpdate)
    }

    @Test
    fun should_map_blocked() {
        Truth.assertThat(data.json.blocked.toVersionInfos()).isEqualTo(data.domain.blocked)
    }

    @Test
    fun should_map_not_found() {
        Truth.assertThat(data.json.notFound.toVersionInfos()).isEqualTo(data.domain.notFound)
    }
}
