package com.intermarche.moninter.system

import android.os.Build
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
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AndroidResourcesTest {

    lateinit var androidResources: AndroidResources

    @Before
    fun before() {
        androidResources = AndroidResources(RuntimeEnvironment.application)
    }

    @Test
    fun should_get_string() {
        Truth.assertThat(androidResources.getString(R.string.ok)).isEqualTo("OK")
    }

    @Test
    fun should_get_string_formatted() {
        Truth.assertThat(
            androidResources.getString(
                R.string.delivery_fragment_full_title,
                "value1",
                "value2",
            ),
        ).isEqualTo("value1 - value2")
    }
}
