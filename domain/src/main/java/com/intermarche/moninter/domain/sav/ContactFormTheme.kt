package com.intermarche.moninter.domain.sav

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ContactFormTheme(val name: String?,
                            val type: String?,
                            val url: String?,
                            val pictogramName: SavContactFormThemeType?,
                            val contactTypeList: List<ContactFormType>?,
                            val underThemesList: List<ContactFormTheme>?) : Parcelable

@Parcelize
data class ContactFormType(val name: String?,
                           val demandList: List<Demand>?) : Parcelable

@Parcelize
data class Demand(val name: String?,
                  val type: Int?) : Parcelable

@Parcelize
enum class SavContactFormThemeType : Parcelable {
    User,
    BasktClick,
    Loyalty,
    Promo,
    Store,
    Gift,
    Conso,
    Services,
    RentCar,
    Ticket,
    Camera
}
