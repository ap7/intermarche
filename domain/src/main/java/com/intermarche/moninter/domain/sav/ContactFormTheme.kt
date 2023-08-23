package com.intermarche.moninter.domain.sav

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ContactFormTheme(
    val name: String?,
    val type: String?,
    val url: String?,
    val pictogramName: SavContactFormThemeType?,
    val contactTypeList: List<ContactFormType>?,
    val underThemesList: List<ContactFormTheme>?,
) : Parcelable

@Parcelize
@Keep
data class ContactFormType(
    val name: String?,
    val demandList: List<Demand>?,
) : Parcelable

@Parcelize
@Keep
data class Demand(
    val name: String?,
    val type: Int?,
) : Parcelable

@Parcelize
@Keep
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
    Receipts,
    Filters,
    Camera,
}
