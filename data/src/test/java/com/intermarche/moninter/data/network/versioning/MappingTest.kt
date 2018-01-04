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
        Truth.assertThat(data.json.updateToDate.toVersionInfos()).isEqualTo(data.domain.updateToDate)
    }

    @Test
    fun should_map_deprecated() {
        Truth.assertThat(data.json.deprecated.toVersionInfos()).isEqualTo(data.domain.deprecated)
    }

    @Test
    fun should_map_blocked() {
        Truth.assertThat(data.json.blocked.toVersionInfos()).isEqualTo(data.domain.blocked)
    }


}