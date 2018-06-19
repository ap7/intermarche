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
import com.intermarche.moninter.ext.rx.ItmSchedulers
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
                           var shouldResetLoyaltyFlow: Boolean) {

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

    fun observeLoyaltyStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(getLoyaltyStore()) }
    }

    fun observeTermsOfService(): Single<String> {
        return termsOfServiceApi.getTermsOfService(urlEnvConfig.termsOfServiceUrl).map { it.termsOfService.termsOfServiceRaw }
    }

    fun updateAccountWithLoyaltyInfo(): Completable {
        val account = AccountRequestBuilder.createAccount {

            isCreatingLoyaltyCard = flowType == CREATION
            loyaltyCardNumber = form.loyaltyCardNumber
            loyaltyStoreId = form.loyaltyStoreId
            gender = form.gender
            firstName = form.firstName
            lastName = form.lastName
            birthDate = form.birthDate
            email = form.email
            password = form.password
            address = form.address
            sublocality = form.sublocality
            building = form.building
            postCode = form.postCode
            city = form.city
            country = form.country

            form.phone?.let {
                if (it.isMobilePhone(form.country)) {
                    cellPhone = it
                } else {
                    phone = it
                }
            }

            optins {
                mail = form.optinMail?.value ?: false
                sms = form.optinSms?.value ?: false
                email = form.optinEmail?.value ?: false
                shareDetails = form.optinShareDetails?.value ?: false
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

    private fun getLoyaltyStore(): Store {
        return if (userProfile.containsLoyaltyStore()) {
            userProfile.getLoyaltyStore()!!
        } else {
            userProfile.saveLoyaltyStore(userProfile.getDriveStore()!!)
            userProfile.getDriveStore()!!
        }
    }

    fun getLoyaltyCardNumber(): String? {
        return userProfile.getAccount()!!.loyaltyCard?.cardNumber
    }

    fun getUserEmail(): String {
        return userProfile.getAccount()!!.email!!
    }
}

private val BIRTH_DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy")

internal fun quadruplet(form: FullFormModel) = Quadruplet(form.loyaltyCardNumber!!,
                                                          form.firstName!!,
                                                          form.lastName!!,
                                                          form.birthDate!!.toLocalDate(BIRTH_DATE_FORMATTER))
