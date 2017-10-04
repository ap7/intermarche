package com.intermarche.moninter.ui.account.loyalty

import com.intermarche.moninter.data.UserProfile
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.data.account.Account.Gender
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyCreationFormModel.OptinValue
import io.reactivex.Single
import org.threeten.bp.LocalDate

class LoyaltyViewModel(private val userProfile: UserProfile,
                       val form: LoyaltyCreationFormModel,
                       val countries: List<Country>,
                       val genders: List<Gender>,
                       val optinValues: List<OptinValue>,
                       var shouldResetLoyaltyFlow: Boolean) {

    init {
        userProfile.getAccount()?.let { account ->
            form.apply {
                lastName = account.lastName
                firstName = account.firstName
                birthDate = account.birthdate
                gender = account.gender
                address = account.address
                building = account.building
                sublocality = account.sublocality
                postCode = account.postCode
                city = account.city
                country = account.country
                email = account.email
                phone = account.cellPhone ?: account.phone
            }
        }
    }

    fun observePreferredStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(userProfile.getLoyaltyStore()!!) }
    }

    fun getLegalSubscriptionBirthDate(): LocalDate {
        return LocalDate.now().minusYears(18)
    }

    class LoyaltyCreationFormModel(private val defaultCountry: Country?) {
        var storeId: String? = null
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

        data class OptinValue(val value: Boolean, val label: String) {
            override fun toString() = label
        }
    }
}