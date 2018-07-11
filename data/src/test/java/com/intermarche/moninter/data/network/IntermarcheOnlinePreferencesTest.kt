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
                                  loyaltyCard = null,
                                  driveStoreId = null)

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

        override fun getSet(key: String): Set<String> {
            return memoryStorageMap[key]?.split(",")?.toSet() ?: emptySet()
        }

        override fun addToSet(key: String, value: String) {
            memoryStorageMap[key] = (getSet(key) + value).joinToString(",")
        }

    }


    @Test
    fun should_observe_account_when_it_was_changed() {
        // Given
        val preferenceStorage = MemoryPreferenceStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(preferenceStorage, Gson())
        val test = onlinePreferences.observeAccount().test()

        // When
        onlinePreferences.saveAccount(account)

        // Then
        test.assertValueCount(2)
                .assertValueAt(0) { !it.isPresent }
                .assertValueAt(1) { it.value === account }
    }

    @Test
    fun should_observe_latest_account_when_it_was_already_present() {
        // Given
        val preferenceStorage = MemoryPreferenceStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(preferenceStorage, Gson())
        onlinePreferences.saveAccount(account)

        // When
        val test = onlinePreferences.observeAccount().test()

        // Then
        test.assertValueCount(1)
                .assertValueAt(0) { it.value == account }
    }

    @Test
    fun should_observe_account_when_it_was_deleted() {
        // Given
        val preferenceStorage = MemoryPreferenceStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(preferenceStorage, Gson())

        onlinePreferences.saveAccount(account)
        val beforeRemove = onlinePreferences.observeAccount().test()

        // When
        onlinePreferences.saveAccount(account.copy(email = "myNewEmail@yopmail.com"))
        onlinePreferences.removeAccount()

        val afterRemove = onlinePreferences.observeAccount().test()

        // Then
        beforeRemove.assertValueCount(3)
                .assertValueAt(0) { it.value == account }
                .assertValueAt(1) { it.value?.email == "myNewEmail@yopmail.com" }
                .assertValueAt(2) { !it.isPresent }
        afterRemove.assertValueCount(1)
                .assertValueAt(0) { !it.isPresent }
    }
}
