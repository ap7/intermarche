package com.intermarche.moninter.system

import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.domain.favourite.FavouriteListsRepository
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusProviderUseCase
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.i_annotation.Feature
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.CallbackActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.AccountHelpActivity
import com.intermarche.moninter.ui.account.management.smartconso.recap.SmartConsoPrefencesRecapActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.prospectus.view.ProspectusActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.splash.view.SplashScreenActivity
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel
import com.intermarche.moninter.ui.store.details.StoreDetailActivity
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.checkIsUrl
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
@RunWith(RobolectricTestRunner::class)
internal class UriToIntentMapperTest {

    @Mock
    private lateinit var userStoreManager: UserStoresManager

    @Mock
    private lateinit var shopRepository: ShopRepository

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

    private val storeStatusPresent = StorePresent(store)

    private lateinit var intentMapper: UriToIntentMapper

    private val homeLink = "${BuildConfig.APP_SCHEME}://intermarche.com/accueil"
    private val cartLink = "${BuildConfig.APP_SCHEME}://intermarche.com/panier"
    private val recapCartLink = "${BuildConfig.APP_SCHEME}://intermarche.com/recap"
    private val loyaltyLink = "${BuildConfig.APP_SCHEME}://intermarche.com/fidelite"
    private val favouriteLink = "${BuildConfig.APP_SCHEME}://intermarche.com/mesproduits"
    private val accountLink = "${BuildConfig.APP_SCHEME}://intermarche.com/moncompte"
    private val storeLocatorLink = "${BuildConfig.APP_SCHEME}://intermarche.com/magasins"
    private val storeDetailLink = "${BuildConfig.APP_SCHEME}://intermarche.com/monmagasin"
    private val filteredSearchLink =
        "${BuildConfig.APP_SCHEME}://intermarche.com/recherche/pomme/2465-5935"
    private val searchLink = "${BuildConfig.APP_SCHEME}://intermarche.com/recherche/pomme"
    private val shopLink = "${BuildConfig.APP_SCHEME}://intermarche.com/boutique/222"
    private val prospectusLink = "${BuildConfig.APP_SCHEME}://intermarche.com/prospectus/3605"
    private val unkownPathLink = "${BuildConfig.APP_SCHEME}://intermarche.com/unknownPath"
    private val helpPathLink = "${BuildConfig.APP_SCHEME}://intermarche.com/aide"
    private val faqPathLink = "${BuildConfig.APP_SCHEME}://intermarche.com/aide/faq"
    private val faqInnitPathLink = "${BuildConfig.APP_SCHEME}://intermarche.com/aide/faq/innit"
    private val smartConsoRecapPathLink =
        "${BuildConfig.APP_SCHEME}://intermarche.com/preferencesSes"

    private val feedbackCallbackWebLink = "https://intermarche.com/feedback"

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        FeatureFlippingLocal.init(mockPreferences)
        FeatureFlippingLocal.appFeatures = listOf(
            Feature(
                id = FeatureFlippingConfig.getMarketplaceId(),
                name = "",
                isEnabled = true
            )
        )
        DidomiFeatureFlipping.adjustEnabled = false
        intentMapper = UriToIntentMapper(
            activity,
            userStoreManager,
            shopRepository,
            prospectusProviderUseCase,
            userSession,
            getProductDetailsInteractor,
            syncer,
            productCateRepository,
            favouriteListsRepository,
            userProfile,
            mock(),
            mock(),
            mock()
        )
    }

    @Test
    fun should_dispatch_to_smart_conso_recap() {
        // given
        FeatureFlippingLocal.isTesting = true
        FeatureFlippingLocal.init(mockPreferences)
        given(mockPreferences.getBoolean("smartconso_qestionnaire", false)).willAnswer { true }
        given(userSession.isSignedIn()).willAnswer { true }
        // when
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(smartConsoRecapPathLink))
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == SmartConsoPrefencesRecapActivity::class.java.canonicalName })
    }

    @Test
    fun shoudld_dispatch_to_HELP_CENTER() {
        // given
        FeatureFlippingLocal.init(mockPreferences)
        given(userSession.isSignedIn()).willAnswer { true }

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(helpPathLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == AccountHelpActivity::class.java.canonicalName })
    }

    @Test
    fun shoudld_dispatch_to_FAQ() {
        // given
        FeatureFlippingLocal.isTesting = true
        FeatureFlippingLocal.init(mockPreferences)
        given(userSession.isSignedIn()).willAnswer { true }

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(faqPathLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == AccountFAQActivity::class.java.canonicalName })
    }

    @Test
    fun shoudld_dispatch_to_FAQ_INNIT() {
        // given
        FeatureFlippingLocal.isTesting = true
        FeatureFlippingLocal.init(mockPreferences)
        given(userSession.isSignedIn()).willAnswer { true }

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(faqInnitPathLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == AccountFAQActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_home() {
        // given
        FeatureFlippingLocal.init(mockPreferences)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(homeLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == HomeActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_cart() {
        // given
        given(
            mockPreferences.getBoolean(
                FeatureFlippingConfig.getMarketplaceId(),
                false
            )
        ).willAnswer { false }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cartLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == ShoppingCartActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_double_cart() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(recapCartLink))
        given(syncer.clearData(MKP)).willReturn(Completable.complete())
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == ShoppingCartActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_loyalty() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(loyaltyLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == LoyaltyActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_Favourite_activity() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(favouriteLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == FavouriteActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_account() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(accountLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == AccountActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_store() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(storeLocatorLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == StoreLocatorActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_filtered_search() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(filteredSearchLink))
        val expectedOptions = SearchActivity.DeepLinkOptions("pomme", listOf(2465, 5935))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(
            argThat {
                it.component?.className == SearchActivity::class.java.canonicalName &&
                    it.extras?.get("PARAM_SEARCH_DEEP_LINK_OPTIONS") == expectedOptions
            }
        )
    }

    @Test
    fun should_dispatch_link_to_search() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(searchLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == SearchActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_store_detail_when_available() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(storeDetailLink))
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(
            argThat {
                it.component?.className == StoreDetailActivity::class.java.canonicalName &&
                    it.extras?.get("EXTRA_STORE") == storeStatusPresent.store &&
                    it.extras?.get("EXTRA_STORE_TYPE") == StoreLocatorViewModel.StoreType.DRIVE.value
            }
        )
    }

    @Test
    fun should_dispatch_link_to_splash_screen_when_detail_not_available() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(storeDetailLink))
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(argThat { it.component?.className == SplashScreenActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_shop() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(shopLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(
            argThat {
                it.component?.className == ShopActivity::class.java.canonicalName &&
                    it.extras?.get("x-shop_id") == "222"
            }
        )
    }

    @Test
    fun should_fall_back_to_splash_screen_when_unknown_uri() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(unkownPathLink))
        // when
        intentMapper.dispatchIntent(intent)

        verify(activity).startActivity(argThat { it.component?.className == SplashScreenActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_feedback_web_link_to_callback() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(feedbackCallbackWebLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(
            argThat {
                it.component?.className == CallbackActivity::class.java.canonicalName
            }
        )
    }

    @Test
    fun should_dispatch_unknown_web_links_to_splash_screen() {
        // given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://intermarche.com/unknown"))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(
            argThat {
                it.component?.className == SplashScreenActivity::class.java.canonicalName
            }
        )
    }

    @Test
    fun should_map_intent_to_prospectus() {
        // given
        val prospectus = HomeProspectus(
            name = "Les 4 semaines les moins chères de France",
            thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
            validityStartDate = mock(),
            validityEndDate = mock(),
            catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
            catalogId = 3605
        )
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        given(prospectusProviderUseCase.getHomeProspectuses(storeStatusPresent.store.id)).willReturn(
            Single.just(listOf(prospectus))
        )
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(prospectusLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(
            argThat {
                it.component?.className == ProspectusActivity::class.java.canonicalName &&
                    it.extras?.get("PROSPECTUS_ID") == 3605 &&
                    it.extras?.get("PROSPECTUS_NAME") == "Les 4 semaines les moins chères de France"
            }
        )
    }

    @Test
    fun should_dispatch_to_splash_screen_when_prospectus_not_found() {
        // given
        val prospectus = HomeProspectus(
            name = "Les 4 semaines les moins chères de France",
            thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
            validityStartDate = mock(),
            validityEndDate = mock(),
            catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
            catalogId = 36
        )
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        given(prospectusProviderUseCase.getHomeProspectuses(storeStatusPresent.store.id)).willReturn(
            Single.just(listOf(prospectus))
        )
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(prospectusLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(
            argThat {
                it.component?.className == SplashScreenActivity::class.java.canonicalName
            }
        )
    }

    @Test
    fun should_dispatch_prospectus_link_to_splash_screen_when_no_store() {
        // given
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(prospectusLink))
        // when
        intentMapper.dispatchIntent(intent)
        // then
        verify(activity).startActivity(
            argThat {
                it.component?.className == SplashScreenActivity::class.java.canonicalName
            }
        )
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
}
