package com.intermarche.moninter.network

import com.intermarche.moninter.data.store.LatLon
import com.intermarche.moninter.data.store.LatLonBounds
import com.intermarche.moninter.data.store.NetworkStoreRepository
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.data.store.StoreRepository.Query
import com.intermarche.moninter.utils.MockServer
import io.reactivex.observers.TestObserver
import okhttp3.mockwebserver.MockResponse
import org.junit.After
import org.junit.Before
import org.junit.Test

class NetworkStoreRepositoryTest {
    private lateinit var mockServer: MockServer
    private lateinit var httpApiFactory: HttpApiFactory
    private lateinit var networkStoreRepository: NetworkStoreRepository

    @Before()
    fun before() {
        mockServer = MockServer().apply { start() }
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        networkStoreRepository = NetworkStoreRepository(httpApiFactory.createHttpAPi())
    }

    @Test
    fun should_not_throw_exception_when_receiving_null_body() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(204)
        }
        val observer = TestObserver<List<Store>>()
        networkStoreRepository.searchStores(Query(LatLon(2.23, 45.54), 20,
                                                  LatLonBounds.create(LatLon(2.23, 45.54), 1000))).subscribe(observer)
        observer.assertNoErrors()
    }

    @Test
    fun should_complete_when_request_successful() {
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody("""{
                                  "latitude": 48.82,
                                  "longitude": 2.27,
                                  "zone": {
                                    "nw": {
                                      "longitude": 2.24,
                                      "latitude": 48.86
                                    },
                                    "se": {
                                      "longitude": 2.3,
                                      "latitude": 48.78
                                    }
                                  },
                                  "nombreResult": 10,
                                  "resultats": [
                                    {
                                      "codePdv": "03102",
                                      "tradeNameId": "IM",
                                      "tradeNameLabel": "INTERMARCHE",
                                      "modelId": "EX",
                                      "modelLabel": "EXPRESS",
                                      "address": {
                                        "address": "100 BOULEVARD GALLIÉNI",
                                        "postCode": "92130",
                                        "longitude": 2.26789,
                                        "latitude": 48.82374,
                                        "townLabel": "ISSY-LES-MOULINEAUX"
                                      },
                                      "services": [
                                        {
                                          "serviceCode": "bou",
                                          "serviceName": "Boucherie"
                                        },
                                        {
                                          "serviceCode": "dis",
                                          "serviceName": "Distributeur de billets"
                                        },
                                        {
                                          "serviceCode": "fid",
                                          "serviceName": "Carte de fidélité"
                                        },
                                        {
                                          "serviceCode": "phk",
                                          "serviceName": "Photocopies"
                                        },
                                        {
                                          "serviceCode": "pil",
                                          "serviceName": "Collecte piles usagées"
                                        },
                                        {
                                          "serviceCode": "poi",
                                          "serviceName": "Poissonnerie"
                                        }
                                      ],
                                      "serviceEcom": [
                                        "LAD"
                                      ],
                                      "openingHours": [
                                        {
                                          "day": "MONDAY",
                                          "creneaux": [
                                            {
                                              "from": "09:00",
                                              "to": "21:00"
                                            }
                                          ]
                                        },
                                        {
                                          "day": "TUESDAY",
                                          "creneaux": [
                                            {
                                              "from": "09:00",
                                              "to": "21:00"
                                            }
                                          ]
                                        },
                                        {
                                          "day": "WEDNESDAY",
                                          "creneaux": [
                                            {
                                              "from": "09:00",
                                              "to": "21:00"
                                            }
                                          ]
                                        },
                                        {
                                          "day": "THURSDAY",
                                          "creneaux": [
                                            {
                                              "from": "09:00",
                                              "to": "21:00"
                                            }
                                          ]
                                        },
                                        {
                                          "day": "FRIDAY",
                                          "creneaux": [
                                            {
                                              "from": "09:00",
                                              "to": "21:00"
                                            }
                                          ]
                                        },
                                        {
                                          "day": "SATURDAY",
                                          "creneaux": [
                                            {
                                              "from": "09:00",
                                              "to": "21:00"
                                            }
                                          ]
                                        },
                                        {
                                          "day": "SUNDAY",
                                          "creneaux": [
                                            {
                                              "from": "09:00",
                                              "to": "12:00"
                                            }
                                          ]
                                        }
                                      ],
                                      "distance": 443,
                                      "contact": {
                                        "telephone": "0141330780",
                                        "mail": "PDV03102@MOUSQUETAIRES.COM",
                                        "fax": "0141330779"
                                      },
                                      "description": ""
                                    }
                                  ]
                                }""")
        }
        val observer = TestObserver<List<Store>>()
        networkStoreRepository.searchStores(Query(LatLon(2.23, 45.54), 20,
                                                  LatLonBounds.create(LatLon(2.23, 45.54), 1000))).subscribe(observer)
        observer.assertNoErrors()
    }

    @After
    fun after() {
        httpApiFactory.clearCache()
        mockServer.stop()
    }
}