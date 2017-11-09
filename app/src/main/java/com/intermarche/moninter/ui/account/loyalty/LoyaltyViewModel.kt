package com.intermarche.moninter.ui.account.loyalty

import com.google.android.gms.vision.barcode.Barcode
import com.intermarche.moninter.data.network.account.AccountRequestBuilder
import com.intermarche.moninter.data.network.account.AccountService
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.domain.account.isMobilePhone
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyFormModel.OptinValue
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Scheduler
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import org.threeten.bp.LocalDate

class LoyaltyViewModel(private val accountService: AccountService,
                       private val userProfile: UserProfile,
                       val form: LoyaltyFormModel,
                       val barcodeEmitter: PublishSubject<Barcode>,
                       val countries: List<Country>,
                       val genders: List<Gender>,
                       val optinValues: List<OptinValue>,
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

    fun observePreferredStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(userProfile.getLoyaltyStore()!!) }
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

    fun identifyCard(): Completable {
        val account = AccountRequestBuilder.createAccount {
            lastName = form.lastName
            firstName = form.firstName
            birthDate = form.birthDate
            loyaltyCardNumber = form.loyaltyCardNumber
        }
        return accountService.identifyCard(userProfile.getAuthProfile()?.accountId!!, account)
    }

    fun userHasCardNumber(): Boolean {
        return userProfile.hasLoyaltyCard()
    }

    fun isLoyaltyPending(): Boolean {
        return userProfile.isLoyaltyPending()
    }

    fun isAccountMinimal() : Boolean {
        return userProfile.getAccount()!!.address == null
    }

    class LoyaltyFormModel(private val defaultCountry: Country?) {
        var loyaltyStoreId: String? = null
        var gender: Gender? = null
        var firstName: String? = null
        var lastName: String? = null
        var birthDate: String? = null
        var email: String? = null
        var password: String? = null
        var address: String? = null
        var sublocality: String? = null
        var building: String? = null
        var postCode: String? = null
        var city: String? = null
        var country: Country? = defaultCountry
            set(value) {
                field = value ?: defaultCountry
            }
        var phone: String? = null
        var optinEmail: OptinValue? = null
        var optinSms: OptinValue? = null
        var optinMail: OptinValue? = null
        var optinShareDetails: OptinValue? = null
        var loyaltyCardNumber: String? = null

        data class OptinValue(val value: Boolean, val label: String) {
            override fun toString() = label
        }
    }

    fun getLoyaltyStore(): Store {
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