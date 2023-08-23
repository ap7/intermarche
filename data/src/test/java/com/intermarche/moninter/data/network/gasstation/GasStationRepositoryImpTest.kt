package com.intermarche.moninter.data.network.gasstation

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.data.network.HttpApiFactory
import com.intermarche.moninter.data.utils.MockServer
import com.intermarche.moninter.domain.gasstation.GasPrice
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.E10
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.GAZOLE
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP95
import com.intermarche.moninter.domain.gasstation.GasPrice.Type.SP98
import com.intermarche.moninter.domain.gasstation.GasPricesForStation
import com.intermarche.moninter.domain.gasstation.GasStationRepository
import com.intermarche.moninter.utils.any
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.BDDMockito.given
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.Instant
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class GasStationRepositoryImpTest {
    @Rule
    @JvmField
    val mockServer = MockServer()
    private val backgroundDisptacher = UnconfinedTestDispatcher()

    private lateinit var gasStationApi: GasStationApi
    private lateinit var httpApiFactory: HttpApiFactory

    @Mock
    lateinit var cache: Cache<GasPricesForStation>

    lateinit var repository: GasStationRepository

    @Before
    fun after() {
        httpApiFactory = HttpApiFactory(mockServer.baseUrl)
        gasStationApi = HttpApiFactory(mockServer.baseUrl).createHttpAPi()

        repository = GasStationRepositoryImp(gasStationApi, cache)
    }

    @Test
    fun should_parse_prices() = runTest(backgroundDisptacher) {
        // Given
        val storeId = "08139"
        mockServer.setDispatcher {
            MockResponse().setResponseCode(200).setBody(
                """{
                    "storeId": "08139",
                    "lastPriceUpdateDate": "2020-09-05",
                    "gasPrices": [{
                        "gasId": 1,
                        "gasName": "E10",
                        "updateDate": "2020-09-05",
                        "price": 1.275,
                        "fuelDisplayPosition": 1
                    }, {
                        "gasId": 6,
                        "gasName": "SP98",
                        "updateDate": "2020-09-05",
                        "price": 1.349,
                        "fuelDisplayPosition": 2
                    }, {
                        "gasId": 5,
                        "gasName": "SP95",
                        "updateDate": "2020-09-05",
                        "price": 1.329,
                        "fuelDisplayPosition": 3
                    }, {
                        "gasId": 3,
                        "gasName": "Gazole",
                        "updateDate": "2020-09-05",
                        "price": 1.179,
                        "fuelDisplayPosition": 4
                    }]
                }""",
            )
        }
        given(cache.get(any())).willReturn(null)

        // When
        val res = repository.getPrices(storeId = storeId).getOrNull()

        // Then
        Assert.assertEquals(gasPrices, res)
    }

    @Test
    fun should_use_cache() = runTest(backgroundDisptacher) {
        // Given
        val storeId = "08139"
        given(cache.get("GAS_PRICES_KEY_08139")).willReturn(gasPrices)

        // When
        val res = repository.getPrices(storeId).getOrNull()

        // Then
        Assert.assertEquals(gasPrices, res)
    }

    private val cal = Calendar.getInstance()

    init {
        cal.set(Calendar.YEAR, 2020)
        cal.set(Calendar.MONTH, 8)
        cal.set(Calendar.DAY_OF_MONTH, 5)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
    }

    private val date = Instant.ofEpochMilli(cal.time.time)

    private val gasPrices = GasPricesForStation(
        date,
        listOf(
            GasPrice(
                type = E10,
                name = "E10",
                price = 1.275,
                updateDate = date,
            ),
            GasPrice(
                type = SP98,
                name = "SP98",
                price = 1.349,
                updateDate = date,
            ),
            GasPrice(
                type = SP95,
                name = "SP95",
                price = 1.329,
                updateDate = date,
            ),
            GasPrice(
                type = GAZOLE,
                name = "Gazole",
                price = 1.179,
                updateDate = date,
            ),
        ),
    )
}
