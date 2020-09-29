package com.intermarche.moninter.domain.account

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.LocalDate

data class Account(val isPro: Boolean,
                   val email: String?,
                   val password: String?,
                   val gender: Gender?,
                   val firstName: String?,
                   val lastName: String?,
                   val birthDate: LocalDate?,
                   val phone: String?,
                   val cellPhone: String?,
                   val address: BillingAddress?,
                   val optins: Optins?,
                   val optOuts: OptOuts? = null,
                   val corporation: Corporation?,
                   val storeId: String?,
                   val isLoyaltyPending: Boolean,
                   val loyaltyCard: LoyaltyCard?,
                   val loyaltyStatus: Boolean? = null,
                   val storeLoyaltyStatus: Boolean? = null) {

    data class Optins(val email: Boolean?,
                      val sms: Boolean?,
                      val mail: Boolean?,
                      val groupement: Boolean?,
                      val shareDetails: Boolean?,
                      val phone: Boolean? = false,
                      val emailItm: Boolean?,
                      val smsItm: Boolean?,
                      val emailPartner: Boolean?,
                      val smsPartner: Boolean?,
                      val smartConso:Boolean?=null)

    data class OptOuts(val communications: Boolean? = null,
                       val navigation: Boolean? = null,
                       val cibling: Boolean? = null)

    data class Gender(val value: Int, val label: String) {
        override fun toString() = label
    }

    @Parcelize
    class Country(val code: String, val label: String) : Parcelable {

        companion object {
            const val FRANCE_CODE = "FRA"
        }

        override fun toString() = label

        override fun equals(other: Any?): Boolean {
            return code == (other as? Country)?.code
        }

        override fun hashCode(): Int {
            return code.hashCode()
        }
    }

    data class Corporation(val companyName: String, val siren: String)

    data class LoyaltyCard(val cardNumber: String, val storeId: String?)

}
