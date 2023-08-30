package com.intermarche.moninter.core.analytics

import android.app.Application
import android.os.Build
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.testing.TestLifecycleOwner
import com.google.common.truth.Truth
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.datalayer.FetchDataLayerUseCase
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.some
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.threeten.bp.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [Build.VERSION_CODES.P])
class TagContextTest {
    @OptIn(ExperimentalCoroutinesApi::class)
    val testDispatcher = UnconfinedTestDispatcher()

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    val store = Store(
        id = "storeId",
        storeCode = "storeCode",
        tradeNameLabel = "tradeNameLabel",
        modelLabel = "modelLabel",
        contact = null,
        address = Store.Address(
            address = "address",
            latLon = LatLon(0.0, 0.0),
            townLabel = "townLabel",
            postCode = "12345",
        ),
        services = emptyList(),
        eCommerceServices = emptyList(),
        openingDays = emptyList(),
        distance = null,
        exceptionalDates = emptyList(),
    )
    val partAccount = Account(
        isPro = false,
        email = "part@part.fr",
        password = "password",
        gender = Account.Gender(1, "Unknown"),
        address = null,
        birthDate = LocalDate.of(2000, 1, 1),
        cellPhone = null,
        corporation = null,
        firstName = "FirstName",
        lastName = "LastName",
        isLoyaltyPending = false,
        loyaltyCard = null,
        optins = null,
        phone = "0100000000",
        storeId = "StoreId",
        optOuts = Account.OptOuts(),
        nif = null,
    )

    lateinit var tagContext: TagContext

    @Mock
    lateinit var onlinePreferences: OnlinePreferences

    @Mock
    lateinit var userStoresManager: UserStoresManager

    @Mock
    lateinit var fetchDataLayerUseCase: FetchDataLayerUseCase

    val storeStatus: BehaviorSubject<StoreStatus> = BehaviorSubject.create()
    val accountId = MutableStateFlow<String?>(null)
    val testLifecycle: TestLifecycleOwner = TestLifecycleOwner(Lifecycle.State.CREATED)

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        ItmSchedulers.initForTests()
        val productCategoryRepository: ProductCategoryRepository = mock()
        given(productCategoryRepository.observeCategories())
            .willReturn(Observable.just(emptyList()))
        given(onlinePreferences.observeLoyaltyStore())
            .willReturn(Observable.just(StorePresent(store)))
        given(onlinePreferences.observeAccount())
            .willReturn(Observable.just(some(partAccount)))
        given(userStoresManager.observeStoreStatus()).willReturn(storeStatus)
        given(onlinePreferences.observeAccountId()).willReturn(accountId)
        tagContext =
            TagContext(
                productCategoryRepository,
                mock(),
                onlinePreferences,
                mock(),
                userStoresManager,
                fetchDataLayerUseCase,
                testDispatcher,
                testLifecycle,
            )
    }

    @Test
    fun updatePageName() {
        // given
        val pageName = "questions_frequentes_%thematique_name%"

        // when
        tagContext.updateFaqEntry("Mon score init")

        tagContext.updatePageName(pageName)

        // then
        Truth.assertThat(tagContext.screensVariables[PAGE_NAME_KEY])
            .isEqualTo("questions_frequentes_mon_score_init")
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun should_fetch_datalyer_when_changing_store() {
        runTest {
            testLifecycle.currentState = Lifecycle.State.RESUMED
            storeStatus.onNext(StorePresent(store))
            verify(fetchDataLayerUseCase, once()).execute(eq(store), eq(null), eq(null))
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun should_fetch_datalyer_when_changing_account() {
        runTest {
            testLifecycle.currentState = Lifecycle.State.RESUMED
            given(onlinePreferences.getAccount()).willReturn(partAccount)
            accountId.update {
                "test"
            }
            storeStatus.onNext(StorePresent(store))
            verify(fetchDataLayerUseCase, once()).execute(eq(store), eq("test"), eq(partAccount))
        }
    }
}
