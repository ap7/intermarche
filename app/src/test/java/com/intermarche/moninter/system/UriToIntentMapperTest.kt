package com.intermarche.moninter.system

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.ProspectusRepository
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.HomeShop.ShopImages
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.ShopRepository
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.HOME_V2
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.CallbackActivity
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.favourite.FavouriteActivity
import com.intermarche.moninter.ui.home.HomeActivityLegacy
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.prospectus.view.ProspectusActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.splash.view.SplashScreenActivity
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.ui.store.StoreDetailActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Observable
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.spy
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config


@Config(application = TestApplication::class)
@RunWith(RobolectricTestRunner::class)
internal class UriToIntentMapperTest {

    @Mock private lateinit var linkDispatcherActivity: LinkDispatcherActivity
    @Mock private lateinit var userStoreManager: UserStoresManager
    @Mock private lateinit var shopRepository: ShopRepository
    @Mock private lateinit var prospectusRepository: ProspectusRepository

    private val store = Data().domain.store

    private val storeStatusPresent = StorePresent(store)

    private lateinit var intentMapper: UriToIntentMapper

    private val homeLink = "monintermarche://intermarche.com/accueil"
    private val cartLink = "monintermarche://intermarche.com/panier"
    private val loyaltyLink = "monintermarche://intermarche.com/fidelite"
    private val usualProductsLink = "monintermarche://intermarche.com/mesproduits"
    private val accountLink = "monintermarche://intermarche.com/moncompte"
    private val storeLocatorLink = "monintermarche://intermarche.com/magasins"
    private val storeDetailLink = "monintermarche://intermarche.com/monmagasin"
    private val filteredSearchLink = "monintermarche://intermarche.com/recherche/pomme/2465-5935"
    private val searchLink = "monintermarche://intermarche.com/recherche/pomme"
    private val shopLink = "monintermarche://intermarche.com/boutique/222"
    private val prospectusLink = "monintermarche://intermarche.com/prospectus/3605"

    private val feedbackCallbackWebLink = "https://intermarche.com/feedback"

    @Before
    fun before() {
        ItmSchedulers.initForTests()
        MockitoAnnotations.initMocks(this)
        LocalFeatureFlipping.init(application = RuntimeEnvironment.application)
        intentMapper = UriToIntentMapper(linkDispatcherActivity, userStoreManager, shopRepository, prospectusRepository)
    }

    @Test
    fun should_dispatch_link_to_home() {
        //given
        LocalFeatureFlipping.init(RuntimeEnvironment.application)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(homeLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat { it.component.className == HomeActivity::class.java.canonicalName })
    }


    @Test
    fun should_dispatch_link_to_cart() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cartLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat { it.component.className == ShoppingCartActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_loyalty() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(loyaltyLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat { it.component.className == LoyaltyActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_usual_products() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(usualProductsLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat { it.component.className == FavouriteActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_account() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(accountLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat { it.component.className == AccountActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_store() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(storeLocatorLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat { it.component.className == StoreLocatorActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_filtered_search() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(filteredSearchLink))
        val expectedOptions = SearchActivity.DeepLinkOptions("pomme", listOf(2465, 5935))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == SearchActivity::class.java.canonicalName
                    && it.extras.get("PARAM_SEARCH_DEEP_LINK_OPTIONS") == expectedOptions
        })
    }

    @Test
    fun should_dispatch_link_to_search() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(searchLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat { it.component.className == SearchActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_store_detail_when_available() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(storeDetailLink))
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == StoreDetailActivity::class.java.canonicalName
                    && it.extras.get("EXTRA_STORE") == storeStatusPresent.store
                    && it.extras.get("EXTRA_STORE_TYPE") == StoreLocatorViewModel.StoreType.DRIVE.value
        })
    }

    @Test
    fun should_dispatch_link_to_splash_screen_when_detail_not_available() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(storeDetailLink))
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat { it.component.className == SplashScreenActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_link_to_shop() {
        //given
        val homeShops = HomeShops(listOf(HomeShop("PROMOTIONS",
                                                  "Promotions",
                                                  "C'est bon les pommes",
                                                  ShopImages("http://image1.jpg", "http://image1h.jpg")),
                                         HomeShop("222",
                                                  "Mangez des pommes",
                                                  "C'est bon les pommes",
                                                  ShopImages("http://image222.jpg", "http://image222h.jpg"))))

        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        given(shopRepository.getHomeShops(storeStatusPresent.store.id)).willReturn(Single.just(homeShops))

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(shopLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == ShopActivity::class.java.canonicalName
                    && it.extras.get("x-shop_id") == "222"
                    && it.extras.get("x-image_url") == "http://image222h.jpg"
        })
    }

    @Test
    fun should_dispatch_shop_link_to_splash_if_shop_doesnt_exist_in_store() {
        //given
        val homeShops = HomeShops(listOf(HomeShop("PROMOTIONS",
                                                  "Promotions",
                                                  "C'est bon les pommes",
                                                  ShopImages("http://image1.jpg", "http://image1h.jpg")),
                                         HomeShop("Boutique des pommes",
                                                  "Mangez des pommes",
                                                  "C'est bon les pommes",
                                                  ShopImages("http://image222.jpg", "http://image222h.jpg"))))

        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        given(shopRepository.getHomeShops(storeStatusPresent.store.id)).willReturn(Single.just(homeShops))

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(shopLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == SplashScreenActivity::class.java.canonicalName
        })
    }

    @Test
    fun should_dispatch_shop_link_to_splash_screen_when_no_store() {
        //given
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(shopLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == SplashScreenActivity::class.java.canonicalName
        })
    }

    @Test(expected = IllegalStateException::class)
    fun should_fail_to_map_intent_when_uri_is_empty() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(""))
        //when
        intentMapper.dispatchIntent(intent)
    }

    @Test
    fun should_fall_back_to_splash_screen_when_unknown_uri() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("monintermarche://intermarche.com/unknownPath"))
        //when
        intentMapper.dispatchIntent(intent)

        verify(linkDispatcherActivity).startActivity(argThat { it.component.className == SplashScreenActivity::class.java.canonicalName })
    }

    @Test
    fun should_dispatch_feedback_web_link_to_callback() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(feedbackCallbackWebLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == CallbackActivity::class.java.canonicalName
        })
    }

    @Test
    fun should_dispatch_unknown_web_links_to_splash_screen() {
        //given
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://intermarche.com/unknown"))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == SplashScreenActivity::class.java.canonicalName
        })
    }

    @Test
    fun should_map_intent_to_prospectus() {
        //given
        val prospectus = HomeProspectus(name = "Les 4 semaines les moins chères de France",
                                        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
                                        validityStartDate = mock(),
                                        validityEndDate = mock(),
                                        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                                        catalogId = 3605)
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        given(prospectusRepository.getHomeProspectuses(storeStatusPresent.store.id)).willReturn(Single.just(listOf(prospectus)))
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(prospectusLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == ProspectusActivity::class.java.canonicalName
                    && it.extras.get("PROSPECTUS_ID") == 3605
                    && it.extras.get("PROSPECTUS_NAME") == "Les 4 semaines les moins chères de France"
        })
    }

    @Test
    fun should_dispatch_to_splash_screen_when_prospectus_not_found() {
        //given
        val prospectus = HomeProspectus(name = "Les 4 semaines les moins chères de France",
                                        thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
                                        validityStartDate = mock(),
                                        validityEndDate = mock(),
                                        catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                                        catalogId = 36)
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(storeStatusPresent))
        given(prospectusRepository.getHomeProspectuses(storeStatusPresent.store.id)).willReturn(Single.just(listOf(prospectus)))
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(prospectusLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == SplashScreenActivity::class.java.canonicalName
        })
    }

    @Test
    fun should_dispatch_prospectus_link_to_splash_screen_when_no_store() {
        //given
        given(userStoreManager.observeStoreStatus()).willReturn(Observable.just(UserShouldChoose))

        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(prospectusLink))
        //when
        intentMapper.dispatchIntent(intent)
        //then
        verify(linkDispatcherActivity).startActivity(argThat {
            it.component.className == SplashScreenActivity::class.java.canonicalName
        })
    }
}