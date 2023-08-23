package com.intermarche.moninter.data.network.datalayer

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class DataLayerJson(
    @SerializedName("store_city")
    val storeCity: String?,
    @SerializedName("store_ecommerce_status")
    val storeEcommerceStatus: Int?,
    @SerializedName("store_id_ITM")
    val storeIdITM: String?,
    @SerializedName("store_id_NTF")
    val storeIdNTF: String?,
    @SerializedName("store_itm_region")
    val storeItmRegion: String?,
    @SerializedName("store_minimum_order_values")
    val storeMinimumOrderValues: String?,
    @SerializedName("store_next_slots")
    val storeNextSlots: String?,
    @SerializedName("store_online_payment_services")
    val storeOnlinePaymentServices: String?,
    @SerializedName("store_order_services")
    val storeOrderServices: String?,
    @SerializedName("store_postalcode")
    val storePostalcode: String?,
    @SerializedName("store_vocation")
    val storeVocation: String?,
    @SerializedName("user_account_type")
    val userAccountType: Int?,
    @SerializedName("user_card_holder")
    val userCardHolder: Int?,
    @SerializedName("user_contact_channel_optin")
    val userContactChannelOptin: String?,
    @SerializedName("user_ecustomer_stat")
    val userEcustomerStat: Int?,
    @SerializedName("user_id")
    val userId: String?,
    @SerializedName("user_id_web")
    val userIdWeb: Int?,
    @SerializedName("user_login")
    val userLogin: String?,
    @SerializedName("user_newsletter_subscription")
    val userNewsletterSubscription: String?,
    @SerializedName("user_seg_rfm")
    val userSegRfm: Int?,
    @SerializedName("rcu_id")
    val rcuId: String?,
    @SerializedName("user_id_rcu_sha256")
    val userIdRcuSha256: String?,
    @SerializedName("user_id_sha256")
    val userIdSha256: String?,
    @SerializedName("user_last_order_date")
    val userLastOrderDate: String?,
    @SerializedName("user_last_order_serv")
    val userLastOrderService: String?,
    @SerializedName("user_last_pymt_serv")
    val userLastPaymentService: String?,
    @SerializedName("user_fid_promo_level")
    val userFidPromoLevel: String?,
    @SerializedName("user_order_channels")
    val userOrderChannels: String?,
    @SerializedName("user_cmty_mem")
    val userCommunities: String?,
    @SerializedName("order_rank")
    val userOrdersCountInMonth: Int?,

)
