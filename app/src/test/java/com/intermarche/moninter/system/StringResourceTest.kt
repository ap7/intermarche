package com.intermarche.moninter.system

import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class StringResourceTest {

    lateinit var stringResource: StringResource

    @Before
    fun before() {
        stringResource = StringResource(RuntimeEnvironment.application)
    }

    @Test
    fun should_get_string() {
        Truth.assertThat(stringResource.getValue(R.string.ok)).isEqualTo("OK")
    }

    @Test
    fun should_get_string_formatted() {
        Truth.assertThat(stringResource.getValue(R.string.delivery_fragment_full_title, "value1", "value2")).isEqualTo("value1 - value2")
    }
}
