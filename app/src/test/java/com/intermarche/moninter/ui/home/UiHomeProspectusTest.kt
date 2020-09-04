package com.intermarche.moninter.ui.home

import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.system.AndroidResources
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class UiHomeProspectusTest {

    lateinit var androidResources: AndroidResources

    @Before
    fun before() {
        androidResources = AndroidResources(RuntimeEnvironment.application)
    }

    @Test
    fun should_map_prospectus() {
        // Given
        val prospectus = HomeProspectus(name = "Les 4 semaines les moins chères de France",
                                        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
                                        validityStartDate = ZonedDateTime.of(2018, 1, 16, 0, 0, 6, 0, ZoneId.of("+01:00")),
                                        validityEndDate = ZonedDateTime.of(2018, 1, 21, 23, 55, 6, 0, ZoneId.of("+01:00")),
                                        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                                        catalogId = 17)

        val expected = UiHomeProspectus(homeProspectus = prospectus,
                                        name = "Les 4 semaines les moins chères de France",
                                        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
                                        validity = "Du 16/01 au 21/01",
                                        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                                        catalogId = 17
        )
        // Then
        Truth.assertThat(prospectus.toUiHomeProspectus(androidResources, ZoneId.of("+01:00"))).isEqualTo(expected)
    }
}
