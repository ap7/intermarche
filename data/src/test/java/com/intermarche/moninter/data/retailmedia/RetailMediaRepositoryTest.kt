package com.intermarche.moninter.data.retailmedia

import com.google.gson.Gson
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.network.cart.readStringContentFile
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.retailmedia.CallToActionRetailMedia
import com.intermarche.moninter.domain.retailmedia.ProductRetailMedia
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.retailmedia.RetailMediaPlacement
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.TEMPLATE_RETAIL_MEDIA
import com.intermarche.moninter.utils.mock
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class RetailMediaRepositoryTest {
    @Rule
    @JvmField
    val mockServer = MockServer()

    private lateinit var xanderApi: XanderApi
    private lateinit var httpApiFactory: HttpApiFactory

    @Before
    fun before() {
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        xanderApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi()
    }

    @After
    fun after() {
        mockServer.stop()
        httpApiFactory.clearCache()
    }

    @Suppress("MaxLineLength")
    @Test
    fun should_parse_display() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200)
                .setBody(
                    readStringContentFile(
                        "retail_media_dyptique.json"
                    )
                )
        }
        RetailMediaRepositoryImp(xanderApi, gson = Gson(), mock())
            .fetchAds(
                request = RetailMediaRequest(
                    searchKeyword = "soda",
                )
            ).test()
            .assertOf {
                it.assertValue { retailMediaAdOp ->
                    retailMediaAdOp == RetailMediaAd(
                        retailMediaPlacement = RetailMediaPlacement(
                            borderColor = "#000000",
                            productsRetailMedia = listOf(
                                ProductRetailMedia(
                                    productIds = listOf(
                                        5449000283870,
                                        5449000138514,
                                        5000112611878,
                                        5449000137517,
                                        5449000242136
                                    ),
                                    callToAction = null
                                )
                            ),
                            template = TEMPLATE_RETAIL_MEDIA.NATIVE_ITM_DIPTYQUE,
                            callToAction = CallToActionRetailMedia(
                                text = "CTA NAME REDIRECT",
                                shopId = "3919",
                                redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                                textHoverColor = "#ffffff",
                                backgroundColor = "#f5a623",
                                textColor = "#ffffff",
                                backgroundHoverColor = "#d0021b"
                            )
                        ),
                        impressionTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                            "https://ams1-ib.adnxs.com/it?an_audit=0&e=wqT_3QLzCcDzBAAAAwDWAAUBCMC2xI8GEO-Fw6Gg6NDVaxjlgeOr69O_g2wqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDfjK0LOJBCQJBCSAJQvq62mwFY6e-XAWAAaJjWbHi77AOAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzE5MTEwNCk7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMjU5NDkyNDY2HwDwi5ICgQQhNG1BME93ajM0Ym9ZRUw2dXRwc0JHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRGZqSzBMV0FCZ3RRVm9BSEFBZUFDQUFRQ0lBUUNRQVFHWUFRR2dBUUdvQVFHd0FRQzVBWFdyRFd5YW1ia193UUYxcXcxc21wbTVQOGtCQUFBQUFBQUE4RF9aQVFBCQ50UEFfNEFHRTZZMEQ5UUhOek13OW1BSUFvQUlCdFFJBSQAdg0I8FV3QUlBeUFJQTBBSUEyQUlBNEFJQTZBSUEtQUlBZ0FNQm1BTUJ1Z01KUVUxVE1UbzFPREUzNEFPOExZQUV0ZGVZQjRnRXVQV3NCNUFFQUpnRUFjRUVBQQVjFEFBQURKQgEHDQEYMkFRQThRUQ0OKEFBQUlnRnVTMnBCERMUUEFfc1FVARoJARhNRUZtcG1aAQIMdVRfSi4oAAAwLigACE5rRgkxyEFBOERfZ0JaQk84QVdUc2U4SC1BV2RnZG9DZ2dZRFZWTkVpQVlBa0FZQm1BWUFvUWFhbQVeMG01UDZnR0JMSUdKQWsRSwhBQUIdywRCaxkYAEMdGERMZ0dLQS4umgKZASFNQmJ6amc6BQI0T252bHdFZ0JDZ0FNWnEJb1hia19PZ2xCVFZNeE9qVTRNVGRBdkMxShFiDDhEOVIRDAxBQUJaHQwAaB0MAHAdDAB4HQwMNEFJazV48KQ4RDgu2AIA4AKjh0KAAwCIAwGQAwCYAxegAwGqAwDAA-CoAcgDANgDAOADAOgDAfgDAIAEAJIEBi91dC92M5gEAKIEDDE0MS45NC4xNy4zMqgEALIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNBTVMxOjU4MTfaBAIIAeAEAfAEvq62mwGIBQGYBQCgBf___________wHABQDJBQBl-RTwP9IFCQkFC3QAAADYBQHgBQHwBQH6BQQIABAAkAYBmAYAuAYAwQYBHzAAAPA_0AbGK9oGFgoQCREZAVwQABgA4AYM8gYCCACABwGIBwCgB0G6Bw8BSAgYACABtCy4CEAAyAe77APSBw0VdAE4CNoHBgknROAHAOoHAggA8Af9iwSKCAIQAA..&s=c9833b255d743caeeba6634805a3529d73be1c95",
                        ),
                        clickTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/clk/518598189;326617531;x?http://intermarche.com/boutique/3919",
                            "https://ams1-ib.adnxs.com/click?mpmZmZmZuT-amZmZmZm5PwAAAAAAAOA_mpmZmZmZuT-amZmZmZm5P-_CMARCQ6tr5cB4tZ7-BmxAG_FhAAAAAF9GawEQIQAAECEAAAIAAAA-l20T6fclAAAAAABVU0QAVVNEAAEAAQAYKwAAAAABAQQCAAAAALYAEyX4hgAAAAA./bcr=AAAAAAAA8D8=/cnd=%21MBbzjgj34boYEL6utpsBGOnvlwEgBCgAMZqZmZmZmbk_OglBTVMxOjU4MTdAvC1JAAAAAAAA8D9RAAAAAAAAAABZAAAAAAAAAABhAAAAAAAAAABpAAAAAAAAAABxAAAAAAAAAAB4AIkBAAAAAAAA8D8./cca=ODQ2NCNBTVMxOjU4MTc=/bn=63035/"

                        ),
                        bannerImageUrl = "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/19/31070177/141fc119-b851-4d4d-9c17-b9fef5db5b0c.jpg",
                        brandImageUrl = null
                    )
                }
            }
    }

    @Suppress("MaxLineLength")
    @Test
    fun should_map_click_traker_to_null_when_they_are_null_in_json() {

        mockServer.setDispatcher {
            MockResponse().setResponseCode(200)
                .setBody(
                    readStringContentFile("retail_media_dyptique_null_click_tracker.json")
                )
        }
        RetailMediaRepositoryImp(xanderApi, gson = Gson(), mock())
            .fetchAds(
                request = RetailMediaRequest(
                    searchKeyword = "soda",
                )
            ).test()
            .assertOf {
                it.assertValue { retailMediaAdOp ->
                    retailMediaAdOp == RetailMediaAd(
                        retailMediaPlacement = RetailMediaPlacement(
                            borderColor = "#000000",
                            productsRetailMedia = listOf(
                                ProductRetailMedia(
                                    productIds = listOf(
                                        5449000283870,
                                        5449000138514,
                                        5000112611878,
                                        5449000137517,
                                        5449000242136
                                    ),
                                    callToAction = null
                                )
                            ),
                            template = TEMPLATE_RETAIL_MEDIA.NATIVE_ITM_DIPTYQUE,
                            callToAction = CallToActionRetailMedia(
                                text = "CTA NAME REDIRECT",
                                shopId = "3919",
                                redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                                textHoverColor = "#ffffff",
                                backgroundColor = "#f5a623",
                                textColor = "#ffffff",
                                backgroundHoverColor = "#d0021b"
                            )
                        ),
                        impressionTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                            "https://ams1-ib.adnxs.com/it?an_audit=0&e=wqT_3QLzCcDzBAAAAwDWAAUBCMC2xI8GEO-Fw6Gg6NDVaxjlgeOr69O_g2wqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDfjK0LOJBCQJBCSAJQvq62mwFY6e-XAWAAaJjWbHi77AOAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzE5MTEwNCk7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMjU5NDkyNDY2HwDwi5ICgQQhNG1BME93ajM0Ym9ZRUw2dXRwc0JHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRGZqSzBMV0FCZ3RRVm9BSEFBZUFDQUFRQ0lBUUNRQVFHWUFRR2dBUUdvQVFHd0FRQzVBWFdyRFd5YW1ia193UUYxcXcxc21wbTVQOGtCQUFBQUFBQUE4RF9aQVFBCQ50UEFfNEFHRTZZMEQ5UUhOek13OW1BSUFvQUlCdFFJBSQAdg0I8FV3QUlBeUFJQTBBSUEyQUlBNEFJQTZBSUEtQUlBZ0FNQm1BTUJ1Z01KUVUxVE1UbzFPREUzNEFPOExZQUV0ZGVZQjRnRXVQV3NCNUFFQUpnRUFjRUVBQQVjFEFBQURKQgEHDQEYMkFRQThRUQ0OKEFBQUlnRnVTMnBCERMUUEFfc1FVARoJARhNRUZtcG1aAQIMdVRfSi4oAAAwLigACE5rRgkxyEFBOERfZ0JaQk84QVdUc2U4SC1BV2RnZG9DZ2dZRFZWTkVpQVlBa0FZQm1BWUFvUWFhbQVeMG01UDZnR0JMSUdKQWsRSwhBQUIdywRCaxkYAEMdGERMZ0dLQS4umgKZASFNQmJ6amc6BQI0T252bHdFZ0JDZ0FNWnEJb1hia19PZ2xCVFZNeE9qVTRNVGRBdkMxShFiDDhEOVIRDAxBQUJaHQwAaB0MAHAdDAB4HQwMNEFJazV48KQ4RDgu2AIA4AKjh0KAAwCIAwGQAwCYAxegAwGqAwDAA-CoAcgDANgDAOADAOgDAfgDAIAEAJIEBi91dC92M5gEAKIEDDE0MS45NC4xNy4zMqgEALIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNBTVMxOjU4MTfaBAIIAeAEAfAEvq62mwGIBQGYBQCgBf___________wHABQDJBQBl-RTwP9IFCQkFC3QAAADYBQHgBQHwBQH6BQQIABAAkAYBmAYAuAYAwQYBHzAAAPA_0AbGK9oGFgoQCREZAVwQABgA4AYM8gYCCACABwGIBwCgB0G6Bw8BSAgYACABtCy4CEAAyAe77APSBw0VdAE4CNoHBgknROAHAOoHAggA8Af9iwSKCAIQAA..&s=c9833b255d743caeeba6634805a3529d73be1c95",
                        ),
                        clickTrackers = null,
                        bannerImageUrl = "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/19/31070177/141fc119-b851-4d4d-9c17-b9fef5db5b0c.jpg",
                        brandImageUrl = null
                    )
                }
            }
    }

    @RunWith(MockitoJUnitRunner.Silent::class)
    class RetailMediaRepositoryTest {
        @Rule
        @JvmField
        val mockServer = MockServer()

        private lateinit var xanderApi: XanderApi
        private lateinit var httpApiFactory: HttpApiFactory

        @Before
        fun before() {
            httpApiFactory = HttpApiFactory(mockServer.baseUrl)
            xanderApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi()
        }

        @After
        fun after() {
            mockServer.stop()
            httpApiFactory.clearCache()
        }

        @Suppress("MaxLineLength")
        @Test
        fun should_parse_display() {
            mockServer.setDispatcher {
                MockResponse().setResponseCode(200)
                    .setBody(
                        readStringContentFile(
                            "retail_media_dyptique.json"
                        )
                    )
            }
            RetailMediaRepositoryImp(xanderApi, gson = Gson(), mock())
                .fetchAds(
                    request = RetailMediaRequest(
                        searchKeyword = "soda",
                    )
                ).test()
                .assertOf {
                    it.assertValue { retailMediaAdOp ->
                        retailMediaAdOp == RetailMediaAd(
                            retailMediaPlacement = RetailMediaPlacement(
                                borderColor = "#000000",
                                productsRetailMedia = listOf(
                                    ProductRetailMedia(
                                        productIds = listOf(
                                            5449000283870,
                                            5449000138514,
                                            5000112611878,
                                            5449000137517,
                                            5449000242136
                                        ),
                                        callToAction = null
                                    )
                                ),
                                template = TEMPLATE_RETAIL_MEDIA.NATIVE_ITM_DIPTYQUE,
                                callToAction = CallToActionRetailMedia(
                                    text = "CTA NAME REDIRECT",
                                    shopId = "3919",
                                    redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                                    textHoverColor = "#ffffff",
                                    backgroundColor = "#f5a623",
                                    textColor = "#ffffff",
                                    backgroundHoverColor = "#d0021b"
                                )
                            ),
                            impressionTrackers = listOf(
                                "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                                "https://ams1-ib.adnxs.com/it?an_audit=0&e=wqT_3QLzCcDzBAAAAwDWAAUBCMC2xI8GEO-Fw6Gg6NDVaxjlgeOr69O_g2wqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDfjK0LOJBCQJBCSAJQvq62mwFY6e-XAWAAaJjWbHi77AOAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzE5MTEwNCk7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMjU5NDkyNDY2HwDwi5ICgQQhNG1BME93ajM0Ym9ZRUw2dXRwc0JHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRGZqSzBMV0FCZ3RRVm9BSEFBZUFDQUFRQ0lBUUNRQVFHWUFRR2dBUUdvQVFHd0FRQzVBWFdyRFd5YW1ia193UUYxcXcxc21wbTVQOGtCQUFBQUFBQUE4RF9aQVFBCQ50UEFfNEFHRTZZMEQ5UUhOek13OW1BSUFvQUlCdFFJBSQAdg0I8FV3QUlBeUFJQTBBSUEyQUlBNEFJQTZBSUEtQUlBZ0FNQm1BTUJ1Z01KUVUxVE1UbzFPREUzNEFPOExZQUV0ZGVZQjRnRXVQV3NCNUFFQUpnRUFjRUVBQQVjFEFBQURKQgEHDQEYMkFRQThRUQ0OKEFBQUlnRnVTMnBCERMUUEFfc1FVARoJARhNRUZtcG1aAQIMdVRfSi4oAAAwLigACE5rRgkxyEFBOERfZ0JaQk84QVdUc2U4SC1BV2RnZG9DZ2dZRFZWTkVpQVlBa0FZQm1BWUFvUWFhbQVeMG01UDZnR0JMSUdKQWsRSwhBQUIdywRCaxkYAEMdGERMZ0dLQS4umgKZASFNQmJ6amc6BQI0T252bHdFZ0JDZ0FNWnEJb1hia19PZ2xCVFZNeE9qVTRNVGRBdkMxShFiDDhEOVIRDAxBQUJaHQwAaB0MAHAdDAB4HQwMNEFJazV48KQ4RDgu2AIA4AKjh0KAAwCIAwGQAwCYAxegAwGqAwDAA-CoAcgDANgDAOADAOgDAfgDAIAEAJIEBi91dC92M5gEAKIEDDE0MS45NC4xNy4zMqgEALIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNBTVMxOjU4MTfaBAIIAeAEAfAEvq62mwGIBQGYBQCgBf___________wHABQDJBQBl-RTwP9IFCQkFC3QAAADYBQHgBQHwBQH6BQQIABAAkAYBmAYAuAYAwQYBHzAAAPA_0AbGK9oGFgoQCREZAVwQABgA4AYM8gYCCACABwGIBwCgB0G6Bw8BSAgYACABtCy4CEAAyAe77APSBw0VdAE4CNoHBgknROAHAOoHAggA8Af9iwSKCAIQAA..&s=c9833b255d743caeeba6634805a3529d73be1c95",
                            ),
                            clickTrackers = listOf(
                                "https://ad.doubleclick.net/ddm/clk/518598189;326617531;x?http://intermarche.com/boutique/3919",
                                "https://ams1-ib.adnxs.com/click?mpmZmZmZuT-amZmZmZm5PwAAAAAAAOA_mpmZmZmZuT-amZmZmZm5P-_CMARCQ6tr5cB4tZ7-BmxAG_FhAAAAAF9GawEQIQAAECEAAAIAAAA-l20T6fclAAAAAABVU0QAVVNEAAEAAQAYKwAAAAABAQQCAAAAALYAEyX4hgAAAAA./bcr=AAAAAAAA8D8=/cnd=%21MBbzjgj34boYEL6utpsBGOnvlwEgBCgAMZqZmZmZmbk_OglBTVMxOjU4MTdAvC1JAAAAAAAA8D9RAAAAAAAAAABZAAAAAAAAAABhAAAAAAAAAABpAAAAAAAAAABxAAAAAAAAAAB4AIkBAAAAAAAA8D8./cca=ODQ2NCNBTVMxOjU4MTc=/bn=63035/"

                            ),
                            bannerImageUrl = "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/19/31070177/141fc119-b851-4d4d-9c17-b9fef5db5b0c.jpg",
                            brandImageUrl = null
                        )
                    }
                }
        }

        @Suppress("MaxLineLength")
        @Test
        fun should_map_click_traker_to_null_when_they_are_null_in_json() {

            mockServer.setDispatcher {
                MockResponse().setResponseCode(200)
                    .setBody(
                        readStringContentFile("retail_media_dyptique_null_click_tracker.json")
                    )
            }
            RetailMediaRepositoryImp(xanderApi, gson = Gson(), mock())
                .fetchAds(
                    request = RetailMediaRequest(
                        searchKeyword = "soda",
                    )
                ).test()
                .assertOf {
                    it.assertValue { retailMediaAdOp ->
                        retailMediaAdOp == RetailMediaAd(
                            retailMediaPlacement = RetailMediaPlacement(
                                borderColor = "#000000",
                                productsRetailMedia = listOf(
                                    ProductRetailMedia(
                                        productIds = listOf(
                                            5449000283870,
                                            5449000138514,
                                            5000112611878,
                                            5449000137517,
                                            5449000242136
                                        ),
                                        callToAction = null
                                    )
                                ),
                                template = TEMPLATE_RETAIL_MEDIA.NATIVE_ITM_DIPTYQUE,
                                callToAction = CallToActionRetailMedia(
                                    text = "CTA NAME REDIRECT",
                                    shopId = "3919",
                                    redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                                    textHoverColor = "#ffffff",
                                    backgroundColor = "#f5a623",
                                    textColor = "#ffffff",
                                    backgroundHoverColor = "#d0021b"
                                )
                            ),
                            impressionTrackers = listOf(
                                "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                                "https://ams1-ib.adnxs.com/it?an_audit=0&e=wqT_3QLzCcDzBAAAAwDWAAUBCMC2xI8GEO-Fw6Gg6NDVaxjlgeOr69O_g2wqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDfjK0LOJBCQJBCSAJQvq62mwFY6e-XAWAAaJjWbHi77AOAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzE5MTEwNCk7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMjU5NDkyNDY2HwDwi5ICgQQhNG1BME93ajM0Ym9ZRUw2dXRwc0JHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRGZqSzBMV0FCZ3RRVm9BSEFBZUFDQUFRQ0lBUUNRQVFHWUFRR2dBUUdvQVFHd0FRQzVBWFdyRFd5YW1ia193UUYxcXcxc21wbTVQOGtCQUFBQUFBQUE4RF9aQVFBCQ50UEFfNEFHRTZZMEQ5UUhOek13OW1BSUFvQUlCdFFJBSQAdg0I8FV3QUlBeUFJQTBBSUEyQUlBNEFJQTZBSUEtQUlBZ0FNQm1BTUJ1Z01KUVUxVE1UbzFPREUzNEFPOExZQUV0ZGVZQjRnRXVQV3NCNUFFQUpnRUFjRUVBQQVjFEFBQURKQgEHDQEYMkFRQThRUQ0OKEFBQUlnRnVTMnBCERMUUEFfc1FVARoJARhNRUZtcG1aAQIMdVRfSi4oAAAwLigACE5rRgkxyEFBOERfZ0JaQk84QVdUc2U4SC1BV2RnZG9DZ2dZRFZWTkVpQVlBa0FZQm1BWUFvUWFhbQVeMG01UDZnR0JMSUdKQWsRSwhBQUIdywRCaxkYAEMdGERMZ0dLQS4umgKZASFNQmJ6amc6BQI0T252bHdFZ0JDZ0FNWnEJb1hia19PZ2xCVFZNeE9qVTRNVGRBdkMxShFiDDhEOVIRDAxBQUJaHQwAaB0MAHAdDAB4HQwMNEFJazV48KQ4RDgu2AIA4AKjh0KAAwCIAwGQAwCYAxegAwGqAwDAA-CoAcgDANgDAOADAOgDAfgDAIAEAJIEBi91dC92M5gEAKIEDDE0MS45NC4xNy4zMqgEALIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNBTVMxOjU4MTfaBAIIAeAEAfAEvq62mwGIBQGYBQCgBf___________wHABQDJBQBl-RTwP9IFCQkFC3QAAADYBQHgBQHwBQH6BQQIABAAkAYBmAYAuAYAwQYBHzAAAPA_0AbGK9oGFgoQCREZAVwQABgA4AYM8gYCCACABwGIBwCgB0G6Bw8BSAgYACABtCy4CEAAyAe77APSBw0VdAE4CNoHBgknROAHAOoHAggA8Af9iwSKCAIQAA..&s=c9833b255d743caeeba6634805a3529d73be1c95",
                            ),
                            clickTrackers = null,
                            bannerImageUrl = "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/19/31070177/141fc119-b851-4d4d-9c17-b9fef5db5b0c.jpg",
                            brandImageUrl = null
                        )
                    }
                }
        }
    }
}
