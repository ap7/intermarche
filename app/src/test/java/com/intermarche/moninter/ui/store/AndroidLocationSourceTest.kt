package com.intermarche.moninter.ui.store

import android.annotation.TargetApi
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.Build.VERSION_CODES
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.utils.given
import io.reactivex.Maybe
import io.reactivex.observers.TestObserver
import io.reactivex.schedulers.Schedulers
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnit
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class AndroidLocationSourceTest {

    @Rule
    @JvmField
    val mockitoRule = MockitoJUnit.rule()

    @Mock
    lateinit var mockedContext: Context

    @Mock
    lateinit var locationProvider: LocationProvider
    private lateinit var locationSource: AndroidLocationSource

    @Before
    fun before() {
        ItmSchedulers.init(
            computation = Schedulers.trampoline(),
            io = Schedulers.trampoline(),
        )
        locationSource = AndroidLocationSource(
            context = mockedContext,
            locationProvider = locationProvider,
        )
    }

    @TargetApi(VERSION_CODES.M)
    @Test
    fun should_receive_no_values_when_location_permission_is_not_granted() {
        BDDMockito
            .given(
                mockedContext.checkPermission(
                    Mockito.anyString(),
                    Mockito.anyInt(),
                    Mockito.anyInt(),
                ),
            )
            .willReturn(PackageManager.PERMISSION_DENIED)

        BDDMockito
            .given(locationProvider.observeLastLocation())
            .willReturn(
                Maybe.just(
                    Location("Mock").apply {
                        latitude = 2.54
                        longitude = 48.28
                        time = System.currentTimeMillis()
                    },
                ),
            )

        val testObserver = TestObserver<Any>()
        locationSource.observeCurrentLocation().subscribe(testObserver)
        testObserver.assertNoErrors()
        testObserver.assertNoValues()
        testObserver.assertComplete()
    }

    @TargetApi(VERSION_CODES.M)
    @Test
    fun should_receive_location_when_location_permission_is_granted() {
        given(
            mockedContext.checkPermission(
                Mockito.anyString(),
                Mockito.anyInt(),
                Mockito.anyInt(),
            ),
        )
            .willReturn(PackageManager.PERMISSION_GRANTED)

        given(locationProvider.observeLastLocation())
            .willReturn(
                Maybe.just(
                    Location("Mock").apply {
                        latitude = 2.54
                        longitude = 48.28
                        time = System.currentTimeMillis()
                    },
                ),
            )

        val testObserver = TestObserver<LatLon>()
        locationSource.observeCurrentLocation().subscribe(testObserver)
        testObserver.assertNoErrors()
        testObserver.assertValue { it == LatLon(2.54, 48.28) }
        testObserver.assertComplete()
    }

    @Test
    fun should_observe_nothing_when_no_location() {
        given(
            mockedContext.checkPermission(
                Mockito.anyString(),
                Mockito.anyInt(),
                Mockito.anyInt(),
            ),
        )
            .willReturn(PackageManager.PERMISSION_GRANTED)

        given(locationProvider.observeLastLocation())
            .willReturn(Maybe.create { it.onComplete() })

        val testObserver = TestObserver<LatLon>()
        locationSource.observeCurrentLocation().subscribe(testObserver)

        testObserver.assertNoValues()
        testObserver.assertComplete()
    }
}
