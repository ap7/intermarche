package com.intermarche.moninter.utils

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.ui.utils.CourbeIsoHelper
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class CourbeIsoHelperTest {

    lateinit var path: String

    @Before
    fun setUp() {
        path = "http://intermarche.com"
    }

    @Test
    fun should_build_geolocation_url() {
        // Given
        val address = "Address"
        val zipCode = "0456"
        val city = "Paris"
        // When
        val builtUrl = CourbeIsoHelper.buildCourbeIsoGeolocationMapUri(
            path = path,
            address = address,
            zipCode = zipCode,
            city = city,
        )
        // Then
        Truth.assertThat(builtUrl).isNotEmpty()
        Truth.assertThat(builtUrl).isEqualTo(
            "http://intermarche.com?source=app&os=android&streetName=Address&zipCode=0456&city=Paris",
        )
    }

    @Test
    fun should_build_geolocation_url_without_city() {
        // Given
        val address = "Address"
        val zipCode = "0456"
        val city = null
        // When
        val builtUrl = CourbeIsoHelper.buildCourbeIsoGeolocationMapUri(
            path = path,
            address = address,
            zipCode = zipCode,
            city = city,
        )
        // Then
        Truth.assertThat(builtUrl).isNotEmpty()
        Truth.assertThat(builtUrl).isEqualTo(
            "http://intermarche.com?source=app&os=android&streetName=Address&zipCode=0456&city=",
        )
    }
}
