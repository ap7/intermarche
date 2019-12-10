package com.intermarche.moninter.data.network.datalayer

import com.intermarche.moninter.domain.datalayer.DataLayer


fun DataLayerJson.toDomain(): DataLayer {
    return DataLayer(storeCity = storeCity,
                     storeEcommerceStatus = storeEcommerceStatus,
                     storeIdITM = storeIdITM,
                     storeIdNTF = storeIdNTF,
                     storeItmRegion = storeItmRegion,
                     storeMinimumOrderValues = storeMinimumOrderValues,
                     storeNextSlots = storeNextSlots,
                     storeOnlinePaymentServices = storeOnlinePaymentServices,
                     storeOrderServices = storeOrderServices,
                     storePostalcode = storePostalcode,
                     storeVocation = storeVocation,
                     userAccountType = userAccountType,
                     userCardHolder = userCardHolder,
                     userContactChannelOptin = userContactChannelOptin,
                     userEcustomerStat = userEcustomerStat,
                     userId = userId,
                     userIdWeb = userIdWeb,
                     userLogin = userLogin,
                     userNewsletterSubscription = userNewsletterSubscription,
                     userSegRfm = userSegRfm)
}