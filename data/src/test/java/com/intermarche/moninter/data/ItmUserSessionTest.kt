package com.intermarche.moninter.data

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.local.UserCacheService
import com.intermarche.moninter.data.network.account.newsletter.LocalNewsletterOptionsStorage
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.CartType.MKP
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.twice
import io.reactivex.Completable
import io.reactivex.Single
import net.openid.appauth.AuthState
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ItmUserSessionTest {
    lateinit var itmUserSession: ItmUserSession
    @Mock lateinit var onlinePreferences: OnlinePreferences
    @Mock lateinit var userCacheService: UserCacheService
    @Mock lateinit var authStateManager: AuthStateManager
    @Mock lateinit var newsletterOptionsStorage: LocalNewsletterOptionsStorage
    @Mock lateinit var cartSyncer: ShoppingCartSyncer
    @Mock lateinit var currentState: AuthState
    @Mock lateinit var preferences: SharedPreferences


    @Before
    fun setup() {
        FeatureFlippingLocal.init(preferences)
        itmUserSession = ItmUserSession(onlinePreferences = onlinePreferences, authStateManager = authStateManager, userCacheService = userCacheService, newsletterOptionsStorage =newsletterOptionsStorage,shoppingCartSyncer = cartSyncer)

        given(cartSyncer.clearData(ALL)).willReturn(Completable.complete())

    }

    @Test
    fun should_remove_auth_profile_when_sign_out() {
        itmUserSession.signOut()

        Mockito.verify(onlinePreferences, once()).removeAuthProfile()
    }

    @Test
    fun should_remove_auth_state_when_sign_out() {

        itmUserSession.signOut()

        Mockito.verify(authStateManager, once()).removeAuthState()

    }

    @Test
    fun should_remove_account_when_sign_out() {


        itmUserSession.signOut()

        Mockito.verify(onlinePreferences, once()).removeAccount()
    }

    @Test
    fun should_remove_loyalty_store_when_sign_out() {


        itmUserSession.signOut()

        Mockito.verify(onlinePreferences, once()).removeLoyaltyStore()
    }

    @Test
    fun should_remove_stock_changed_when_sign_out() {


        itmUserSession.signOut()

        Mockito.verify(onlinePreferences, once()).removeStockChanged()
    }
    @Test
    fun should_remove_user_cache_when_sign_out() {


        itmUserSession.signOut()

        Mockito.verify(userCacheService, once()).dropUserCache()
    }

    @Test
    fun should_remove_user_news_letter_optin_when_sign_out() {


        itmUserSession.signOut()
        Truth.assertThat(newsletterOptionsStorage.localOptions).isNull()

     }

    @Test
    fun should_clear_cart_when_sign_out() {


        itmUserSession.signOut()
        Mockito.verify(cartSyncer, once()).clearData()


    }
}