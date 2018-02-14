package com.intermarche.moninter.data.network.account

import com.google.gson.Gson
import com.intermarche.moninter.data.local.AuthStateManager
import com.intermarche.moninter.data.network.cart.NetworkShoppingCartSyncer
import com.intermarche.moninter.data.network.store.StoreApi
import com.intermarche.moninter.data.network.store.StoreDetailsJson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.once
import io.reactivex.Single
import net.openid.appauth.AuthState
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ItmConnectServiceTest {

    @Mock lateinit var accountService: AccountService
    @Mock lateinit var storeApi: StoreApi
    @Mock lateinit var onlinePreferences: OnlinePreferences
    @Mock lateinit var userProfile: UserProfile
    @Mock lateinit var authStateManager: AuthStateManager
    @Mock lateinit var currentState: AuthState
    @Mock lateinit var syncer: NetworkShoppingCartSyncer
    val gson = Gson()

    lateinit var itmConnectService: ItmConnectService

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
                                  storeId = "01234",
                                  isLoyaltyPending = false,
                                  loyaltyCard = null)

    @Before
    fun before() {
        MockitoAnnotations.initMocks(this)

        given(authStateManager.currentState).willReturn(currentState)
        given(currentState.accessToken).willReturn(ACCESS_TOKEN)

        itmConnectService = ItmConnectService(accountService = accountService,
                                              storeApi = storeApi,
                                              onlinePreferences = onlinePreferences,
                                              userProfile = userProfile,
                                              syncer = syncer,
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
    fun should_trigger_sync_when_get_account_success() {
        //given
        given(accountService.getAccount(any())).willReturn(Single.create { emitter -> emitter.onSuccess(any()) })
        //when
        itmConnectService.loadUserInfo().test()
        //then
        Mockito.verify(syncer, once()).sync()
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
        Mockito.verify(userProfile, once()).saveDriveStore(any())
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
}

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
