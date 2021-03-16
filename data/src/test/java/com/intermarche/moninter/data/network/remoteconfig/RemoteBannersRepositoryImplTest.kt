package com.intermarche.moninter.data.network.remoteconfig

import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.remoteconfig.Banner
import com.intermarche.moninter.domain.remoteconfig.Banner.Type.FID_STICKERS
import com.intermarche.moninter.domain.remoteconfig.RemoteBannersRepository
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.BANNER_REMOTE_KEY
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner


@RunWith(MockitoJUnitRunner::class)
class RemoteBannersRepositoryImplTest {

    @Mock lateinit var remoteConfigContract: RemoteConfigContract

    lateinit var repository: RemoteBannersRepository
    @Before
    fun setup() {
        ItmSchedulers.initForTests()

        repository = RemoteBannersRepositoryImpl(remoteConfigContract)
    }

    @Test
    fun should_parse_banners() {
        // Given
        given(remoteConfigContract.getRemoteConfigString(BANNER_REMOTE_KEY)).willReturn(
                Observable.just("""
                    [
                        {
                          "id":"fid_stickers",
                          "screen":"fid",    
                          "url": "fullinvesti_stickers_digital_album.png",
                          "target": "PYR"
                        }
                     ]
                """.trimIndent()))

        // When
        val res = repository.getBanners().test()

        // Then
        res.assertComplete()
        res.assertValue(listOf(Banner(
                id = FID_STICKERS,
                screen = "fid",
                url = "fullinvesti_stickers_digital_album.png",
                target = "PYR")))
    }

    @Test
    fun should_get_banner_with_specified_id() {
        // Given
        given(remoteConfigContract.getRemoteConfigString(BANNER_REMOTE_KEY)).willReturn(
                Observable.just("""
                    [
                        {
                          "id":"fid_stickers",
                          "screen":"fid",    
                          "url": "fullinvesti_stickers_digital_album.png",
                          "target": "PYR"
                        },
                        {}
                     ]
                """.trimIndent()))

        // When
        val res = repository.getBannerById(FID_STICKERS).test()

        // Then
        res.assertComplete()
        res.assertValue(Banner(
                id = FID_STICKERS,
                screen = "fid",
                url = "fullinvesti_stickers_digital_album.png",
                target = "PYR"))

    }

    @Test
    fun should_error__when_banner_with_id_unavailable() {
        // Given
        given(remoteConfigContract.getRemoteConfigString(BANNER_REMOTE_KEY)).willReturn(
                Observable.just("[]"))

        // When
        val res = repository.getBannerById(FID_STICKERS).test()

        // Then
        res.assertError(NoDataAvailableException::class.java)
    }
}