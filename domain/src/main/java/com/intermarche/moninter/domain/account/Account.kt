package com.intermarche.moninter.domain.account

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

data class Account(val isPro: Boolean,
                   val email: String?,
                   val password: String?,
                   val gender: Gender?,
                   val firstName: String?,
                   val lastName: String?,
                   val birthDate: String?,
                   val phone: String?,
                   val cellPhone: String?,
                   val address: BillingAddress?,
                   val optins: Optins?,
                   val corporation: Corporation?,
                   val storeId: String?,
                   val driveStoreId: String?,
                   val isLoyaltyPending: Boolean,
                   val loyaltyCard: LoyaltyCard?) {

    data class Optins(val email: Boolean?,
                      val sms: Boolean?,
                      val mail: Boolean?,
                      val shareDetails: Boolean?)

    data class Gender(val value: Int, val label: String) {
        override fun toString() = label
    }

    @Parcelize
    data class Country(val code: String, val label: String) : Parcelable {

        companion object {
            const val FRANCE_CODE = "FRA"
        }

        override fun toString() = label
    }

    data class Corporation(val companyName: String, val siren: String)

    data class LoyaltyCard(val cardNumber: String, val storeId: String?)

}
