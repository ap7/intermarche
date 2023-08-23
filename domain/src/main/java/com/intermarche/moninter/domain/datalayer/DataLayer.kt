package com.intermarche.moninter.domain.datalayer

import androidx.annotation.Keep
import org.threeten.bp.LocalDate

@Keep
data class DataLayer(
    val storeCity: String? = null,
    val storeEcommerceStatus: Int? = null,
    val storeIdITM: String? = null,
    val storeIdNTF: String? = null,
    val storeItmRegion: String? = null,
    val storeMinimumOrderValues: String? = null,
    val storeNextSlots: String? = null,
    val storeOnlinePaymentServices: String? = null,
    val storeOrderServices: String? = null,
    val storePostalcode: String? = null,
    val storeName: String? = null,
    val storeVocation: String? = null,
    val userAccountType: Int? = null,
    val userCardHolder: Int? = null,
    val userContactChannelOptin: String? = null,
    val userEcustomerStat: Int? = null,
    val userId: String? = null,
    val userIdWeb: Int? = null,
    val userLogin: String? = null,
    val userNewsletterSubscription: String? = null,
    val userSegRfm: Int? = null,
    val userEmail: String? = null,
    val rcuId: String? = null,
    val userIdRcuSha256: String? = null,
    val userIdSha256: String? = null,
    val userLastOrderDate: String? = null,
    val userOrdersCountInMonth: Int? = null,
    val userFirstname: String? = null,
    val userBirthdate: LocalDate? = null,
    val userLastOrderService: String? = null,
    val userLastPaymentService: String? = null,
    val userFidPromoLevel: String? = null,
    val userOrderChannels: String? = null,
    val userCommunities: String? = null,
)
