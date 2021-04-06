package com.intermarche.moninter.data.network

import com.google.common.truth.Expect
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.LatLon
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.Store.Address
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.atMost
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class IntermarcheOnlinePreferencesTest {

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

    private fun failingStorage(): PreferencesStorage {
        return mock<PreferencesStorage>().apply {
            given(get(any())).willThrow(RuntimeException("Error for test."))
        }
    }

    @Test
    fun should_remove_account_profile_and_loyalty_store_when_parsing_account_failed() {
        val alwaysFailStorage = failingStorage()

        //given
        val onlinePreferences = IntermarcheOnlinePreferences(alwaysFailStorage, Gson())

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
        val alwaysFailStorage = failingStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(alwaysFailStorage, Gson())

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
        val alwaysFailStorage = failingStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(alwaysFailStorage, Gson())

        //when
        val account = onlinePreferences.getLoyaltyStore()

        //then
        expect.that(account).isNull()
        expect.that(onlinePreferences.containsLoyaltyStore()).isFalse()
    }

    @Test
    fun should_get_null_auth_profile_when_storage_fails() {
        val alwaysFailStorage = failingStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(alwaysFailStorage, Gson())
        Truth.assertThat(onlinePreferences.getAuthProfile()).isNull()
    }

    @Test
    fun should_get_null_account_when_storage_fails() {
        val alwaysFailStorage = failingStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(alwaysFailStorage, Gson())
        Truth.assertThat(onlinePreferences.getAccount()).isNull()
    }

    @Test
    fun should_get_null_loyalty_store_when_storage_fails() {
        val alwaysFailStorage = failingStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(alwaysFailStorage, Gson())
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
                                                tradeNameLabel = "",
                                                exceptionalDates = null)


    open class MemoryPreferenceStorage : PreferencesStorage {
        override fun save(key: String, value: Boolean) {
            memoryStorageMap[key] = value.toString()
        }

        override fun getBoolean(key: String, default: Boolean): Boolean {
            return memoryStorageMap[key]?.toBoolean() ?: default
        }

        override fun getLong(key: String): Long {
            return memoryStorageMap[key]?.toLong() ?: 0

        }

        override fun save(key: String, value: Long) {
            memoryStorageMap[key] = value.toString()

        }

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

        override fun clear() {
            memoryStorageMap.clear()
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
                .assertValueAt(1) { it.isPresent && it.get() == account }
    }

    @Test
    fun should_observe_empty_when_nothing_was_saved_ever() {
        // Given
        val preferenceStorage = MemoryPreferenceStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(preferenceStorage, Gson())

        // When
        val test = onlinePreferences.observeAccount().test()

        // Then
        test.assertValueCount(1)
                .assertValueAt(0) { !it.isPresent }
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

    @Test
    fun should_only_use_deserialization_once_when_result_is_already_in_memory() {
        // Given
        val preferenceStorage = mock<PreferencesStorage>()
        val gson = Gson()
        val onlinePreferences = IntermarcheOnlinePreferences(preferenceStorage, gson)
        given(preferenceStorage.get(any())).willReturn(gson.toJson(account))

        // When
        val accounts = (1..10).toList().map { onlinePreferences.getAccount() }

        // Then
        assertThat(accounts.distinct()).hasSize(1)
        assertThat(accounts[0]).isEqualTo(account)
        verify(preferenceStorage, atMost(1)).get(any())
    }

    @Test
    fun should_not_use_deserialization_when_result_is_recently_saved_in_memory() {
        // Given
        val preferenceStorage = mock<MemoryPreferenceStorage>()
        val onlinePreferences = IntermarcheOnlinePreferences(preferenceStorage, Gson())

        // When
        onlinePreferences.saveAccount(account)
        val accounts = (1..10).toList().map { onlinePreferences.getAccount() }

        // Then
        assertThat(accounts.distinct()).hasSize(1)
        assertThat(accounts[0]).isEqualTo(account)
        verify(preferenceStorage, never()).get(any())
    }

    @Test
    fun should_have_two_animations_when_two_activited() {
        val preferenceStorage = MemoryPreferenceStorage()
        preferenceStorage.save("animation_consent_key", "1309")
        val onlinePreferences = IntermarcheOnlinePreferences(preferenceStorage, Gson())
        //when
        onlinePreferences.saveConsentAnimation(animationId = 1203, accepted = true)
        // Then
        assertThat(preferenceStorage.get("animation_consent_key")).isEqualTo("1309.1203")
        assertThat(onlinePreferences.getAnimationAcceptedId()).containsExactly(1203, 1309)
    }

    @Test
    fun should_have_one_animations_when_remove_one_from_two() {
        val preferenceStorage = MemoryPreferenceStorage()
        preferenceStorage.save("animation_consent_key", "1309")
        val onlinePreferences = IntermarcheOnlinePreferences(preferenceStorage, Gson())
        //when
        onlinePreferences.saveConsentAnimation(animationId = 1203, accepted = true)
        onlinePreferences.saveConsentAnimation(animationId = 1309, accepted = false)
        // Then
        assertThat(preferenceStorage.get("animation_consent_key")).isEqualTo("1203")
        assertThat(onlinePreferences.getAnimationAcceptedId()).containsExactly(1203)
    }

    @Test
    fun should_have_one_occurence_of_product_id_when_add_to_stock_changed() {
        val preferencesStorage = MemoryPreferenceStorage()
        preferencesStorage.save("stock_changed", "123123")
        val onlinePreferences = IntermarcheOnlinePreferences(preferencesStorage, Gson())
        //when
        onlinePreferences.saveStockChanged(listOf("123123"))
        //Then
        Truth.assertThat(preferencesStorage.get("stock_changed")).isEqualTo("123123")
    }

    @Test
    fun should_remove_stock_change_when_read_from_local() {
        val preferencesStorage = MemoryPreferenceStorage()
        preferencesStorage.save("stock_changed", "123123")
        val onlinePreferences = IntermarcheOnlinePreferences(preferencesStorage, Gson())

        //when

        onlinePreferences.getStockChanged()

        //Then
        assertThat(preferencesStorage.get("stock_changed")).isEqualTo(null)

    }

    @Test
    fun should_save_list_of_stock_changed_when_add_to_stock_cahnged() {
        val preferencesStorage = MemoryPreferenceStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(preferencesStorage, Gson())
        //when
        onlinePreferences.saveStockChanged(listOf("123123", "123123", "124124", "125125"))
        //Then
        Truth.assertThat(preferencesStorage.get("stock_changed")).isEqualTo("123123.124124.125125")
        Truth.assertThat(onlinePreferences.getStockChanged()).isEqualTo(listOf("123123", "124124", "125125"))
    }

    @Test
    fun should_hide_home_remote_item(){
        val preferencesStorage = MemoryPreferenceStorage()
        val onlinePreferences = IntermarcheOnlinePreferences(preferencesStorage, Gson())
        //when
        onlinePreferences.hideHomeRemoteRow(1)
        onlinePreferences.hideHomeRemoteRow(2)
        //then

        Truth.assertThat(preferencesStorage.get("home_remote_row_key")).isEqualTo("1::2")
        Truth.assertThat(onlinePreferences.isHomeRemoteRowHide(1)).isEqualTo(true)
        Truth.assertThat(onlinePreferences.isHomeRemoteRowHide(2)).isEqualTo(true)
        Truth.assertThat(onlinePreferences.isHomeRemoteRowHide(3)).isEqualTo(false)
    }
}
