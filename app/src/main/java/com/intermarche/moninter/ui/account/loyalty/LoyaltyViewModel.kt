package com.intermarche.moninter.ui.account.loyalty

import com.intermarche.moninter.data.UserProfile
import com.intermarche.moninter.data.account.Account.Country
import com.intermarche.moninter.data.account.Account.Gender
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.ui.account.loyalty.LoyaltyViewModel.LoyaltyCreationFormModel.OptinValue
import io.reactivex.Single
import java.util.Calendar

class LoyaltyViewModel(private val userProfile: UserProfile,
                       val form: LoyaltyCreationFormModel,
                       val countries: List<Country>,
                       val genders: List<Gender>,
                       val optinValues: List<OptinValue>,
                       var shouldResetLoyaltyFlow: Boolean) {

    init {
        userProfile.getAccount()?.apply {
            form.also {
                it.lastName = lastName
                it.firstName = firstName
                it.birthDate = birthdate
                it.gender = gender
                it.address = address
                it.building = building
                it.sublocality = sublocality
                it.postCode = postCode
                it.city = city
                it.country = country
                it.email = email
                it.phone = cellPhone ?: phone
            }
        }
    }

    fun observePreferredStore(): Single<Store> {
        return Single.create { emitter -> emitter.onSuccess(userProfile.getLoyaltyStore()!!) }
    }

    fun getLegalSubscriptionCalendar(): Calendar {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, get(Calendar.YEAR) - 18)
        }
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