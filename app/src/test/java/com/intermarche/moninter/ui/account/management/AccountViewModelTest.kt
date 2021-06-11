package com.intermarche.moninter.ui.account.management

import com.intermarche.moninter.data.advertisement.AdsFactory
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.account.SyncAccountInteractor
import com.intermarche.moninter.domain.auth.ManageAuthUseCase
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserShouldChoose
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.store.Data
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.once
import io.reactivex.Observable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class AccountViewModelTest {

    @Mock private lateinit var userSession: UserSession
    @Mock private lateinit var userProfile: UserProfile
    @Mock private lateinit var syncAccountInteractor: SyncAccountInteractor
    @Mock private lateinit var manageAuthUseCase: ManageAuthUseCase
    @Mock private lateinit var storesManager: UserStoresManager

    lateinit var viewModel: AccountViewModel

    private val store = Data().domain.store
    private val storeStatusNotPresent = UserShouldChoose
    private val storeStatusPresent = StorePresent(store)
    private val adsFactory : AdsFactory = mock()

    @Before
    fun before() {
        viewModel = AccountViewModel(userSession, userProfile, storesManager, manageAuthUseCase, syncAccountInteractor, mock(), mock(), adsFactory, mock(), mock(), mock(), mock())
    }

    @Test
    fun should_sign_out_transmit_signout_to_session() {
        //given

        //when
        viewModel.signOutObsevable().test()
        //then
        verify(userSession, once()).signOut()
    }


    @Test
    fun should_simply_map_store_status_for_UI() {
        // Given
        given(storesManager.observeStoreStatus()).willReturn(Observable.just(storeStatusNotPresent, storeStatusPresent))

        // When
        val storeStatus = viewModel.observeStoreStatus().test()

        // Then
        storeStatus.assertValueCount(2)
                .assertValueAt(0) { it == storeStatusNotPresent }
                .assertValueAt(1) { it == storeStatusPresent }
    }


}
