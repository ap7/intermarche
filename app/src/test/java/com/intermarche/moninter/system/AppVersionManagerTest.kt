package com.intermarche.moninter.system

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.google.firebase.FirebaseApp
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versioning.AppVersioningRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.fullMock
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AppVersionManagerTest {

    var repository: AppVersioningRepository = mock<AppVersioningRepository>()
    var sharedPrefences: SharedPreferences = mock<SharedPreferences>()

    lateinit var appVersionManager: AppVersionManager

    @Before
    fun before() {
        FeatureFlippingLocal.init(sharedPrefences)
        appVersionManager = AppVersionManager(repository = repository,
                                              applicationInfo = fullMock())
    }

    @Test
    fun should_return_not_found_status() {
        // Given
        val context = ApplicationProvider.getApplicationContext<Context>()
        FirebaseApp.initializeApp(context)
        val expected = AppVersionInfos(AppVersionInfos.Status.NOT_FOUND, "version", "url", null)
        given(repository.getVersionInfos(any())).willReturn(Single.create<AppVersionInfos> { emitter -> emitter.onSuccess(expected) })
        // Then
        appVersionManager.observeAppVersionInfo()
                .test()
                .assertComplete()
                .assertNoErrors()
                .assertValue(expected)
    }
}