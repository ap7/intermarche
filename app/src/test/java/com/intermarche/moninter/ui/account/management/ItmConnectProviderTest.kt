package com.intermarche.moninter.ui.account.management

import android.content.SharedPreferences
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import net.openid.appauth.AuthorizationService
import org.junit.Assume
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ItmConnectProviderTest {

    private lateinit var authStateManager: AuthStateManager
    private lateinit var authorizationService: AuthorizationService
    private lateinit var syncAccountService: SyncAccountService
    private lateinit var cartSyncer: ShoppingCartSyncer

    private lateinit var itmConnectProvider: ItmConnectProvider

     val mockPreferences: SharedPreferences = mock()

    @Before
    fun before() {
        LocalFeatureFlipping.init(mockPreferences)
        try {
            mock<AuthorizationService>()
        } catch (e: Exception) {
            Assume.assumeNoException("AuthorizationService is not mockable with this JDK version", e)
        }
        authStateManager = mock()
        authorizationService = mock()
        syncAccountService = mock()
        cartSyncer = mock()
        itmConnectProvider = ItmConnectProvider(authStateManager,
                                                authorizationService,
                                                syncAccountService,
                                                cartSyncer,
                                                UrlEnvConfig.QA)
    }


    @Test
    fun should_load_user_info_trigger_a_sign_in_event() {
        //given
        given(syncAccountService.syncUserInfo()).willAnswer { Completable.complete() }
        //when
        itmConnectProvider.loadUserInfo().test()
        //then
        verify(cartSyncer, once()).notifyChange()
    }

    @Test
    fun should_a_failed_load_user_info_not_trigger_a_sign_in_event() {
        //given
        given(syncAccountService.syncUserInfo()).willAnswer { Completable.error(Throwable()) }
        //when
        itmConnectProvider.loadUserInfo().test()
        //then
        verify(cartSyncer, never()).notifyChange()
    }
}
