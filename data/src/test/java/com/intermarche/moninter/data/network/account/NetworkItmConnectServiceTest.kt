package com.intermarche.moninter.data.network.account

import com.google.gson.Gson
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.store.Data
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.StoreDetailsJson
import com.intermarche.moninter.domain.LocalPreferences
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.LoyaltyCard
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.argThat
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.inOrder
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import com.intermarche.moninter.utils.once
import com.intermarche.moninter.utils.times
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import io.reactivex.subjects.BehaviorSubject
import net.openid.appauth.AuthState
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyZeroInteractions
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NetworkItmConnectServiceTest {

    @Mock lateinit var accountService: AccountService
    @Mock lateinit var storeApi: StoreApi
    @Mock lateinit var onlinePreferences: OnlinePreferences
    @Mock lateinit var localPreferences: LocalPreferences
    @Mock lateinit var authStateManager: AuthStateManager
    @Mock lateinit var currentState: AuthState
    val gson = Gson()

    lateinit var itmConnectService: NetworkItmConnectService

    private val authProfile = AuthProfile(ACCESS_TOKEN, EXPECTED_TOKEN_ID)

    private val account = Account(isPro = false,
                                  email = "fake@account.com",
                                  password = null,
                                  gender = null,
                                  firstName = "foo",
                                  lastName = "bar",
                                  birthDate = null,
                                  phone = null,
                                  cellPhone = null,
                                  address = null,
                                  optins = null,
                                  corporation = null,
                                  storeId = "01171",
                                  isLoyaltyPending = false,
                                  loyaltyCard = null)

    private val storeDetailsJson = Data().json.storeDetailsJson

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)

        ItmSchedulers.initForTests()

        given(authStateManager.currentState).willReturn(currentState)
        given(currentState.accessToken).willReturn(ACCESS_TOKEN)
        given(authStateManager.observeState()).willReturn(Observable.empty<AuthState>())

        itmConnectService = NetworkItmConnectService(accountService = accountService,
                                                     storeApi = storeApi,
                                                     onlinePreferences = onlinePreferences,
                                                     localPreferences = localPreferences,
                                                     authStateManager = authStateManager,
                                                     gson = gson)
    }

    @Test
    fun should_sign_in_complete() {
        //given
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.create { emitter -> emitter.onSuccess(account) })
        given(storeApi.storeDetails(any())).willReturn(Single.create { emitter -> emitter.onSuccess(StoreDetailsJson("123", "", "", "", "", "", "", "", "", 0.0, 0.0, "", "", null, null, null)) })
        //then
        itmConnectService.loadUserInfo().test()
                .assertComplete()
    }

    @Test
    fun should_get_account_when_load_user_info() {
        //given
        given(accountService.getAccount(any())).willReturn(Single.create { emitter -> emitter.onSuccess(any()) })
        //when
        itmConnectService.loadUserInfo().test()
        //then
        Mockito.verify(accountService, once()).getAccount(any())
    }


    @Test
    fun should_save_account_when_get_account_success() {
        //given
        given(accountService.getAccount(any())).willReturn(Single.create { emitter -> emitter.onSuccess(any()) })
        //when
        itmConnectService.loadUserInfo().test()
        //then
        Mockito.verify(onlinePreferences, once()).saveAccount(any())
    }

    @Test
    fun should_save_auth_profile_when_get_account_success() {
        //given
        given(accountService.getAccount(any())).willReturn(Single.create { emitter -> emitter.onSuccess(any()) })
        //when
        itmConnectService.loadUserInfo().test()
        //then
        Mockito.verify(onlinePreferences, once()).saveAuthProfile(any())

    }

    @Test
    fun should_request_store_details_when_get_account_success() {
        //given
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.create { emitter -> emitter.onSuccess(account) })
        //when
        itmConnectService.loadUserInfo().test()
        //then
        Mockito.verify(storeApi, once()).storeDetails(any())
    }

    @Test
    fun should_save_store_details_when_store_details_success() {
        //given
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.create { emitter -> emitter.onSuccess(account) })
        given(storeApi.storeDetails(any())).willReturn(Single.create { emitter -> emitter.onSuccess(StoreDetailsJson("123", "", "", "", "", "", "", "", "", 0.0, 0.0, "", "", null, null, null)) })
        //when
        itmConnectService.loadUserInfo().test()
        //then
        Mockito.verify(localPreferences, once()).saveDriveStore(any())
    }


    @Test
    fun should_save_local_pdvId_into_account_then_succeed_when_remote_account_has_no_pdv_and_server_is_OK() {
        // Given
        val localStore = Data().domain.store
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.just(account.copy(storeId = null)))
        given(localPreferences.getDriveStore()).willReturn(localStore)
        given(storeApi.storeDetails(any())).willReturn(Single.just(StoreDetailsJson(localStore.id, "", "", "", "", "", "", "", "", 0.0, 0.0, "", "", null, null, null)))
        given(accountService.updateAccount(any(), argThat { it.storeId == localStore.id })).willReturn(Completable.complete())

        // When
        val test = itmConnectService.loadUserInfo().test()

        // Then
        test.assertNoErrors()
                .assertComplete()
        verify(accountService, once()).updateAccount(eq(authProfile.accountId), argThat { it.storeId == localStore.id })
    }


    @Test
    fun should_not_fail_when_remote_account_has_no_pdv_and_update_failed() {
        // Given
        val localStore = Data().domain.store
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.just(account.copy(storeId = null)))
        given(localPreferences.getDriveStore()).willReturn(localStore)
        given(accountService.updateAccount(any(), argThat { it.storeId == localStore.id })).willReturn(Completable.error(RuntimeException("Test error.")))

        // When
        val test = itmConnectService.loadUserInfo().test()

        // Then
        test.assertNoErrors()
                .assertComplete()
        verify(onlinePreferences, never()).removeAccount()
        verify(onlinePreferences, never()).removeAuthProfile()
        verify(authStateManager, never()).removeAuthState()
    }

    @Test
    fun should_fetch_loyalty_store_when_user_has_one() {
        // Given
        val loyaltyCard = LoyaltyCard("cardNumber", "loyaltyStoreId")
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.just(account.copy(storeId = "driveStoreId", loyaltyCard = loyaltyCard)))

        given(storeApi.storeDetails(eq("driveStoreId"))).willReturn(Single.just(StoreDetailsJson("driveStoreId", "", "", "", "", "", "", "", "", 0.0, 0.0, "", "", null, null, null)))
        given(storeApi.storeDetails(eq("loyaltyStoreId"))).willReturn(Single.just(StoreDetailsJson("loyaltyStoreId", "", "", "", "", "", "", "", "", 0.0, 0.0, "", "", null, null, null)))

        // When
        itmConnectService.loadUserInfo().test()

        // Then
        verify(localPreferences, once()).saveDriveStore(argThat { it.id == "driveStoreId" })
        verify(onlinePreferences, once()).saveLoyaltyStore(argThat { it.id == "loyaltyStoreId" })
    }

    @Test
    fun should_not_fail_whole_call_when_loyalty_store_misses() {
        // Given
        val loyaltyCard = LoyaltyCard("cardNumber", "loyaltyStoreId")
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.just(account.copy(storeId = "driveStoreId", loyaltyCard = loyaltyCard)))

        given(storeApi.storeDetails(eq("driveStoreId"))).willReturn(Single.just(StoreDetailsJson("driveStoreId", "", "", "", "", "", "", "", "", 0.0, 0.0, "", "", null, null, null)))
        given(storeApi.storeDetails(eq("loyaltyStoreId"))).willReturn(Single.error(RuntimeException("Test error")))

        // When
        val test = itmConnectService.loadUserInfo().test()

        // Then
        test.assertNoErrors()
                .assertComplete()
        verify(localPreferences, once()).saveDriveStore(argThat { it.id == "driveStoreId" })
        verify(onlinePreferences, never()).saveLoyaltyStore(argThat { it.id == "loyaltyStoreId" })
    }

    @Test
    fun should_remove_loyaltyStore_data_when_loyalty_store_is_in_prefs_with_bad_storeId() {
        // Given
        val loyaltyCard = LoyaltyCard("cardNumber", "loyaltyStoreId")
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.just(account.copy(storeId = "driveStoreId", loyaltyCard = loyaltyCard)))
        given(onlinePreferences.containsLoyaltyStore()).willReturn(true)
        given(onlinePreferences.getLoyaltyStore()).willReturn(Data.Domain().store.copy(id = "anotherStoreId"))

        given(storeApi.storeDetails(eq("driveStoreId"))).willReturn(Single.just(StoreDetailsJson("driveStoreId", "", "", "", "", "", "", "", "", 0.0, 0.0, "", "", null, null, null)))
        given(storeApi.storeDetails(eq("loyaltyStoreId"))).willReturn(Single.just(StoreDetailsJson("loyaltyStoreId", "", "", "", "", "", "", "", "", 0.0, 0.0, "", "", null, null, null)))

        // When
        val test = itmConnectService.loadUserInfo().test()

        // Then
        test.assertNoErrors()
                .assertComplete()

        verify(storeApi, once()).storeDetails(eq("driveStoreId"))
        verify(storeApi, once()).storeDetails(eq("loyaltyStoreId"))
        verify(localPreferences, once()).saveDriveStore(argThat { it.id == "driveStoreId" })
        inOrder(onlinePreferences) {
            verify(onlinePreferences).removeLoyaltyStore()
            verify(onlinePreferences, once()).saveLoyaltyStore(argThat { it.id == "loyaltyStoreId" })
        }
    }


    @Test
    fun should_sign_in_fail() {
        val throwable = Throwable("")
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.error(throwable))

        itmConnectService.loadUserInfo().test()
                .assertNotComplete()
                .assertError(throwable)

    }

    @Test
    fun should_remove_auth_profile_when_sign_in_fail() {
        val throwable = Throwable("")
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.error(throwable))

        itmConnectService.loadUserInfo().test()
                .assertNotComplete()
                .assertError(throwable)
        Mockito.verify(onlinePreferences, once()).removeAuthProfile()
    }

    @Test
    fun should_remove_auth_state_when_sign_in_fail() {
        val throwable = Throwable("")
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.error(throwable))

        itmConnectService.loadUserInfo().test()
                .assertNotComplete()
                .assertError(throwable)

        Mockito.verify(authStateManager, once()).removeAuthState()

    }

    @Test
    fun should_remove_account_when_sign_in_fail() {
        val throwable = Throwable("")
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.error(throwable))

        itmConnectService.loadUserInfo().test()
                .assertNotComplete()
                .assertError(throwable)

        Mockito.verify(onlinePreferences, once()).removeAccount()

    }

    @Test
    fun should_not_squash_user_data_when_sync_failed_and_parameter_specified() {
        val throwable = Throwable("")
        given(accountService.getAccount(EXPECTED_TOKEN_ID)).willReturn(Single.error(throwable))

        itmConnectService.loadUserInfo(squashDataOnFailure = false)
                .test()
                .assertNotComplete()
                .assertError(throwable)

        Mockito.verify(onlinePreferences, never()).removeAccount()
    }

    @Test
    fun should_not_request_account_refresh_when_nothing_changed() {
        // Given
        val state = BehaviorSubject.create<AuthState>()
        given(authStateManager.observeState()).willReturn(state)
        given(onlinePreferences.getAccount()).willReturn(account)
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        given(onlinePreferences.containsAuthProfile()).willReturn(true)
        given(storeApi.storeDetails(any())).willReturn(Single.just(storeDetailsJson))

        itmConnectService.reloadUponTokenChanges().test()

        // When
        state.onNext(currentState)
        state.onNext(currentState)
        state.onNext(currentState)

        // Then
        verifyZeroInteractions(accountService)
        verifyZeroInteractions(storeApi)

    }

    @Test
    fun should_request_account_refresh_when_token_data_changed() {
        // Given
        val state = BehaviorSubject.create<AuthState>()
        given(authStateManager.observeState()).willReturn(state)
        given(onlinePreferences.getAccount()).willReturn(account)
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        given(onlinePreferences.containsAuthProfile()).willReturn(true)
        given(storeApi.storeDetails(any())).willReturn(Single.just(storeDetailsJson))

        itmConnectService.reloadUponTokenChanges().test()

        val newState = mock<AuthState>()
        given(newState.accessToken).willReturn(ALTERNATE_TOKEN)

        // When
        state.onNext(currentState)
        state.onNext(newState)

        // Then
        verify(accountService).getAccount(eq(authProfile.accountId))
    }

    @Test
    fun should_not_sync_when_token_changed_but_auth_profile_does_not_exist() {
        // Given
        val state = BehaviorSubject.create<AuthState>()
        given(authStateManager.observeState()).willReturn(state)
        given(onlinePreferences.getAccount()).willReturn(account)
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile)
        given(onlinePreferences.containsAuthProfile()).willReturn(false)
        given(storeApi.storeDetails(any())).willReturn(Single.just(storeDetailsJson))
        val newState = mock<AuthState>()
        given(newState.accessToken).willReturn(ALTERNATE_TOKEN)

        itmConnectService.reloadUponTokenChanges().test()

        // When
        state.onNext(currentState)
        state.onNext(newState)
        state.onNext(currentState)

        // Then
        verifyZeroInteractions(accountService)
        verifyZeroInteractions(storeApi)

    }

    @Test
    fun should_continue_observing_token_changes_when_error_happen() {
        /// Given
        val state = BehaviorSubject.create<AuthState>()
        given(authStateManager.observeState()).willReturn(state)
        given(onlinePreferences.getAccount()).willReturn(account)
        given(onlinePreferences.containsAuthProfile()).willReturn(true)
        given(onlinePreferences.getAuthProfile()).willReturn(authProfile.copy(accountId = "fake id so local account is never the one inside the token"))
        given(accountService.getAccount(any())).willReturn(
                Single.just(account),
                Single.just(account),
                Single.error(RuntimeException("test error")), // Will throw an error at 3rd call
                Single.just(account),
                Single.just(account))
        given(storeApi.storeDetails(any())).willReturn(Single.just(storeDetailsJson))

        itmConnectService.reloadUponTokenChanges().test()

        val newState = mock<AuthState>()
        given(newState.accessToken).willReturn(ALTERNATE_TOKEN)

        // When
        state.onNext(currentState)
        state.onNext(newState)
        state.onNext(currentState)
        state.onNext(newState)
        state.onNext(currentState)

        // Then
        verify(accountService, times(5)).getAccount(any())
    }
}

/* Here is what is serialized inside this token :
{
  "jti": "776647eb-ae0c-4945-ba9d-cacf1d58bb8a",
  "exp": 1516720254,
  "nbf": 0,
  "iat": 1516719954,
  "iss": "https://uat-itmconnect.mousquetaires.com/auth/realms/red-mobile",
  "aud": "red-mobile",
  "sub": "f:66469b52-8c34-4f8f-8f2f-688c1da52465:sylvain@yopmail.com",
  "typ": "Bearer",
  "azp": "red-mobile",
  "auth_time": 1516719948,
  "session_state": "2d75cd59-038b-4c14-9089-57cf3fab9583",
  "acr": "1",
  "allowed-origins": [
    "*"
  ],
  "realm_access": {
    "roles": [
      "offline_access",
      "uma_authorization"
    ]
  },
  "resource_access": {
    "account": {
      "roles": [
        "manage-account",
        "manage-account-links",
        "view-profile"
      ]
    }
  },
  "rcToken": "4a2065bc-8c11-4f74-b4f4-dbba00be4960",
  "requalif": "false",
  "pdv": "01171",
  "ecomToken": "5bc42631-b5b1-4603-b784-0a0f4f7ffcfa",
  "name": "Sylvain RED",
  "rcId": "0fff7a7c-2200-4b34-8435-60ea9807ed2f",
  "preferred_username": "sylvain@yopmail.com",
  "given_name": "Sylvain",
  "family_name": "RED",
  "isPro": true,
  "email": "sylvain@yopmail.com",
  "civilite": "1"
}*/
private const val ACCESS_TOKEN = "eyJhbGciOiJSUzI1NiIsInR5cCIgOiAiSldUIiwia2lkIiA6ICJSUFQ2ZF82QmJ6eWJ6Yks0OEZBWHZueDFYYk8z" +
        "bVlMaTZNS3dNMVNhMko0In0." +
        "eyJqdGkiOiI3NzY2NDdlYi1hZTBjLTQ5NDUtYmE5ZC1jYWNmMWQ1OGJiOGEiLCJleHAiOjE1MTY3MjAyNTQsIm5iZiI6MCwiaWF0IjoxNTE2NzE" +
        "5OTU0LCJpc3MiOiJodHRwczovL3VhdC1pdG1jb25uZWN0Lm1vdXNxdWV0YWlyZXMuY29tL2F1dGgvcmVhbG1zL3JlZC1tb2JpbGUiLCJhdWQiOiJ" +
        "yZWQtbW9iaWxlIiwic3ViIjoiZjo2NjQ2OWI1Mi04YzM0LTRmOGYtOGYyZi02ODhjMWRhNTI0NjU6c3lsdmFpbkB5b3BtYWlsLmNvbSIsInR5cCI6" +
        "IkJlYXJlciIsImF6cCI6InJlZC1tb2JpbGUiLCJhdXRoX3RpbWUiOjE1MTY3MTk5NDgsInNlc3Npb25fc3RhdGUiOiIyZDc1Y2Q1OS0wMzhiLTRjM" +
        "TQtOTA4OS01N2NmM2ZhYjk1ODMiLCJhY3IiOiIxIiwiYWxsb3dlZC1vcmlnaW5zIjpbIioiXSwicmVhbG1fYWNjZXNzIjp7InJvbGVzIjpbIm9mZm" +
        "xpbmVfYWNjZXNzIiwidW1hX2F1dGhvcml6YXRpb24iXX0sInJlc291cmNlX2FjY2VzcyI6eyJhY2NvdW50Ijp7InJvbGVzIjpbIm1hbmFnZS1hY2N" +
        "vdW50IiwibWFuYWdlLWFjY291bnQtbGlua3MiLCJ2aWV3LXByb2ZpbGUiXX19LCJyY1Rva2VuIjoiNGEyMDY1YmMtOGMxMS00Zjc0LWI0ZjQtZGJi" +
        "YTAwYmU0OTYwIiwicmVxdWFsaWYiOiJmYWxzZSIsInBkdiI6IjAxMTcxIiwiZWNvbVRva2VuIjoiNWJjNDI2MzEtYjViMS00NjAzLWI3ODQtMGEwZ" +
        "jRmN2ZmY2ZhIiwibmFtZSI6IlN5bHZhaW4gUkVEIiwicmNJZCI6IjBmZmY3YTdjLTIyMDAtNGIzNC04NDM1LTYwZWE5ODA3ZWQyZiIsInByZWZlcn" +
        "JlZF91c2VybmFtZSI6InN5bHZhaW5AeW9wbWFpbC5jb20iLCJnaXZlbl9uYW1lIjoiU3lsdmFpbiIsImZhbWlseV9uYW1lIjoiUkVEIiwiaXNQcm8" +
        "iOnRydWUsImVtYWlsIjoic3lsdmFpbkB5b3BtYWlsLmNvbSIsImNpdmlsaXRlIjoiMSJ9." +
        "ArYbzgW2hxeZCoRTdrj0F0BTKNTG4iAnylCP9NLz4Ta6A3HD9w2ca3OtmA8rHAZenyt_NEUnuQGX79RJX4bBGNw-P2V4Uanlx8NeMLjI_vDsIJQtT9" +
        "mNjE47f6NtlHS5fndWgMKmbeqQLymeBgHs9WWacOiDaI3B7DWoIl-ZNFThbK1aMeOjwpYx-GTbi3348K2fP8eiEK3H4rNoO-C2IOe59XANyYmZq3" +
        "RWVe9gMmCWoL6q95u489RbK1qWRyTLR8NNr8PZlEnpYy6PWGhTU56yShxZ30jd3nBQm1NBzz61t9MyNwvRuWVgZzHnopmUgFags55sHqeG6ZQUw1iPHg"

private const val EXPECTED_TOKEN_ID = "0fff7a7c-2200-4b34-8435-60ea9807ed2f"

/**
 * Same token as [ACCESS_TOKEN] with storeId = "12345"
 */
private val ALTERNATE_TOKEN = "eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCIsImtpZCI6IlJQVDZkXzZCYnp5YnpiSzQ4RkFYdm54MVhiTzNtWUxpNk1Ld00xU2EySjQifQ.eyJqdGkiOiI3NzY2NDdlYi1hZTBjLTQ5NDUtYmE5ZC1jYWNmMWQ1OGJiOGEiLCJleHAiOjE1MTY3MjAyNTQsIm5iZiI6MCwiaWF0IjoxNTE2NzE5OTU0LCJpc3MiOiJodHRwczovL3VhdC1pdG1jb25uZWN0Lm1vdXNxdWV0YWlyZXMuY29tL2F1dGgvcmVhbG1zL3JlZC1tb2JpbGUiLCJhdWQiOiJyZWQtbW9iaWxlIiwic3ViIjoiZjo2NjQ2OWI1Mi04YzM0LTRmOGYtOGYyZi02ODhjMWRhNTI0NjU6c3lsdmFpbkB5b3BtYWlsLmNvbSIsInR5cCI6IkJlYXJlciIsImF6cCI6InJlZC1tb2JpbGUiLCJhdXRoX3RpbWUiOjE1MTY3MTk5NDgsInNlc3Npb25fc3RhdGUiOiIyZDc1Y2Q1OS0wMzhiLTRjMTQtOTA4OS01N2NmM2ZhYjk1ODMiLCJhY3IiOiIxIiwiYWxsb3dlZC1vcmlnaW5zIjpbIioiXSwicmVhbG1fYWNjZXNzIjp7InJvbGVzIjpbIm9mZmxpbmVfYWNjZXNzIiwidW1hX2F1dGhvcml6YXRpb24iXX0sInJlc291cmNlX2FjY2VzcyI6eyJhY2NvdW50Ijp7InJvbGVzIjpbIm1hbmFnZS1hY2NvdW50IiwibWFuYWdlLWFjY291bnQtbGlua3MiLCJ2aWV3LXByb2ZpbGUiXX19LCJyY1Rva2VuIjoiNGEyMDY1YmMtOGMxMS00Zjc0LWI0ZjQtZGJiYTAwYmU0OTYwIiwicmVxdWFsaWYiOiJmYWxzZSIsInBkdiI6IjEyMzQ1IiwiZWNvbVRva2VuIjoiNWJjNDI2MzEtYjViMS00NjAzLWI3ODQtMGEwZjRmN2ZmY2ZhIiwibmFtZSI6IlN5bHZhaW4gUkVEIiwicmNJZCI6IjBmZmY3YTdjLTIyMDAtNGIzNC04NDM1LTYwZWE5ODA3ZWQyZiIsInByZWZlcnJlZF91c2VybmFtZSI6InN5bHZhaW5AeW9wbWFpbC5jb20iLCJnaXZlbl9uYW1lIjoiU3lsdmFpbiIsImZhbWlseV9uYW1lIjoiUkVEIiwiaXNQcm8iOnRydWUsImVtYWlsIjoic3lsdmFpbkB5b3BtYWlsLmNvbSIsImNpdmlsaXRlIjoiMSJ9.UVMrZP28gjO9PDBauNSYIouSr8L0gGA8tEVVXp-gpZmv8W1OqP6VqvzqMFRfC_UcegFFt_ndtNn-sQNpfQzqng"