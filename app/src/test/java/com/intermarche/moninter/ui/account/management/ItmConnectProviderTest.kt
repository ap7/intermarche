package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.domain.account.SyncAccountService
import com.intermarche.moninter.domain.cart.ShoppingCartSyncer
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import io.reactivex.Completable
import net.openid.appauth.AuthorizationService
import org.junit.Assume
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

class ItmConnectProviderTest {

    @Mock private lateinit var authStateManager: AuthStateManager
    @Mock private lateinit var authorizationService: AuthorizationService
    @Mock private lateinit var syncAccountService: SyncAccountService
    @Mock private lateinit var cartSyncer: ShoppingCartSyncer

    private lateinit var itmConnectProvider: ItmConnectProvider

    @Before
    fun before() {
        try {
            mock<AuthorizationService>()
        } catch (e: Exception) {
            Assume.assumeNoException("AuthorizationService is not mockable with this JDK version", e)
        }

        MockitoAnnotations.initMocks(this)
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