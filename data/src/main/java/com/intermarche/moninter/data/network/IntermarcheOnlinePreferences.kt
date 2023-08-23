package com.intermarche.moninter.data.network

import com.google.gson.Gson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.PreferencesStorage
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatus
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.utils.Optional
import com.intermarche.moninter.utils.empty
import com.intermarche.moninter.utils.some
import io.reactivex.Observable
import io.reactivex.subjects.BehaviorSubject
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.onStart

@OptIn(DelicateCoroutinesApi::class)
class IntermarcheOnlinePreferences(
    private val preferencesStorage: PreferencesStorage,
    private val gson: Gson,
    private val exceptionReporter: ExceptionReporter,
    val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : OnlinePreferences {

    companion object {
        private const val LOYALTY_STORE_KEY = "loyalty_selected_store"
        private const val AUTH_PROFILE_KEY = "auth_profile"
        private const val AUTH_PROVIDER_KEY = "auth_provider"
        private const val USER_ACCOUNT_KEY = "user_account"
        private const val ANIMATION_CONSENT_KEY = "animation_consent_key"
        private const val ANIMATION_CONSENT_KEY_DELIMITER = "."
        private const val STOCK_CHANGED_KEY = "stock_changed"
        private const val STOCK_CHANGED_DELIMITER = "."
        private const val SMART_CONSO_ON_BOARDING_KEY = "smart_conso_on_boarding_key"
        private const val SMART_CONSO_CONSET_SHOWED_KEY = "smart_conso_conset_showed_key"
        private const val HOME_REMOTE_ROW_KEY = "home_remote_row_key"
    }

    private var loyaltyStoreSaveObservable = PublishSubject.create<StoreStatus>()
    private val _accountIdFlow: MutableSharedFlow<String?> =
        MutableSharedFlow(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    override fun getAuthProfile(): AuthProfile? {
        synchronized(this) {
            return kotlin.runCatching {
                val authProfile = preferencesStorage.get(AUTH_PROFILE_KEY)
                authProfile?.let { gson.fromJson(it, AuthProfile::class.java) }
            }.onFailure {
                exceptionReporter.reportException(FailedGettingAuthProfile(it))
                signOut()
            }.getOrNull()
        }
    }

    override fun saveAuthProfile(authProfile: AuthProfile) {
        synchronized(this) {
            preferencesStorage.save(AUTH_PROFILE_KEY, gson.toJson(authProfile))
        }
        _accountIdFlow.tryEmit(authProfile.accountId)
    }

    override fun removeAuthProfile() {
        synchronized(this) {
            preferencesStorage.remove(AUTH_PROFILE_KEY)
        }
        _accountIdFlow.tryEmit(null)
    }

    override fun containsAuthProfile(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(AUTH_PROFILE_KEY)
        }
    }

    override fun observeAccountId(): Flow<String?> {
        return _accountIdFlow.onStart {
            val authProfile = getAuthProfile()
            emit(authProfile?.accountId)
        }.distinctUntilChanged()
    }

    private val accountObservable = BehaviorSubject.create<Optional<Account>>()

    override fun saveAccount(account: Account) {
        accountObservable.onNext(some(account))
        synchronized(this) {
            preferencesStorage.save(USER_ACCOUNT_KEY, gson.toJson(account))
        }
    }

    override fun getAccount(): Account? {
        if (accountObservable.hasValue()) {
            return accountObservable.value?.value
        }
        synchronized(this) {
            return try {
                val storeJson = preferencesStorage.get(USER_ACCOUNT_KEY)
                storeJson?.let { gson.fromJson(it, Account::class.java) }?.also { account ->
                    accountObservable.onNext(some(account))
                }
            } catch (e: Exception) {
                signOut()
                null
            }
        }
    }

    override fun observeAccount(distinctUntilChange: Boolean): Observable<Optional<Account>> {
        val observable = accountObservable
            .startWith(Observable.just(Optional(getAccount())))
        return if (distinctUntilChange) observable.distinctUntilChanged() else observable
    }

    private fun signOut() {
        removeAccount()
        removeAuthProfile()
        removeLoyaltyStore()
    }

    override fun removeAccount() {
        accountObservable.onNext(empty())
        synchronized(this) {
            preferencesStorage.remove(USER_ACCOUNT_KEY)
        }
    }

    override fun containsAccount(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(USER_ACCOUNT_KEY)
        }
    }

    override fun deleteLoyaltyCardFromLocalAccount() {
        synchronized(this) {
            getAccount()?.let {
                saveAccount(it.copy(loyaltyCard = null))
            }
        }
    }

    override fun saveLoyaltyCard(cardNumber: String) {
        synchronized(this) {
            getAccount()?.let {
                saveAccount(it.copy(loyaltyCard = Account.LoyaltyCard(cardNumber, it.storeId)))
            }
        }
    }

    override fun saveLoyaltyStore(store: Store) {
        synchronized(this) {
            preferencesStorage.save(LOYALTY_STORE_KEY, gson.toJson(store))
            loyaltyStoreSaveObservable.onNext(StorePresent(store))
        }
    }

    override fun getLoyaltyStore(): Store? {
        synchronized(this) {
            return try {
                val storeJson = preferencesStorage.get(LOYALTY_STORE_KEY)
                storeJson?.let { gson.fromJson(it, Store::class.java) }
            } catch (e: Exception) {
                removeLoyaltyStore()
                null
            }
        }
    }

    override fun removeLoyaltyStore() {
        synchronized(this) {
            preferencesStorage.remove(LOYALTY_STORE_KEY)
            loyaltyStoreSaveObservable.onNext(StoreStatusUnknown(Exception("Store removed")))
        }
    }

    override fun containsLoyaltyStore(): Boolean {
        synchronized(this) {
            return preferencesStorage.contains(LOYALTY_STORE_KEY)
        }
    }

    override fun observeLoyaltyStore(): Observable<StoreStatus> {
        return loyaltyStoreSaveObservable
    }

    override fun isAnimationConsentAccepted(animationId: Int): Boolean {
        val savedValue = preferencesStorage.get(ANIMATION_CONSENT_KEY)
        return if (savedValue.isNullOrEmpty()) {
            false
        } else {
            return savedValue.split(ANIMATION_CONSENT_KEY_DELIMITER).any {
                it == animationId.toString()
            }
        }
    }

    override fun saveConsentAnimation(animationId: Int, accepted: Boolean) {
        val savedValue = preferencesStorage.get(ANIMATION_CONSENT_KEY)
        val newValue = animationId.toString()
        val filterValues = savedValue?.split(ANIMATION_CONSENT_KEY_DELIMITER)?.filter {
            it != newValue
        }
        if (accepted) {
            if (savedValue.isNullOrEmpty()) {
                preferencesStorage.save(ANIMATION_CONSENT_KEY, newValue)
            } else {
                preferencesStorage.save(
                    ANIMATION_CONSENT_KEY,
                    filterValues?.joinToString(separator = ANIMATION_CONSENT_KEY_DELIMITER) + "$ANIMATION_CONSENT_KEY_DELIMITER$newValue",
                )
            }
        } else {
            preferencesStorage.save(
                ANIMATION_CONSENT_KEY,
                filterValues?.joinToString(separator = ANIMATION_CONSENT_KEY_DELIMITER)
                    ?: "",
            )
        }
    }

    override fun removeConsentAnimation() {
        preferencesStorage.remove(ANIMATION_CONSENT_KEY)
    }

    override fun getAnimationAcceptedId(): List<Int>? {
        return preferencesStorage.get(ANIMATION_CONSENT_KEY)?.let { localAnimationsId ->
            return if (localAnimationsId.isEmpty()) {
                emptyList()
            } else {
                localAnimationsId.split(ANIMATION_CONSENT_KEY_DELIMITER).map {
                    it.toInt()
                }
            }
        }
    }

    override fun saveStockChanged(productIds: List<String>) {
        if (productIds.isNotEmpty()) {
            val distinctProductId = productIds.distinct()
            val savedValue = preferencesStorage.get(STOCK_CHANGED_KEY) ?: ""
            val savedProductIds = if (savedValue.isEmpty()) {
                mutableListOf()
            } else {
                savedValue.split(
                    STOCK_CHANGED_DELIMITER,
                ).toMutableList()
            }
            savedProductIds.addAll(distinctProductId.filterNot { it in savedProductIds })
            preferencesStorage.save(
                STOCK_CHANGED_KEY,
                savedProductIds.joinToString(STOCK_CHANGED_DELIMITER),
            )
        }
    }

    override fun getStockChanged(): List<String> {
        val savedValue = preferencesStorage.get(STOCK_CHANGED_KEY) ?: ""
        removeStockChanged()
        return when {
            savedValue.isEmpty() -> emptyList()
            savedValue.contains(STOCK_CHANGED_DELIMITER) -> {
                savedValue.split(STOCK_CHANGED_DELIMITER)
            }
            else -> listOf(savedValue)
        }
    }

    override fun removeStockChanged() {
        preferencesStorage.remove(STOCK_CHANGED_KEY)
    }

    override fun isSmartConsoQuestionnaireOnBoardingShowed(): Boolean {
        return preferencesStorage.getBoolean(SMART_CONSO_ON_BOARDING_KEY)
    }

    override fun onSmartConsoQuestionnaireOnBoardingShowed() {
        preferencesStorage.save(SMART_CONSO_ON_BOARDING_KEY, true)
    }

    override fun isSmartConsoConsetShowed(): Boolean {
        return preferencesStorage.getBoolean(SMART_CONSO_CONSET_SHOWED_KEY)
    }

    override fun onSmartConsoConsetShowed() {
        preferencesStorage.save(SMART_CONSO_CONSET_SHOWED_KEY, true)
    }

    override fun isHomeRemoteRowHide(id: Int): Boolean {
        val storedValues = preferencesStorage.get(HOME_REMOTE_ROW_KEY) ?: ""
        return if (storedValues.isBlank()) {
            false
        } else {
            id in storedValues.split("::")
                .map { Integer.parseInt(it) }
        }
    }

    override fun hideHomeRemoteRow(id: Int) {
        val storedValues = preferencesStorage.get(HOME_REMOTE_ROW_KEY) ?: ""
        val idsHidden: MutableList<Int> = mutableListOf()
        if (storedValues.isNotBlank()) {
            idsHidden.addAll(storedValues.split("::").map { Integer.parseInt(it) })
        }
        if (id !in idsHidden) {
            idsHidden.add(id)
        }

        preferencesStorage.save(HOME_REMOTE_ROW_KEY, idsHidden.joinToString("::"))
    }

    override fun clearSmartConsoPrefences() {
        preferencesStorage.remove(SMART_CONSO_ON_BOARDING_KEY)
        preferencesStorage.remove(SMART_CONSO_CONSET_SHOWED_KEY)
    }

    override fun reset() {
        accountObservable.onNext(empty())
        loyaltyStoreSaveObservable = PublishSubject.create<StoreStatus>()
    }

    override fun saveAuthProvider(provider: String) {
        preferencesStorage.save(AUTH_PROVIDER_KEY, provider)
    }

    override fun getAuthProvider(): String? = preferencesStorage.get(AUTH_PROVIDER_KEY)

    override fun resetAuthProvider() {
        preferencesStorage.remove(AUTH_PROVIDER_KEY)
    }
}

class FailedGettingAuthProfile(throwable: Throwable) : Exception(throwable)
