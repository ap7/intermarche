package com.intermarche.moninter.system

import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import com.google.common.truth.Truth
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.prospectus.ProspectusSummary
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.tools.consent.ConsentManager
import com.intermarche.moninter.tools.consent.Vendors
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.CallbackActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.games.GameHubEntry
import com.intermarche.moninter.ui.account.games.GamesHubActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.management.OrdersRedirectionType
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.account.ordersList.v2.OrdersHistoryActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.prospectus.prosprectusList.ProspectusListActivity
import com.intermarche.moninter.ui.prospectus.view.FlutterProspectusActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.details.legacy.StoreDetailActivityLegacy
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivity
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.checkIsUrl
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.willReturn
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Suppress("LargeClass")
@OptIn(ExperimentalCoroutinesApi::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
@RunWith(RobolectricTestRunner::class)
class UriToIntentMapperTest {

    @Mock
    private lateinit var userStoreManager: UserStoresManager

    @Mock
    private lateinit var prospectusProviderUseCase: ProspectusProviderUseCase

    @Mock
    private lateinit var getProductDetailsInteractor: GetProductDetailsInteractor

    @Mock
    private lateinit var activity: BaseActivity

    @Mock
    private lateinit var userSession: UserSession

    @Mock
    private lateinit var syncer: ShoppingCartSyncer

    @Mock
    private lateinit var productCateRepository: ProductCategoryRepository

    @Mock
    private lateinit var favouriteListsRepository: FavouriteListsRepository

    @Mock
    private lateinit var userProfile: UserProfile

    @Mock
    private lateinit var mockPreferences: SharedPreferences

    private val store = Data().domain.store

    private lateinit var intentMapper: UriToIntentMapper

    private val homeLink = "${BuildConfig.APP_SCHEME}://intermarche.com/accueil"
    private val cartLink = "${BuildConfig.APP_SCHEME}://intermarche.com/panier"
    private val loyaltyLink = "${BuildConfig.APP_SCHEME}://intermarche.com/fidelite"
    private val challengesLink = "${BuildConfig.APP_SCHEME}://intermarche.com/challenges"
    private val eVouchersLink = "${BuildConfig.APP_SCHEME}://intermarche.com/ecoupons"
    private val gamesHubLink = "${BuildConfig.APP_SCHEME}://intermarche.com/mygames"
    private val fidGamesLink = "${BuildConfig.APP_SCHEME}://intermarche.com/fidgames"
    private val ordersLink = "${BuildConfig.APP_SCHEME}://intermarche.com/commandes"
    private val receiptsLink = "${BuildConfig.APP_SCHEME}://intermarche.com/receipts"
    private val favouriteLink = "${BuildConfig.APP_SCHEME}://intermarche.com/mesproduits"
    private val accountLink = "${BuildConfig.APP_SCHEME}://intermarche.com/moncompte"
    private val storeLocatorLink = "${BuildConfig.APP_SCHEME}://intermarche.com/magasins"
    private val storeDetailLink = "${BuildConfig.APP_SCHEME}://intermarche.com/monmagasin"
    private val filteredSearchLink =
        "${BuildConfig.APP_SCHEME}://intermarche.com/recherche/pomme/2465-5935"
    private val searchLink = "${BuildConfig.APP_SCHEME}://intermarche.com/recherche/pomme"
    private val shopLink = "${BuildConfig.APP_SCHEME}://intermarche.com/boutique/222"
    private val prospectusLink = "${BuildConfig.APP_SCHEME}://intermarche.com/prospectus/3605"
    private val prospectusHubLink = "${BuildConfig.APP_SCHEME}://intermarche.com/prospectus"
    private val unkownPathLink = "${BuildConfig.APP_SCHEME}://intermarche.com/unknownPath"
    private val helpPathLink = "${BuildConfig.APP_SCHEME}://intermarche.com/aide"
    private val faqPathLink = "${BuildConfig.APP_SCHEME}://intermarche.com/aide/faq"
    private val faqInnitPathLink = "${BuildConfig.APP_SCHEME}://intermarche.com/aide/faq/innit"
    private val smartConsoRecapPathLink =
        "${BuildConfig.APP_SCHEME}://intermarche.com/preferencesSes"

    @Mock
    lateinit var consentManager: ConsentManager
    private val feedbackCallbackWebLink = "https://${BuildConfig.DOMAIN_NAME}/feedback"

    @OptIn(ExperimentalCoroutinesApi::class)
    val testDispatcher = UnconfinedTestDispatcher()

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPreferences)
        FeatureFlippingLocal.isTesting = true
        given(
            mockPreferences.getBoolean(
                eq(FeatureFlippingConfig.getGlobalSmartConsoId()),
                any(),
            ),
        ).willReturn { true }
        given(consentManager.checkVendor(Vendors.ADJUST)).willReturn(true)
        intentMapper = UriToIntentMapper(
            activity,
            userStoreManager,
            prospectusProviderUseCase,
            userSession,
            getProductDetailsInteractor,
            syncer,
            productCateRepository,
            favouriteListsRepository,
            userProfile,
            mock(),
            consentManager = consentManager,
            testDispatcher,
            mock(),
        )
    }

    @Test
    fun should_dispatch_to_smart_conso_recap() {
        runTest {
            // given
            given(mockPreferences.getBoolean("smartconso_qestionnaire", false)).willAnswer { true }
            given(userSession.isSignedIn()).willAnswer { true }
            // assert
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(smartConsoRecapPathLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(SmartConsoPrefencesRecapActivity::class.java.canonicalName)
        }
    }

    @Test
    fun shoudld_dispatch_to_HELP_CENTER() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { true }
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGlobalHelpCenterId()),
                    any(),
                ),
            ).willReturn { true }
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(helpPathLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(AccountHelpActivity::class.java.canonicalName)
        }
    }

    @Test
    fun shoudld_dispatch_to_FAQ() {
        runTest {
            // given
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGlobalHelpCenterId()),
                    any(),
                ),
            ).willReturn { true }
            given(userSession.isSignedIn()).willAnswer { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(faqPathLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(AccountFAQActivity::class.java.canonicalName)
        }
    }

    @Test
    fun shoudld_dispatch_to_FAQ_INNIT() {
        runTest {
            // given
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGlobalHelpCenterId()),
                    any(),
                ),
            ).willReturn { true }
            given(userSession.isSignedIn()).willAnswer { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(faqInnitPathLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(AccountFAQActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_home() {
        runTest {
            // given
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(homeLink)).getOrNull()!!.component!!.className,
            ).isEqualTo(HomeActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_cart() {
        runTest {
            // given
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(cartLink)).getOrNull()!!.component!!.className,
            ).isEqualTo(ShoppingCartActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_loyalty() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(loyaltyLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(AccountAdvantagesActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_loyalty_from_account_redirection() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { false }

            val exception = intentMapper.dispatchData(Uri.parse(loyaltyLink)).exceptionOrNull()!!
            Truth.assertThat(exception).isInstanceOf(UserNoAuthenticated::class.java)
            Truth.assertThat((exception as UserNoAuthenticated).intent.component!!.className)
                .isEqualTo(AccountAdvantagesActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_challenges_hub() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { true }
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGameHubId()),
                    any(),
                ),
            ).willReturn { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(challengesLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(GamesHubActivity::class.java.canonicalName)
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(challengesLink))
                    .getOrNull()!!
                    .getSerializableExtra(GamesHubActivity.KEY_GAMES_REDIRECTION)!!,
            ).isInstanceOf(GameHubEntry.CHALLENGES::class.java)
        }
    }

    @Test
    fun should_dispatch_link_to_evouchers_advantages() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { true }
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getEvouchersId()),
                    any(),
                ),
            ).willReturn { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(eVouchersLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(AccountAdvantagesActivity::class.java.canonicalName)
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(eVouchersLink))
                    .getOrNull()!!
                    .getSerializableExtra(AccountAdvantagesActivity.EVOUCHERS_REDIRECTION_KEY)!!,
            ).isEqualTo(true)
        }
    }

    @Test
    fun should_dispatch_link_to_challenges_from_account_redirection() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { false }
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGameHubId()),
                    any(),
                ),
            ).willReturn { true }

            val exception = intentMapper.dispatchData(Uri.parse(challengesLink)).exceptionOrNull()!!
            Truth.assertThat(exception).isInstanceOf(UserNoAuthenticated::class.java)
            Truth.assertThat((exception as UserNoAuthenticated).intent.component!!.className)
                .isEqualTo(GamesHubActivity::class.java.canonicalName)
            Truth.assertThat((exception).intent.getSerializableExtra(GamesHubActivity.KEY_GAMES_REDIRECTION)!!)
                .isEqualTo(GameHubEntry.CHALLENGES)
        }
    }

    @Test
    fun should_dispatch_link_to_challenges_advantages_from_account_redirection() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { false }
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getEvouchersId()),
                    any(),
                ),
            ).willReturn { true }

            val exception = intentMapper.dispatchData(Uri.parse(eVouchersLink)).exceptionOrNull()!!
            Truth.assertThat(exception).isInstanceOf(UserNoAuthenticated::class.java)
            Truth.assertThat((exception as UserNoAuthenticated).intent.component!!.className)
                .isEqualTo(AccountAdvantagesActivity::class.java.canonicalName)
            Truth.assertThat(
                (exception).intent.getBooleanExtra(
                    AccountAdvantagesActivity.EVOUCHERS_REDIRECTION_KEY,
                    false,
                ),
            ).isEqualTo(true)
        }
    }

    @Test
    fun should_dispatch_link_to_games_hub() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { true }
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGameHubId()),
                    any(),
                ),
            ).willReturn { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(gamesHubLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(GamesHubActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_games_hub_from_account_redirection() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { false }
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGameHubId()),
                    any(),
                ),
            ).willReturn { true }

            val exception = intentMapper.dispatchData(Uri.parse(gamesHubLink)).exceptionOrNull()!!
            Truth.assertThat(exception).isInstanceOf(UserNoAuthenticated::class.java)
            Truth.assertThat((exception as UserNoAuthenticated).intent.component!!.className)
                .isEqualTo(GamesHubActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_fid_games() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { true }
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGameHubId()),
                    any(),
                ),
            ).willReturn { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(fidGamesLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(GamesHubActivity::class.java.canonicalName)
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(challengesLink))
                    .getOrNull()!!
                    .getSerializableExtra(GamesHubActivity.KEY_GAMES_REDIRECTION)!!,
            ).isInstanceOf(GameHubEntry.BIG_GAMES::class.java)
        }
    }

    @Test
    fun should_dispatch_link_to_fid_games_from_account_redirection() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { false }
            given(
                mockPreferences.getBoolean(
                    eq(FeatureFlippingConfig.getGameHubId()),
                    any(),
                ),
            ).willReturn { true }

            val exception = intentMapper.dispatchData(Uri.parse(fidGamesLink)).exceptionOrNull()!!
            Truth.assertThat(exception).isInstanceOf(UserNoAuthenticated::class.java)
            Truth.assertThat((exception as UserNoAuthenticated).intent.component!!.className)
                .isEqualTo(GamesHubActivity::class.java.canonicalName)
            Truth.assertThat((exception).intent.getSerializableExtra(GamesHubActivity.KEY_GAMES_REDIRECTION)!!)
                .isEqualTo(GameHubEntry.BIG_GAMES)
        }
    }

    @Test
    fun should_dispatch_link_to_orders() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(ordersLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(OrdersHistoryActivity::class.java.canonicalName)
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(ordersLink))
                    .getOrNull()!!
                    .getStringExtra(OrdersHistoryActivity.REDIRECTION_PAGE)!!,
            ).isEqualTo(OrdersRedirectionType.ORDERS.name)
        }
    }

    @Test
    fun should_dispatch_link_to_orders_from_account_redirection() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { false }

            val exception = intentMapper.dispatchData(Uri.parse(ordersLink)).exceptionOrNull()!!
            Truth.assertThat(exception).isInstanceOf(UserNoAuthenticated::class.java)
            Truth.assertThat((exception as UserNoAuthenticated).intent.component!!.className)
                .isEqualTo(OrdersHistoryActivity::class.java.canonicalName)
            Truth.assertThat((exception).intent.getSerializableExtra(OrdersHistoryActivity.REDIRECTION_PAGE)!!)
                .isEqualTo(OrdersRedirectionType.ORDERS.name)
        }
    }

    @Test
    fun should_dispatch_link_to_receipts() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(receiptsLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(OrdersHistoryActivity::class.java.canonicalName)
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(receiptsLink))
                    .getOrNull()!!
                    .getStringExtra(OrdersHistoryActivity.REDIRECTION_PAGE)!!,
            ).isEqualTo(OrdersRedirectionType.RECEIPTS.name)
        }
    }

    @Test
    fun should_dispatch_link_to_receipts_from_account_redirection() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { false }

            val exception = intentMapper.dispatchData(Uri.parse(receiptsLink)).exceptionOrNull()!!
            Truth.assertThat(exception).isInstanceOf(UserNoAuthenticated::class.java)
            Truth.assertThat((exception as UserNoAuthenticated).intent.component!!.className)
                .isEqualTo(OrdersHistoryActivity::class.java.canonicalName)
            Truth.assertThat((exception).intent.getSerializableExtra(OrdersHistoryActivity.REDIRECTION_PAGE)!!)
                .isEqualTo(OrdersRedirectionType.RECEIPTS.name)
        }
    }

    @Test
    fun should_dispatch_link_to_Favourite_activity() {
        runTest {
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(favouriteLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(FavouriteActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_account() {
        runTest {
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(accountLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(AccountActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_store() {
        runTest {
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(storeLocatorLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(StoreLocatorActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_filtered_search() {
        runTest {
            val expectedOptions = SearchActivity.DeepLinkOptions(
                "pomme",
                listOf(2465, 5935),
                isProductNotFound = false,
            )
            val result = intentMapper.dispatchData(Uri.parse(filteredSearchLink)).getOrNull()!!
            Truth.assertThat(result.component!!.className)
                .isEqualTo(SearchActivity::class.java.canonicalName)
            Truth.assertThat(
                result.extras?.getParcelable<SearchActivity.DeepLinkOptions>(
                    "PARAM_SEARCH_DEEP_LINK_OPTIONS",
                ),
            ).isEqualTo(expectedOptions)
        }
    }

    @Test
    fun should_dispatch_link_to_search() {
        runTest {
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(searchLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(SearchActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_dispatch_link_to_store_detail_when_available() {
        runTest {
            given(userStoreManager.getStoreOrError()).willReturn(
                Single.just(
                    store,
                ),
            )
            val result = intentMapper.dispatchData(Uri.parse(storeDetailLink)).getOrNull()!!

            Truth.assertThat(
                result.component!!.className,
            ).isEqualTo(StoreDetailActivityLegacy::class.java.canonicalName)
            Truth.assertThat(result.getParcelableExtra<Store>("EXTRA_STORE"))
                .isEqualTo(store)
            Truth.assertThat(result.getSerializableExtra("storeType"))
                .isEqualTo(StoreType.DRIVE.value)
        }
    }

    @Test
    fun should_get_exception_when_dispatching_link_and_detail_not_available() {
        runTest {
            given(userStoreManager.getStoreOrError()).willReturn(
                Single.error(
                    StoreStatusException(UserShouldChoose),
                ),
            )
            val result = intentMapper.dispatchData(Uri.parse(storeDetailLink))

            Truth.assertThat(
                result.exceptionOrNull(),
            ).isNotNull()
        }
    }

    @Test
    fun should_dispatch_link_to_shop() {
        runTest {
            val result = intentMapper.dispatchData(Uri.parse(shopLink))
                .getOrNull()
            Truth.assertThat(
                result!!.component!!.className,
            ).isEqualTo(ShopActivity::class.java.canonicalName)

            Truth.assertThat(
                result!!.getStringExtra("x-shop_id"),
            ).isEqualTo("222")
        }
    }

    @Test
    fun should_get_exception_when_unknown_uri() {
        runTest {
            val result = intentMapper.dispatchData(Uri.parse(unkownPathLink))

            Truth.assertThat(
                result.getOrNull(),
            ).isNull()
            Truth.assertThat(result.exceptionOrNull()).isNotNull()
        }
    }

    @Test
    fun should_dispatch_feedback_web_link_to_callback() {
        runTest {
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(feedbackCallbackWebLink))
                    .getOrNull()!!.component!!.className,
            ).isEqualTo(CallbackActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_map_intent_to_prospectus() {
        runTest {
            // given
            val prospectus = ProspectusSummary(
                name = "Les 4 semaines les moins chères de France",
                thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
                validityStartDate = mock(),
                validityEndDate = mock(),
                catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                catalogId = 3605,
                campaignDesignation = "050727062023-PfTm5nRF",
            )
            given(userStoreManager.getStoreOrError()).willReturn(
                Single.just(store),
            )
            given(prospectusProviderUseCase.getProspectusSummaryList(any(), any())).willReturn(
                eq(Result.success(listOf(prospectus))),
            )
            // when
            val result = intentMapper.dispatchData(Uri.parse(prospectusLink)).getOrThrow()
            // then
            Truth.assertThat(result.component?.className)
                .isEqualTo(FlutterProspectusActivity::class.java.canonicalName)
            Truth.assertThat(result.extras!!.getLong("PROSPECTUS_ID")).isEqualTo(3605L)
            Truth.assertThat(result.getStringExtra("PROSPECTUS_NAME"))
                .isEqualTo("Les 4 semaines les moins chères de France")
        }
    }

    @Test
    fun should_get_exception_when_dispatch_and_prospectus_not_found() {
        runTest {
            val prospectus = ProspectusSummary(
                name = "Les 4 semaines les moins chères de France",
                thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
                validityStartDate = mock(),
                validityEndDate = mock(),
                catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                catalogId = 36,
                campaignDesignation = "050727062023-PfTm5nRF",
            )

            given(prospectusProviderUseCase.getProspectusSummaryList(any(), any())).willReturn(
                eq(Result.success(listOf(prospectus))),
            )
            given(userStoreManager.getStoreOrError()).willReturn(
                Single.just(
                    store,
                ),
            )

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(prospectusLink))
                    .exceptionOrNull(),
            )
                .isNotNull()
        }
    }

    @Test
    fun should_prospectus_link_get_exception_when_no_store() {
        runTest { // given
            given(userStoreManager.getStoreOrError()).willReturn(
                Single.error(
                    StoreStatusException(
                        UserShouldChoose,
                    ),
                ),
            )

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse(prospectusLink))
                    .exceptionOrNull(),
            ).isNotNull()
        }
    }

    @Test
    fun should_dispatch_prospectusHub_link_to_ProspectusHub_screen_when_store_present() = runTest {
        // given
        given(userStoreManager.getStoreOrError()).willReturn(
            Single.just(
                store,
            ),
        )
        // when
        val result = intentMapper.dispatchData(Uri.parse(prospectusHubLink)).getOrThrow()
        // then
        Truth.assertThat(result.component?.className)
            .isEqualTo(ProspectusListActivity::class.java.canonicalName)
    }

    @Test
    fun should_dispatch_prospectusHub_link_to_splash_screen_when_no_store() = runTest {
        // given
        given(prospectusProviderUseCase.getProspectusSummaryList(any(), any())).willReturn(
            eq(
                Result.failure(
                    StoreStatusException(
                        UserShouldChoose,
                    ),
                ),
            ),
        )
        // when
        val result = intentMapper.dispatchData(Uri.parse(prospectusHubLink))
        // then
        Truth.assertThat(result.isFailure).isTrue()
    }

    @Test
    fun should_be_false_when_is_deeplink() {
        val searchLink = "monintermarche://intermarche.com/recherche/pomme"
        val uri = Uri.parse(searchLink)
        assert(!uri.checkIsUrl())
    }

    @Test
    fun should_be_true_when_url() {
        val uri = Uri.parse("https://www.google.com")
        assert(uri.checkIsUrl())
    }

    @Test
    fun should_redicrect_to_cart_web() {
        runTest {
            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse("https://${BuildConfig.DOMAIN_NAME}/commandes/panier"))
                    .getOrNull()!!.component?.className,
            )
                .isEqualTo(ShoppingCartActivity::class.java.canonicalName)
        }
    }

    @Test
    fun should_redirect_to_orders_form_web() {
        runTest {
            given(userSession.isSignedIn()).willAnswer { true }

            Truth.assertThat(
                intentMapper.dispatchData(Uri.parse("https://${BuildConfig.DOMAIN_NAME}/gestion-de-compte/mes-courses"))
                    .getOrNull()!!.component?.className,
            )
                .isEqualTo(OrdersHistoryActivity::class.java.canonicalName)
        }
    }

    @Test
    fun ensureUriContainMkp() {
        // Given
        val mkpProductLink = "${BuildConfig.APP_SCHEME}://intermarche.com/produits/mkp/" +
            "debd5db9-4233-48de-b3dd-22720a572648"

        // Then
        Truth.assertThat(intentMapper.isMarketPlaceContainMkp(Uri.parse(mkpProductLink)))
            .isTrue()
    }

    @Test
    fun ensureUriIsNotContainMkp() {
        // Given
        val pdvProductLink = "${BuildConfig.APP_SCHEME}://intermarche.com/produits/pdv/" +
            "debd5db9-4233-48de-b3dd-22720a572648"

        // Then
        Truth.assertThat(intentMapper.isMarketPlaceContainMkp(Uri.parse(pdvProductLink)))
            .isFalse()
    }
}
