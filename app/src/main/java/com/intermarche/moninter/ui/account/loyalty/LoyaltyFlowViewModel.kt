package com.intermarche.moninter.ui.account.loyalty

import com.google.android.gms.vision.barcode.Barcode
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.AccountRequestBuilder
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.isMobilePhone
import com.intermarche.moninter.domain.loyalty.Quadruplet
import com.intermarche.moninter.domain.loyalty.VerifyLoyaltyCardUseCase
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendLoyaltyTermsConfirmed
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.account.signup.FullFormModel
import com.intermarche.moninter.utils.toLocalDate
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.LocalDate
import org.threeten.bp.format.DateTimeFormatter

class LoyaltyFlowViewModel(private val accountService: AccountService,
                           private val verifyLoyaltyCardUseCase: VerifyLoyaltyCardUseCase,
                           private val userProfile: UserProfile,
                           val termsOfServiceApi: TermsOfServiceApi,
                           val urlEnvConfig: UrlEnvConfig,
                           val form: FullFormModel,
                           val barcodeEmitter: PublishSubject<Barcode>,
                           val storesManager: UserStoresManager,
                           var shouldResetLoyaltyFlow: Boolean,
                           val tagManager: TagManager) {

    enum class FlowType {
        CREATION,
        LINKING
    }

    var flowType: FlowType = FlowType.CREATION

    val legalSubscriptionBirthDate: LocalDate = LocalDate.now().minusYears(18)

    init {
        userProfile.getAccount()?.let { account ->
            form.apply {
                lastName = account.lastName
                firstName = account.firstName
                birthDate = account.birthDate
                gender = account.gender
                account.address?.let {
                    address = it.address
                    building = it.building
                    sublocality = it.sublocality
                    postCode = it.zipCode
                    city = it.city
                    country = it.country
                }
                email = account.email
                phone = account.cellPhone ?: account.phone
            }
        }

    }

    fun observeBarcode(scheduler: Scheduler = ItmSchedulers.io()): Observable<Barcode> {
        return barcodeEmitter
                .distinctUntilChanged()
                .subscribeOn(scheduler)
                .onErrorResumeNext(Observable.empty<Barcode>())
    }

    fun observeLoyaltyStore(): Single<Store> = getOrCreateLoyaltyStore()

    fun observeTermsOfService(): Single<String> {
        return termsOfServiceApi.getTermsOfService(urlEnvConfig.termsOfServiceUrl).map { it.termsOfService.termsOfServiceRaw }
    }

    fun updateAccountWithLoyaltyInfo(): Completable {
        val userAccount = userProfile.getAccount()
        tagManager.sendLoyaltyTermsConfirmed()
        val account = AccountRequestBuilder.createAccount {

            isCreatingLoyaltyCard = flowType == CREATION
            loyaltyCardNumber = form.loyaltyCardNumber
            loyaltyStoreId = form.loyaltyStoreId

            gender = form.gender orAccountValue userAccount?.gender
            firstName = form.firstName orAccountValue userAccount?.firstName
            lastName = form.lastName orAccountValue userAccount?.lastName
            birthDate = form.birthDate orAccountValue userAccount?.birthDate
            email = form.email orAccountValue userAccount?.email
            password = form.password orAccountValue userAccount?.password
            address = form.address orAccountValue userAccount?.address?.address
            sublocality = form.sublocality orAccountValue userAccount?.address?.sublocality
            building = form.building orAccountValue userAccount?.address?.building
            postCode = form.postCode orAccountValue userAccount?.address?.zipCode
            city = form.city orAccountValue userAccount?.address?.city
            country = form.country orAccountValue userAccount?.address?.country

            form.phone?.let {
                if (it.isMobilePhone(form.country)) {
                    cellPhone = it orAccountValue userAccount?.cellPhone
                } else {
                    phone = it orAccountValue userAccount?.phone
                }
            }

            optins {
                mail = form.optinMail?.value ?: false orAccountValue userAccount?.optins?.mail
                sms = form.optinSms?.value ?: false orAccountValue userAccount?.optins?.sms
                email = form.optinEmail?.value ?: false orAccountValue userAccount?.optins?.email
                shareDetails = form.optinShareDetails?.value ?: false orAccountValue userAccount?.optins?.shareDetails
            }
        }
        return accountService.updateAccount(userProfile.getAuthProfile()?.accountId!!, account)
    }

    fun verifyLoyaltyCard(): Completable {
        return verifyLoyaltyCardUseCase.execute(quadruplet(form))
    }

    fun userHasCardNumber(): Boolean {
        return userProfile.hasLoyaltyCard()
    }

    fun isLoyaltyPending(): Boolean {
        return userProfile.isLoyaltyPending()
    }

    fun isAccountMinimal(): Boolean {
        return userProfile.getAccount()!!.address == null
    }

    private fun getOrCreateLoyaltyStore(): Single<Store> {
        return userProfile.getLoyaltyStore()?.let { Single.just(it) }
                ?: storesManager.getStoreOrError().doOnSuccess { userProfile.saveLoyaltyStore(it) }
    }

    fun getLoyaltyCardNumber(): String? {
        return userProfile.getAccount()!!.loyaltyCard?.cardNumber
    }

    fun getUserEmail(): String {
        return userProfile.getAccount()!!.email!!
    }
}

/**
 * Choose an appropriate value to update, depending on the current state of :
 * <ul>
 *     <li>Current account value</li>
 *     <li>User form value</li>
 *     <li>
 * </ul>
 */
private infix fun <T> T?.orAccountValue(accountCurrentValue: T?): T? = when {
    this == null -> null
    accountCurrentValue == null -> this
    this != accountCurrentValue -> this
    else -> null
}


private val BIRTH_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy")

internal fun quadruplet(form: FullFormModel) = Quadruplet(form.loyaltyCardNumber!!,
                                                          form.firstName!!,
                                                          form.lastName!!,
                                                          form.birthDate!!.toLocalDate(BIRTH_DATE_FORMATTER))
