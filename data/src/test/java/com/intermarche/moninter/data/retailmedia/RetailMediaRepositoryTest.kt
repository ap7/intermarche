package com.intermarche.moninter.data.retailmedia

import com.google.gson.Gson
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.data.utils.readStringContentFile
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.retailmedia.CallToActionRetailMedia
import com.intermarche.moninter.domain.retailmedia.ProductRetailMedia
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.TemplateRetailMediaFormat
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner.Silent::class)
class RetailMediaRepositoryTest {
    @Rule
    @JvmField
    val mockServer = MockServer()

    private lateinit var xanderApi: XanderApi
    private lateinit var httpApiFactory: HttpApiFactory

    @Mock
    private lateinit var uniqueIdGenerator: UniqueIdGenerator
    lateinit var repositoryImp: RetailMediaRepositoryImp

    @Before
    fun before() {
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        xanderApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi()
        given(uniqueIdGenerator.getAdvertisingId()).willReturn(Single.just("test"))
        repositoryImp = RetailMediaRepositoryImp(
            xanderApi,
            gson = Gson(),
            uniqueIdGenerator = uniqueIdGenerator,
            okHttpClient = mock(),
        )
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
                        "retail_media_display.json",
                    ),
                )
        }
        repositoryImp
            .fetchAds(
                requests = listOf(
                    RetailMediaRequest(
                        searchKeyword = "soda",
                        placementID = 1,
                    ),
                ),
            ).test()
            .assertOf {
                it.assertValue { retailMediaAdOp ->
                    retailMediaAdOp.get(0) == RetailMediaAd(
                        borderColor = "#f5a623",
                        productsRetailMedia = emptyList(),
                        template = TemplateRetailMediaFormat.DISPLAY,
                        callToAction = CallToActionRetailMedia(
                            text = "Voir les produits",
                            shopId = "3919",
                            redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                            textHoverColor = null,
                            backgroundColor = null,
                            textColor = null,
                            backgroundHoverColor = null,
                        ),
                        impressionTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27144881.326969326;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27144881.326969326;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                            "https://fra1-ib.adnxs.com/it?an_audit=0&e=wqT_3QL1CcD1BAAAAwDWAAUBCJT5v48GEIu6z-6-nujYJhiVoOD845HaiGMqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDnmbYLOJBCQJBCSAJQsK6VoQFY6e-XAWAAaJjWbHjE1wWAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzExNzcxNik7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMzc5OTE0NzI2HwDwi5ICgQQhMG1ILS1BaXk2OVlZRUxDdWxhRUJHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRG5tYllMV0FCZzdRVm9BSEF1ZUFpQUFZd0RpQUVBa0FFQm1BRUJvQUVCcUFFQnNBRUF1UUYxcXcxc21wbTVQOEVCZGFzTmJKcVp1VF9KQVFBQUFBQUFBUEFfMlFFAQqAQUFBRHdQLUFCaE9tTkFfVUJ6Y3pNUFpnQ0FLQUNBYlVDASIIQUwwCQjwVU1BQ0FNZ0NBTkFDakFQWUFnRGdBZ0RvQWdENEFnQ0FBd0dZQXdHNkF3bEdVa0V4T2pVek1URGdBN3N0Z0FTMTE1Z0hpQVN6X3RZSGtBUUFtQVFCd1FRBWMFAQhNa0UFCAUBGERZQkFEeEIFDAkBHGlBVy1LYWtGCQ4YQUE4RC14QhHUIEFBQXdRV2FtWgUCCDVQOC4oAARfUi4oAAgyUVUBLxH8sEZrRTd3QmJTSGlRajRCWjJCMmdLQ0JnTlZVMFNJQmdDUUJnR1lCZ0NoQnBxWgVeLGJrX3FBWUVzZ1lrQx2AAEUdDABHHQwASR0MOHVBWUuaApkBITB4Vm5hdzoFAjBPbnZsd0VnQkNnQU1aGW0ET2cuUQEUQkF1eTFKAb8BAQw4RDlSAQgJAQRCWgkIAQEEQmgBBgkBBEJwCQgBAQRCeAEGCQEQQjRBSWs1ZPDtOEQ4LtgCAOACo4dCgAMAiAMBkAMAmAMXoAMBqgMAwAPgqAHIAwDYAwDgAwDoAwD4AwCABACSBAYvdXQvdjOYBACiBA0xNzYuMTg2LjEyMC44qATBOLIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNGUkExOjUzMTDaBAIIAeAEAfAEsK6VoQGIBQGYBQCgBf___________wHABQDJBQAAAAAAAPA_0gUJCQAAAAAAAAAA2AUB4AUB8AUB-gUECAAQAJAGAZgGALgGAMEGAAAAAAAA8D_QBsYr2gYWChAAAAAAAAAAABEIYBAAGADgBgzyBgIIAIAHAYgHAKAHQboHDwgFGkAgADAAOLgIQADIB8TXBdIHDRV0ATgI2gcGCSdE4AcA6gcCCADwB8K_A4oIAhAA&s=a1d81bc411dabc0471f7fe16f76352cd3b23adae",
                        ),
                        bannerImageUrl =
                        "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/25/31190049/cf095eb4-019f-483a-b9fc-915fab463e15.jpg",
                        brandImageUrl = null,
                        clickTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/clk/519154606;326969326;s?monintermarche://intermarche.com/boutique/3919",
                            "https://fra1-ib.adnxs.com/click?mpmZmZmZuT-amZmZmZm5PwAAAAAAAOA_mpmZmZmZuT-amZmZmZm5Pwvd0-3zoLEmFRCYP45oEWOU_O9hAAAAAOeMbQEQIQAAECEAAAIAAAAwVyUU6fclAAAAAABVU0QAVVNEAAEAAQAYKwAAAAABAQQCAAAAALYAmSUhtwAAAAA./bcr=AAAAAAAA8D8=/cnd=%210xVnawiy69YYELCulaEBGOnvlwEgBCgAMZqZmZmZmbk_OglGUkExOjUzMTBAuy1JAAAAAAAA8D9RAAAAAAAAAABZAAAAAAAAAABhAAAAAAAAAABpAAAAAAAAAABxAAAAAAAAAAB4AIkBAAAAAAAA8D8./cca=ODQ2NCNGUkExOjUzMTA=/bn=93124/",
                        ),
                        auctionId = "auction_id",
                    )
                }
            }
    }

    @Suppress("MaxLineLength")
    @Test
    fun should_parse_display_with_template_alternate() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200)
                .setBody(
                    readStringContentFile(
                        "retail_media_template_display_web_app.json",
                    ),
                )
        }
        repositoryImp
            .fetchAds(
                requests = listOf(
                    RetailMediaRequest(
                        searchKeyword = "soda",
                        placementID = 1,
                    ),
                ),
            ).test()
            .assertOf {
                it.assertValue { retailMediaAdOp ->
                    retailMediaAdOp.get(0) == RetailMediaAd(
                        borderColor = "#f5a623",
                        productsRetailMedia = emptyList(),
                        template = TemplateRetailMediaFormat.DISPLAY,
                        callToAction = CallToActionRetailMedia(
                            text = "Voir les produits",
                            shopId = "3919",
                            redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                            textHoverColor = null,
                            backgroundColor = null,
                            textColor = null,
                            backgroundHoverColor = null,
                        ),
                        impressionTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27144881.326969326;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27144881.326969326;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                            "https://fra1-ib.adnxs.com/it?an_audit=0&e=wqT_3QL1CcD1BAAAAwDWAAUBCJT5v48GEIu6z-6-nujYJhiVoOD845HaiGMqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDnmbYLOJBCQJBCSAJQsK6VoQFY6e-XAWAAaJjWbHjE1wWAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzExNzcxNik7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMzc5OTE0NzI2HwDwi5ICgQQhMG1ILS1BaXk2OVlZRUxDdWxhRUJHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRG5tYllMV0FCZzdRVm9BSEF1ZUFpQUFZd0RpQUVBa0FFQm1BRUJvQUVCcUFFQnNBRUF1UUYxcXcxc21wbTVQOEVCZGFzTmJKcVp1VF9KQVFBQUFBQUFBUEFfMlFFAQqAQUFBRHdQLUFCaE9tTkFfVUJ6Y3pNUFpnQ0FLQUNBYlVDASIIQUwwCQjwVU1BQ0FNZ0NBTkFDakFQWUFnRGdBZ0RvQWdENEFnQ0FBd0dZQXdHNkF3bEdVa0V4T2pVek1URGdBN3N0Z0FTMTE1Z0hpQVN6X3RZSGtBUUFtQVFCd1FRBWMFAQhNa0UFCAUBGERZQkFEeEIFDAkBHGlBVy1LYWtGCQ4YQUE4RC14QhHUIEFBQXdRV2FtWgUCCDVQOC4oAARfUi4oAAgyUVUBLxH8sEZrRTd3QmJTSGlRajRCWjJCMmdLQ0JnTlZVMFNJQmdDUUJnR1lCZ0NoQnBxWgVeLGJrX3FBWUVzZ1lrQx2AAEUdDABHHQwASR0MOHVBWUuaApkBITB4Vm5hdzoFAjBPbnZsd0VnQkNnQU1aGW0ET2cuUQEUQkF1eTFKAb8BAQw4RDlSAQgJAQRCWgkIAQEEQmgBBgkBBEJwCQgBAQRCeAEGCQEQQjRBSWs1ZPDtOEQ4LtgCAOACo4dCgAMAiAMBkAMAmAMXoAMBqgMAwAPgqAHIAwDYAwDgAwDoAwD4AwCABACSBAYvdXQvdjOYBACiBA0xNzYuMTg2LjEyMC44qATBOLIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNGUkExOjUzMTDaBAIIAeAEAfAEsK6VoQGIBQGYBQCgBf___________wHABQDJBQAAAAAAAPA_0gUJCQAAAAAAAAAA2AUB4AUB8AUB-gUECAAQAJAGAZgGALgGAMEGAAAAAAAA8D_QBsYr2gYWChAAAAAAAAAAABEIYBAAGADgBgzyBgIIAIAHAYgHAKAHQboHDwgFGkAgADAAOLgIQADIB8TXBdIHDRV0ATgI2gcGCSdE4AcA6gcCCADwB8K_A4oIAhAA&s=a1d81bc411dabc0471f7fe16f76352cd3b23adae",
                        ),
                        bannerImageUrl =
                        "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/25/31190049/cf095eb4-019f-483a-b9fc-915fab463e15.jpg",
                        brandImageUrl = null,
                        clickTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/clk/519154606;326969326;s?monintermarche://intermarche.com/boutique/3919",
                            "https://fra1-ib.adnxs.com/click?mpmZmZmZuT-amZmZmZm5PwAAAAAAAOA_mpmZmZmZuT-amZmZmZm5Pwvd0-3zoLEmFRCYP45oEWOU_O9hAAAAAOeMbQEQIQAAECEAAAIAAAAwVyUU6fclAAAAAABVU0QAVVNEAAEAAQAYKwAAAAABAQQCAAAAALYAmSUhtwAAAAA./bcr=AAAAAAAA8D8=/cnd=%210xVnawiy69YYELCulaEBGOnvlwEgBCgAMZqZmZmZmbk_OglGUkExOjUzMTBAuy1JAAAAAAAA8D9RAAAAAAAAAABZAAAAAAAAAABhAAAAAAAAAABpAAAAAAAAAABxAAAAAAAAAAB4AIkBAAAAAAAA8D8./cca=ODQ2NCNGUkExOjUzMTA=/bn=93124/",
                        ),
                        auctionId = "auction_id",
                    )
                }
            }
    }

    @Suppress("MaxLineLength")
    @Test
    fun should_parse_diptyque() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200)
                .setBody(
                    readStringContentFile(
                        "retail_media_diptyque.json",
                    ),
                )
        }
        repositoryImp.fetchAds(
            requests = listOf(
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 1,
                ),
            ),
        ).test()
            .assertOf {
                it.assertValue { retailMediaAdOp ->
                    retailMediaAdOp.get(0) == RetailMediaAd(
                        borderColor = "#000000",
                        productsRetailMedia = listOf(
                            ProductRetailMedia(
                                productIds = listOf(
                                    "5449000283870",
                                    "5449000138514",
                                    "5000112611878",
                                    "5449000137517",
                                    "5449000242136",
                                ),
                                callToAction = null,
                            ),
                        ),
                        template = TemplateRetailMediaFormat.DIPTIQUEV1,
                        callToAction = CallToActionRetailMedia(
                            text = "CTA NAME REDIRECT",
                            shopId = "3919",
                            redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                            textHoverColor = "#ffffff",
                            backgroundColor = "#f5a623",
                            textColor = "#ffffff",
                            backgroundHoverColor = "#d0021b",
                        ),
                        impressionTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                            "https://ams1-ib.adnxs.com/it?an_audit=0&e=wqT_3QLzCcDzBAAAAwDWAAUBCMC2xI8GEO-Fw6Gg6NDVaxjlgeOr69O_g2wqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDfjK0LOJBCQJBCSAJQvq62mwFY6e-XAWAAaJjWbHi77AOAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzE5MTEwNCk7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMjU5NDkyNDY2HwDwi5ICgQQhNG1BME93ajM0Ym9ZRUw2dXRwc0JHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRGZqSzBMV0FCZ3RRVm9BSEFBZUFDQUFRQ0lBUUNRQVFHWUFRR2dBUUdvQVFHd0FRQzVBWFdyRFd5YW1ia193UUYxcXcxc21wbTVQOGtCQUFBQUFBQUE4RF9aQVFBCQ50UEFfNEFHRTZZMEQ5UUhOek13OW1BSUFvQUlCdFFJBSQAdg0I8FV3QUlBeUFJQTBBSUEyQUlBNEFJQTZBSUEtQUlBZ0FNQm1BTUJ1Z01KUVUxVE1UbzFPREUzNEFPOExZQUV0ZGVZQjRnRXVQV3NCNUFFQUpnRUFjRUVBQQVjFEFBQURKQgEHDQEYMkFRQThRUQ0OKEFBQUlnRnVTMnBCERMUUEFfc1FVARoJARhNRUZtcG1aAQIMdVRfSi4oAAAwLigACE5rRgkxyEFBOERfZ0JaQk84QVdUc2U4SC1BV2RnZG9DZ2dZRFZWTkVpQVlBa0FZQm1BWUFvUWFhbQVeMG01UDZnR0JMSUdKQWsRSwhBQUIdywRCaxkYAEMdGERMZ0dLQS4umgKZASFNQmJ6amc6BQI0T252bHdFZ0JDZ0FNWnEJb1hia19PZ2xCVFZNeE9qVTRNVGRBdkMxShFiDDhEOVIRDAxBQUJaHQwAaB0MAHAdDAB4HQwMNEFJazV48KQ4RDgu2AIA4AKjh0KAAwCIAwGQAwCYAxegAwGqAwDAA-CoAcgDANgDAOADAOgDAfgDAIAEAJIEBi91dC92M5gEAKIEDDE0MS45NC4xNy4zMqgEALIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNBTVMxOjU4MTfaBAIIAeAEAfAEvq62mwGIBQGYBQCgBf___________wHABQDJBQBl-RTwP9IFCQkFC3QAAADYBQHgBQHwBQH6BQQIABAAkAYBmAYAuAYAwQYBHzAAAPA_0AbGK9oGFgoQCREZAVwQABgA4AYM8gYCCACABwGIBwCgB0G6Bw8BSAgYACABtCy4CEAAyAe77APSBw0VdAE4CNoHBgknROAHAOoHAggA8Af9iwSKCAIQAA..&s=c9833b255d743caeeba6634805a3529d73be1c95",
                        ),
                        clickTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/clk/518598189;326617531;x?http://intermarche.com/boutique/3919",
                            "https://ams1-ib.adnxs.com/click?mpmZmZmZuT-amZmZmZm5PwAAAAAAAOA_mpmZmZmZuT-amZmZmZm5P-_CMARCQ6tr5cB4tZ7-BmxAG_FhAAAAAF9GawEQIQAAECEAAAIAAAA-l20T6fclAAAAAABVU0QAVVNEAAEAAQAYKwAAAAABAQQCAAAAALYAEyX4hgAAAAA./bcr=AAAAAAAA8D8=/cnd=%21MBbzjgj34boYEL6utpsBGOnvlwEgBCgAMZqZmZmZmbk_OglBTVMxOjU4MTdAvC1JAAAAAAAA8D9RAAAAAAAAAABZAAAAAAAAAABhAAAAAAAAAABpAAAAAAAAAABxAAAAAAAAAAB4AIkBAAAAAAAA8D8./cca=ODQ2NCNBTVMxOjU4MTc=/bn=63035/",

                        ),
                        bannerImageUrl = "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/19/31070177/141fc119-b851-4d4d-9c17-b9fef5db5b0c.jpg",
                        brandImageUrl = null,
                        auctionId = "auction_id",
                        title = null,
                    )
                }
            }
    }

    @Suppress("MaxLineLength")
    @Test
    fun should_parse_diptyque_with_template_alternate() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200)
                .setBody(
                    readStringContentFile(
                        "retail_diptyque_template_app_web.json",
                    ),
                )
        }
        repositoryImp.fetchAds(
            requests = listOf(
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 1,
                ),
            ),
        ).test()
            .assertOf {
                it.assertValue { retailMediaAdOp ->
                    retailMediaAdOp.get(0) == RetailMediaAd(
                        borderColor = "#000000",
                        productsRetailMedia = listOf(
                            ProductRetailMedia(
                                productIds = listOf(
                                    "5449000283870",
                                    "5449000138514",
                                    "5000112611878",
                                    "5449000137517",
                                    "5449000242136",
                                ),
                                callToAction = null,
                            ),
                        ),
                        template = TemplateRetailMediaFormat.DIPTIQUEV1,
                        callToAction = CallToActionRetailMedia(
                            text = "CTA NAME REDIRECT",
                            shopId = "3919",
                            redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                            textHoverColor = "#ffffff",
                            backgroundColor = "#f5a623",
                            textColor = "#ffffff",
                            backgroundHoverColor = "#d0021b",
                        ),
                        impressionTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                            "https://ams1-ib.adnxs.com/it?an_audit=0&e=wqT_3QLzCcDzBAAAAwDWAAUBCMC2xI8GEO-Fw6Gg6NDVaxjlgeOr69O_g2wqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDfjK0LOJBCQJBCSAJQvq62mwFY6e-XAWAAaJjWbHi77AOAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzE5MTEwNCk7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMjU5NDkyNDY2HwDwi5ICgQQhNG1BME93ajM0Ym9ZRUw2dXRwc0JHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRGZqSzBMV0FCZ3RRVm9BSEFBZUFDQUFRQ0lBUUNRQVFHWUFRR2dBUUdvQVFHd0FRQzVBWFdyRFd5YW1ia193UUYxcXcxc21wbTVQOGtCQUFBQUFBQUE4RF9aQVFBCQ50UEFfNEFHRTZZMEQ5UUhOek13OW1BSUFvQUlCdFFJBSQAdg0I8FV3QUlBeUFJQTBBSUEyQUlBNEFJQTZBSUEtQUlBZ0FNQm1BTUJ1Z01KUVUxVE1UbzFPREUzNEFPOExZQUV0ZGVZQjRnRXVQV3NCNUFFQUpnRUFjRUVBQQVjFEFBQURKQgEHDQEYMkFRQThRUQ0OKEFBQUlnRnVTMnBCERMUUEFfc1FVARoJARhNRUZtcG1aAQIMdVRfSi4oAAAwLigACE5rRgkxyEFBOERfZ0JaQk84QVdUc2U4SC1BV2RnZG9DZ2dZRFZWTkVpQVlBa0FZQm1BWUFvUWFhbQVeMG01UDZnR0JMSUdKQWsRSwhBQUIdywRCaxkYAEMdGERMZ0dLQS4umgKZASFNQmJ6amc6BQI0T252bHdFZ0JDZ0FNWnEJb1hia19PZ2xCVFZNeE9qVTRNVGRBdkMxShFiDDhEOVIRDAxBQUJaHQwAaB0MAHAdDAB4HQwMNEFJazV48KQ4RDgu2AIA4AKjh0KAAwCIAwGQAwCYAxegAwGqAwDAA-CoAcgDANgDAOADAOgDAfgDAIAEAJIEBi91dC92M5gEAKIEDDE0MS45NC4xNy4zMqgEALIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNBTVMxOjU4MTfaBAIIAeAEAfAEvq62mwGIBQGYBQCgBf___________wHABQDJBQBl-RTwP9IFCQkFC3QAAADYBQHgBQHwBQH6BQQIABAAkAYBmAYAuAYAwQYBHzAAAPA_0AbGK9oGFgoQCREZAVwQABgA4AYM8gYCCACABwGIBwCgB0G6Bw8BSAgYACABtCy4CEAAyAe77APSBw0VdAE4CNoHBgknROAHAOoHAggA8Af9iwSKCAIQAA..&s=c9833b255d743caeeba6634805a3529d73be1c95",
                        ),
                        clickTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/clk/518598189;326617531;x?http://intermarche.com/boutique/3919",
                            "https://ams1-ib.adnxs.com/click?mpmZmZmZuT-amZmZmZm5PwAAAAAAAOA_mpmZmZmZuT-amZmZmZm5P-_CMARCQ6tr5cB4tZ7-BmxAG_FhAAAAAF9GawEQIQAAECEAAAIAAAA-l20T6fclAAAAAABVU0QAVVNEAAEAAQAYKwAAAAABAQQCAAAAALYAEyX4hgAAAAA./bcr=AAAAAAAA8D8=/cnd=%21MBbzjgj34boYEL6utpsBGOnvlwEgBCgAMZqZmZmZmbk_OglBTVMxOjU4MTdAvC1JAAAAAAAA8D9RAAAAAAAAAABZAAAAAAAAAABhAAAAAAAAAABpAAAAAAAAAABxAAAAAAAAAAB4AIkBAAAAAAAA8D8./cca=ODQ2NCNBTVMxOjU4MTc=/bn=63035/",

                        ),
                        bannerImageUrl = "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/19/31070177/141fc119-b851-4d4d-9c17-b9fef5db5b0c.jpg",
                        brandImageUrl = null,
                        auctionId = "auction_id",
                        title = null,
                    )
                }
            }
    }

    @Suppress("MaxLineLength")
    @Test
    fun should_parse_diptyque_with_desc2_not_empty() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200)
                .setBody(
                    readStringContentFile(
                        "retail_media_desc2_not_empty.json",
                    ),
                )
        }
        repositoryImp.fetchAds(
            requests = listOf(
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 1,
                ),
            ),
        ).test()
            .assertOf {
                it.assertValue { retailMediaAdOp ->
                    retailMediaAdOp.get(0) == RetailMediaAd(
                        borderColor = "#000000",
                        productsRetailMedia = listOf(
                            ProductRetailMedia(
                                productIds = listOf(
                                    "5449000283870",
                                    "5449000138514",
                                    "5000112611878",
                                    "5449000137517",
                                    "5449000242136",
                                ),
                                callToAction = null,
                            ),
                        ),
                        template = TemplateRetailMediaFormat.DIPTIQUEV1,
                        callToAction = CallToActionRetailMedia(
                            text = "CTA NAME REDIRECT",
                            shopId = "3919",
                            redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                            textHoverColor = "#ffffff",
                            backgroundColor = "#f5a623",
                            textColor = "#ffffff",
                            backgroundHoverColor = "#d0021b",
                        ),
                        impressionTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                            "https://ams1-ib.adnxs.com/it?an_audit=0&e=wqT_3QLzCcDzBAAAAwDWAAUBCMC2xI8GEO-Fw6Gg6NDVaxjlgeOr69O_g2wqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDfjK0LOJBCQJBCSAJQvq62mwFY6e-XAWAAaJjWbHi77AOAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzE5MTEwNCk7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMjU5NDkyNDY2HwDwi5ICgQQhNG1BME93ajM0Ym9ZRUw2dXRwc0JHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRGZqSzBMV0FCZ3RRVm9BSEFBZUFDQUFRQ0lBUUNRQVFHWUFRR2dBUUdvQVFHd0FRQzVBWFdyRFd5YW1ia193UUYxcXcxc21wbTVQOGtCQUFBQUFBQUE4RF9aQVFBCQ50UEFfNEFHRTZZMEQ5UUhOek13OW1BSUFvQUlCdFFJBSQAdg0I8FV3QUlBeUFJQTBBSUEyQUlBNEFJQTZBSUEtQUlBZ0FNQm1BTUJ1Z01KUVUxVE1UbzFPREUzNEFPOExZQUV0ZGVZQjRnRXVQV3NCNUFFQUpnRUFjRUVBQQVjFEFBQURKQgEHDQEYMkFRQThRUQ0OKEFBQUlnRnVTMnBCERMUUEFfc1FVARoJARhNRUZtcG1aAQIMdVRfSi4oAAAwLigACE5rRgkxyEFBOERfZ0JaQk84QVdUc2U4SC1BV2RnZG9DZ2dZRFZWTkVpQVlBa0FZQm1BWUFvUWFhbQVeMG01UDZnR0JMSUdKQWsRSwhBQUIdywRCaxkYAEMdGERMZ0dLQS4umgKZASFNQmJ6amc6BQI0T252bHdFZ0JDZ0FNWnEJb1hia19PZ2xCVFZNeE9qVTRNVGRBdkMxShFiDDhEOVIRDAxBQUJaHQwAaB0MAHAdDAB4HQwMNEFJazV48KQ4RDgu2AIA4AKjh0KAAwCIAwGQAwCYAxegAwGqAwDAA-CoAcgDANgDAOADAOgDAfgDAIAEAJIEBi91dC92M5gEAKIEDDE0MS45NC4xNy4zMqgEALIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNBTVMxOjU4MTfaBAIIAeAEAfAEvq62mwGIBQGYBQCgBf___________wHABQDJBQBl-RTwP9IFCQkFC3QAAADYBQHgBQHwBQH6BQQIABAAkAYBmAYAuAYAwQYBHzAAAPA_0AbGK9oGFgoQCREZAVwQABgA4AYM8gYCCACABwGIBwCgB0G6Bw8BSAgYACABtCy4CEAAyAe77APSBw0VdAE4CNoHBgknROAHAOoHAggA8Af9iwSKCAIQAA..&s=c9833b255d743caeeba6634805a3529d73be1c95",
                        ),
                        clickTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/clk/518598189;326617531;x?http://intermarche.com/boutique/3919",
                            "https://ams1-ib.adnxs.com/click?mpmZmZmZuT-amZmZmZm5PwAAAAAAAOA_mpmZmZmZuT-amZmZmZm5P-_CMARCQ6tr5cB4tZ7-BmxAG_FhAAAAAF9GawEQIQAAECEAAAIAAAA-l20T6fclAAAAAABVU0QAVVNEAAEAAQAYKwAAAAABAQQCAAAAALYAEyX4hgAAAAA./bcr=AAAAAAAA8D8=/cnd=%21MBbzjgj34boYEL6utpsBGOnvlwEgBCgAMZqZmZmZmbk_OglBTVMxOjU4MTdAvC1JAAAAAAAA8D9RAAAAAAAAAABZAAAAAAAAAABhAAAAAAAAAABpAAAAAAAAAABxAAAAAAAAAAB4AIkBAAAAAAAA8D8./cca=ODQ2NCNBTVMxOjU4MTc=/bn=63035/",

                        ),
                        bannerImageUrl = "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/19/31070177/141fc119-b851-4d4d-9c17-b9fef5db5b0c.jpg",
                        brandImageUrl = null,
                        auctionId = "auction_id",
                        title = null,
                    )
                }
            }
    }

    @Suppress("MaxLineLength", "LongMethod")
    @Test
    fun should_parse_retail_media_even_when_aaid_failed() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200)
                .setBody(
                    readStringContentFile(
                        "retail_media_diptyque.json",
                    ),
                )
        }
        given(uniqueIdGenerator.getAdvertisingId()).willReturn(Single.error(Throwable("No aaid")))
        repositoryImp.fetchAds(
            requests = listOf(
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 1,
                ),
            ),
        ).test()
            .assertOf {
                it.assertValue { retailMediaAdOp ->
                    retailMediaAdOp.get(0) == RetailMediaAd(

                        borderColor = "#000000",
                        productsRetailMedia = listOf(
                            ProductRetailMedia(
                                productIds = listOf(
                                    "5449000283870",
                                    "5449000138514",
                                    "5000112611878",
                                    "5449000137517",
                                    "5449000242136",
                                ),
                                callToAction = null,
                            ),
                        ),
                        template = TemplateRetailMediaFormat.DIPTIQUEV1,
                        callToAction = CallToActionRetailMedia(
                            text = "CTA NAME REDIRECT",
                            shopId = "3919",
                            redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                            textHoverColor = "#ffffff",
                            backgroundColor = "#f5a623",
                            textColor = "#ffffff",
                            backgroundHoverColor = "#d0021b",
                        ),
                        impressionTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                            "https://ams1-ib.adnxs.com/it?an_audit=0&e=wqT_3QLzCcDzBAAAAwDWAAUBCMC2xI8GEO-Fw6Gg6NDVaxjlgeOr69O_g2wqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDfjK0LOJBCQJBCSAJQvq62mwFY6e-XAWAAaJjWbHi77AOAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzE5MTEwNCk7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMjU5NDkyNDY2HwDwi5ICgQQhNG1BME93ajM0Ym9ZRUw2dXRwc0JHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRGZqSzBMV0FCZ3RRVm9BSEFBZUFDQUFRQ0lBUUNRQVFHWUFRR2dBUUdvQVFHd0FRQzVBWFdyRFd5YW1ia193UUYxcXcxc21wbTVQOGtCQUFBQUFBQUE4RF9aQVFBCQ50UEFfNEFHRTZZMEQ5UUhOek13OW1BSUFvQUlCdFFJBSQAdg0I8FV3QUlBeUFJQTBBSUEyQUlBNEFJQTZBSUEtQUlBZ0FNQm1BTUJ1Z01KUVUxVE1UbzFPREUzNEFPOExZQUV0ZGVZQjRnRXVQV3NCNUFFQUpnRUFjRUVBQQVjFEFBQURKQgEHDQEYMkFRQThRUQ0OKEFBQUlnRnVTMnBCERMUUEFfc1FVARoJARhNRUZtcG1aAQIMdVRfSi4oAAAwLigACE5rRgkxyEFBOERfZ0JaQk84QVdUc2U4SC1BV2RnZG9DZ2dZRFZWTkVpQVlBa0FZQm1BWUFvUWFhbQVeMG01UDZnR0JMSUdKQWsRSwhBQUIdywRCaxkYAEMdGERMZ0dLQS4umgKZASFNQmJ6amc6BQI0T252bHdFZ0JDZ0FNWnEJb1hia19PZ2xCVFZNeE9qVTRNVGRBdkMxShFiDDhEOVIRDAxBQUJaHQwAaB0MAHAdDAB4HQwMNEFJazV48KQ4RDgu2AIA4AKjh0KAAwCIAwGQAwCYAxegAwGqAwDAA-CoAcgDANgDAOADAOgDAfgDAIAEAJIEBi91dC92M5gEAKIEDDE0MS45NC4xNy4zMqgEALIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNBTVMxOjU4MTfaBAIIAeAEAfAEvq62mwGIBQGYBQCgBf___________wHABQDJBQBl-RTwP9IFCQkFC3QAAADYBQHgBQHwBQH6BQQIABAAkAYBmAYAuAYAwQYBHzAAAPA_0AbGK9oGFgoQCREZAVwQABgA4AYM8gYCCACABwGIBwCgB0G6Bw8BSAgYACABtCy4CEAAyAe77APSBw0VdAE4CNoHBgknROAHAOoHAggA8Af9iwSKCAIQAA..&s=c9833b255d743caeeba6634805a3529d73be1c95",
                        ),
                        clickTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/clk/518598189;326617531;x?http://intermarche.com/boutique/3919",
                            "https://ams1-ib.adnxs.com/click?mpmZmZmZuT-amZmZmZm5PwAAAAAAAOA_mpmZmZmZuT-amZmZmZm5P-_CMARCQ6tr5cB4tZ7-BmxAG_FhAAAAAF9GawEQIQAAECEAAAIAAAA-l20T6fclAAAAAABVU0QAVVNEAAEAAQAYKwAAAAABAQQCAAAAALYAEyX4hgAAAAA./bcr=AAAAAAAA8D8=/cnd=%21MBbzjgj34boYEL6utpsBGOnvlwEgBCgAMZqZmZmZmbk_OglBTVMxOjU4MTdAvC1JAAAAAAAA8D9RAAAAAAAAAABZAAAAAAAAAABhAAAAAAAAAABpAAAAAAAAAABxAAAAAAAAAAB4AIkBAAAAAAAA8D8./cca=ODQ2NCNBTVMxOjU4MTc=/bn=63035/",

                        ),
                        bannerImageUrl =
                        "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/19/31070177/141fc119-b851-4d4d-9c17-b9fef5db5b0c.jpg",
                        brandImageUrl = null,
                        auctionId = "auction_id",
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
                    readStringContentFile("retail_media_diptyque_null_click_tracker.json"),
                )
        }
        repositoryImp
            .fetchAds(
                requests = listOf(
                    RetailMediaRequest(
                        searchKeyword = "soda",
                        placementID = 1,
                    ),
                ),
            ).test()
            .assertOf {
                it.assertValue { retailMediaAdOp ->
                    retailMediaAdOp.get(0) == RetailMediaAd(
                        borderColor = "#000000",
                        productsRetailMedia = listOf(
                            ProductRetailMedia(
                                productIds = listOf(
                                    "5449000283870",
                                    "5449000138514",
                                    "5000112611878",
                                    "5449000137517",
                                    "5449000242136",
                                ),
                                callToAction = null,
                            ),
                        ),
                        template = TemplateRetailMediaFormat.DIPTIQUEV1,
                        callToAction = CallToActionRetailMedia(
                            text = "CTA NAME REDIRECT",
                            shopId = "3919",
                            redirectionUrl = "monintermarche://intermarche.com/boutique/3919",
                            textHoverColor = "#ffffff",
                            backgroundColor = "#f5a623",
                            textColor = "#ffffff",
                            backgroundHoverColor = "#d0021b",
                        ),
                        impressionTrackers = listOf(
                            "https://ad.doubleclick.net/ddm/jump/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];gdpr=0;gdpr_consent=?https://ad.doubleclick.net/ddm/ad/N1369241.2283103INTERMARCHE_DRIV/B27127967.326617531;sz=1x1;ord=[timestamp];dc_lat=;dc_rdid=;tag_for_child_directed_treatment=;tfua=;gdpr=0;gdpr_consent=?",
                            "https://ams1-ib.adnxs.com/it?an_audit=0&e=wqT_3QLzCcDzBAAAAwDWAAUBCMC2xI8GEO-Fw6Gg6NDVaxjlgeOr69O_g2wqNgmamZmZmZm5PxGaAQgQmbk_GQAFAQjgPyERGwApEQkAMQUauADgPzDfjK0LOJBCQJBCSAJQvq62mwFY6e-XAWAAaJjWbHi77AOAAQGKAQNVU0SSBQbwT5gBAaABAagBAbABALgBAcABBMgBAtABANgBAOABAPABAIoCWXVmKCdhJywgNTY2OTAyMSwgMTY0MzE5MTEwNCk7dWYoJ2knLCA2NTE3ODkyRh0AMHInLCAzMjU5NDkyNDY2HwDwi5ICgQQhNG1BME93ajM0Ym9ZRUw2dXRwc0JHQUFnNmUtWEFUQUFPQUJBQkVpUVFsRGZqSzBMV0FCZ3RRVm9BSEFBZUFDQUFRQ0lBUUNRQVFHWUFRR2dBUUdvQVFHd0FRQzVBWFdyRFd5YW1ia193UUYxcXcxc21wbTVQOGtCQUFBQUFBQUE4RF9aQVFBCQ50UEFfNEFHRTZZMEQ5UUhOek13OW1BSUFvQUlCdFFJBSQAdg0I8FV3QUlBeUFJQTBBSUEyQUlBNEFJQTZBSUEtQUlBZ0FNQm1BTUJ1Z01KUVUxVE1UbzFPREUzNEFPOExZQUV0ZGVZQjRnRXVQV3NCNUFFQUpnRUFjRUVBQQVjFEFBQURKQgEHDQEYMkFRQThRUQ0OKEFBQUlnRnVTMnBCERMUUEFfc1FVARoJARhNRUZtcG1aAQIMdVRfSi4oAAAwLigACE5rRgkxyEFBOERfZ0JaQk84QVdUc2U4SC1BV2RnZG9DZ2dZRFZWTkVpQVlBa0FZQm1BWUFvUWFhbQVeMG01UDZnR0JMSUdKQWsRSwhBQUIdywRCaxkYAEMdGERMZ0dLQS4umgKZASFNQmJ6amc6BQI0T252bHdFZ0JDZ0FNWnEJb1hia19PZ2xCVFZNeE9qVTRNVGRBdkMxShFiDDhEOVIRDAxBQUJaHQwAaB0MAHAdDAB4HQwMNEFJazV48KQ4RDgu2AIA4AKjh0KAAwCIAwGQAwCYAxegAwGqAwDAA-CoAcgDANgDAOADAOgDAfgDAIAEAJIEBi91dC92M5gEAKIEDDE0MS45NC4xNy4zMqgEALIEDggAEAEYACAAKAAwADgCuAQAwAQAyAQA0gQOODQ2NCNBTVMxOjU4MTfaBAIIAeAEAfAEvq62mwGIBQGYBQCgBf___________wHABQDJBQBl-RTwP9IFCQkFC3QAAADYBQHgBQHwBQH6BQQIABAAkAYBmAYAuAYAwQYBHzAAAPA_0AbGK9oGFgoQCREZAVwQABgA4AYM8gYCCACABwGIBwCgB0G6Bw8BSAgYACABtCy4CEAAyAe77APSBw0VdAE4CNoHBgknROAHAOoHAggA8Af9iwSKCAIQAA..&s=c9833b255d743caeeba6634805a3529d73be1c95",
                        ),
                        clickTrackers = null,
                        bannerImageUrl =
                        "https://crcdn01.adnxs-simple.com/creative/p/8464/2022/1/19/31070177/141fc119-b851-4d4d-9c17-b9fef5db5b0c.jpg",
                        brandImageUrl = null,
                        auctionId = "auction_id",
                    )
                }
            }
    }

    @Test
    fun should_parse_2_format() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200)
                .setBody(
                    readStringContentFile("retail_media_2_format.json"),
                )
        }
        repositoryImp.fetchAds(
            listOf(
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 1,
                ),
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 2,
                ),
            ),
        ).test()
            .assertValue {
                it.size == 2 &&
                    (it[0] as? RetailMediaAd)?.template == TemplateRetailMediaFormat.DIPTIQUEV1 &&
                    (it[1] as? RetailMediaAd)?.template == TemplateRetailMediaFormat.DISPLAY
            }
    }

    @Test
    fun should_drop_mal_formed_json() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200)
                .setBody(
                    readStringContentFile("retail_media_mis_formatted_json.json"),
                )
        }
        repositoryImp.fetchAds(
            listOf(
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 1,
                ),
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 2,
                ),
            ),
        ).test()
            .assertValue {
                it.size == 1 && (it[0] as? RetailMediaAd)?.template == TemplateRetailMediaFormat.DIPTIQUEV1
            }
    }

    @Test
    fun should_return_empty_list_when_retail_media_api_return_error() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(400)
                .setBody(
                    "Bad request",
                )
        }
        repositoryImp.fetchAds(
            listOf(
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 1,
                ),
                RetailMediaRequest(
                    searchKeyword = "soda",
                    placementID = 2,
                ),
            ),
        ).test()
            .assertNoErrors()
            .assertValue { it.isEmpty() }
    }
}
