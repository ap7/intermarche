package com.intermarche.moninter.data.network.account.sav

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.sav.ContactFormTheme
import com.intermarche.moninter.domain.sav.ContactFormType
import com.intermarche.moninter.domain.sav.Demand
import com.intermarche.moninter.domain.sav.SavContactFormThemeType

@Keep
data class ContactFormThemesListJson(
    @SerializedName("Theme") val contactFormThemesJson: List<ContactFormThemeJson>,
)

@Keep
data class ContactFormThemeJson(
    @SerializedName("nom") val name: String?,
    @SerializedName("type") val type: String?,
    @SerializedName("url") val url: String?,
    @SerializedName("nomPictogramme") val pictogramName: SavContactFormThemeType?,
    @SerializedName("TypeDeDemande") val contactTypeList: List<ContactFormTypeJson>?,
    @SerializedName("sousTheme") val underThemesList: List<ContactFormThemeJson>?,
)

@Keep
data class ContactFormTypeJson(
    @SerializedName("nom") val name: String?,
    @SerializedName("Demande") val demandList: List<DemandJson>?,
)

@Keep
data class DemandJson(
    @SerializedName("nom") val name: String?,
    @SerializedName("type") val type: Int?,
)

fun ContactFormThemeJson.toDomain(): ContactFormTheme = ContactFormTheme(
    name,
    type,
    url,
    pictogramName,
    contactTypeList?.map { it.toDomain() },
    underThemesList?.map { it.toDomain() },
)

fun ContactFormTypeJson.toDomain() = ContactFormType(
    name,
    demandList?.map { it.toDomain() },
)

fun DemandJson.toDomain() = Demand(name, type)
