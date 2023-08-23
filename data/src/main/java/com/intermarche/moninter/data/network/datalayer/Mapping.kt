package com.intermarche.moninter.data.network.datalayer

import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.datalayer.DataLayer
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName

fun DataLayerJson.toDomain(store: Store, account: Account?): DataLayer {
    return DataLayer(
        storeCity = storeCity,
        storeName = store.fullStoreName,
        storeEcommerceStatus = storeEcommerceStatus,
        storeIdITM = storeIdITM,
        storeIdNTF = storeIdNTF,
        storeItmRegion = storeItmRegion,
        storeMinimumOrderValues = storeMinimumOrderValues,
        storeNextSlots = storeNextSlots,
        storeOnlinePaymentServices = storeOnlinePaymentServices,
        storeOrderServices = storeOrderServices,
        storePostalcode = storePostalcode,
        storeVocation = storeVocation ?: store.modelLabel,
        userAccountType = userAccountType,
        userCardHolder = userCardHolder,
        userContactChannelOptin = userContactChannelOptin,
        userEcustomerStat = userEcustomerStat,
        userId = userId,
        userIdWeb = userIdWeb,
        userLogin = userLogin,
        userEmail = account?.email,
        userNewsletterSubscription = userNewsletterSubscription,
        userSegRfm = userSegRfm,
        rcuId = rcuId,
        userIdRcuSha256 = userIdRcuSha256,
        userIdSha256 = userIdSha256,
        userBirthdate = account?.birthDate,
        userFirstname = account?.firstName,
        userLastOrderDate = userLastOrderDate,
        userOrdersCountInMonth = userOrdersCountInMonth,
        userLastOrderService = userLastOrderService,
        userLastPaymentService = userLastPaymentService,
        userFidPromoLevel = userFidPromoLevel,
        userOrderChannels = userOrderChannels,
        userCommunities = userCommunities,
    )
}
