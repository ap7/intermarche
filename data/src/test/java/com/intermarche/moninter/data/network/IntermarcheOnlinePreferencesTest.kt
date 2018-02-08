package com.intermarche.moninter.data.network

import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.google.gson.Gson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class IntermarcheOnlinePreferencesTest {

    lateinit private var onlinePreferences: OnlinePreferences
    lateinit private var preferenceStorage: MemoryPreferenceStorage

    @Rule
    @JvmField
    val expect: Expect = Expect.create()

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
                                  storeId = null,
                                  isLoyaltyPending = false,
                                  loyaltyCard = null)

    private val authProfile = AuthProfile(accessToken = "fakeAccessToken",
                                          accountId = "fakeAccountId")

    private val loyaltyStore = mockedStore("fakeId")

    @Before
    fun before() {
        preferenceStorage = object : MemoryPreferenceStorage() {
            override fun get(key: String): String? {
                throw Exception()
            }
        }
        onlinePreferences = IntermarcheOnlinePreferences(preferenceStorage, Gson())
    }


    @Test
    fun should_remove_account_profile_and_loyalty_store_when_parsing_account_failed() {

        //given
        onlinePreferences.apply {
            saveAuthProfile(authProfile)
            saveLoyaltyStore(loyaltyStore)
            saveAccount(account)
        }

        //when
        val account = onlinePreferences.getAccount()

        //then
        expect.that(account).isNull()
        expect.that(onlinePreferences.containsAccount()).isFalse()
        expect.that(onlinePreferences.containsAuthProfile()).isFalse()
        expect.that(onlinePreferences.containsLoyaltyStore()).isFalse()
    }

    @Test
    fun should_remove_account_profile_and_loyalty_store_when_parsing_profile_failed() {

        //given
        onlinePreferences.apply {
            saveAuthProfile(authProfile)
            saveLoyaltyStore(loyaltyStore)
            saveAccount(account)
        }

        //when
        val account = onlinePreferences.getAuthProfile()

        //then
        expect.that(account).isNull()
        expect.that(onlinePreferences.containsAccount()).isFalse()
        expect.that(onlinePreferences.containsAuthProfile()).isFalse()
        expect.that(onlinePreferences.containsLoyaltyStore()).isFalse()
    }

    @Test
    fun should_remove_loyalty_store_when_parsing_store_failed() {

        //given
        onlinePreferences.saveLoyaltyStore(loyaltyStore)

        //when
        val account = onlinePreferences.getLoyaltyStore()

        //then
        expect.that(account).isNull()
        expect.that(onlinePreferences.containsLoyaltyStore()).isFalse()
    }

    @Test
    fun should_get_null_auth_profile() {
        Truth.assertThat(onlinePreferences.getAuthProfile()).isNull()
    }

    @Test
    fun should_get_null_account() {
        Truth.assertThat(onlinePreferences.getAccount()).isNull()
    }

    @Test
    fun should_get_null_loyalty_store() {
        Truth.assertThat(onlinePreferences.getLoyaltyStore()).isNull()
    }

    private fun mockedStore(id: String) = Store(id = id,
                                                address = Address(address = "",
                                                                  additionalAddress = null,
                                                                  latLon = LatLon(0.0, 0.0),
                                                                  postCode = null,
                                                                  region = null,
                                                                  townLabel = ""),
                                                contact = null,
                                                distance = 1234,
                                                eCommerceServices = emptyList(),
                                                modelLabel = "",
                                                openingDays = emptyList(),
                                                services = emptyList(),
                                                tradeNameLabel = "")


    open class MemoryPreferenceStorage : PreferencesStorage {

        private var memoryStorageMap: MutableMap<String, String> = mutableMapOf()

        override fun contains(key: String): Boolean {
            return memoryStorageMap.containsKey(key)
        }

        override fun get(key: String): String? {
            return memoryStorageMap.get(key)
        }

        override fun save(key: String, value: String) {
            memoryStorageMap.put(key, value)
        }

        override fun remove(key: String) {
            memoryStorageMap.remove(key)
        }
    }

}
