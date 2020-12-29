package com.intermarche.moninter.data.network.checkout.newcheckout

import com.google.gson.Gson
import com.intermarche.moninter.data.cart.BenefitCategoryEntity
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.BUNDLE_DISCOUNT
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.GOOD_DEAL
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.IMMEDIATE_REDUCTION
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.LOYALTY_CARD_BENEFIT
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.PROSPECTUS_BENEFIT
import com.intermarche.moninter.data.cart.BenefitEntity
import com.intermarche.moninter.data.cart.BenefitTypeEntity
import com.intermarche.moninter.data.cart.BenefitTypeEntity.AMOUNT
import com.intermarche.moninter.data.cart.BenefitTypeEntity.PERCENTAGE
import com.intermarche.moninter.data.cart.BenefitTypeEntity.UNIT
import com.intermarche.moninter.data.cart.ProductEntity
import com.intermarche.moninter.data.network.ShoppingCartConflictFoundException
import com.intermarche.moninter.data.network.ShoppingCartNotSynced
import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartResponseJson.ShoppingCartJsonV2.CartSellerJson
import com.intermarche.moninter.data.network.cart.newcart.toSynchronizedItems
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.ItemJson
import com.intermarche.moninter.data.network.checkout.newcheckout.CheckoutRequestV2Json.CartJson.ItemJson.ItemInfoJson
import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_BUNDLE
import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_GOOD_DEAL
import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_IMMEDIATE_REDUCTION
import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_LOYALTY
import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_PROSPECTUS
import com.intermarche.moninter.data.network.product.BENEFIT_TYPE_AMOUNT
import com.intermarche.moninter.data.network.product.BENEFIT_TYPE_PERCENTAGE
import com.intermarche.moninter.data.network.product.BENEFIT_TYPE_UNIT
import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ElementsForSync
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SnapshotItem
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.MKP
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType.PDV
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.checkout.newcheckout.DeliveriesRepository
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.round
import io.reactivex.Single

class DeliveriesRepositoryImpl(private val checkoutTunnelApi: CheckoutTunnelApi,
                               private val shoppingCartRepository: ShoppingCartRepository,
                               private val onlinePreferences: OnlinePreferences,
                               private val gson: Gson) : DeliveriesRepository {

    override fun getDeliveries(storeId: String): Single<FilledSynchronizedItems> {
        val rcId = onlinePreferences.getAuthProfile()?.accountId
        return rcId?.let { customerId ->
            shoppingCartRepository.getElementsForSync(true)
                    .flatMap {
                        if (it.snapshot == null) {
                            Single.error(ShoppingCartNotSynced())
                        } else {
                            checkoutTunnelApi.getDeliveries(customerId = customerId, request = it.toJson(storeId))
                        }
                    }
                    .map { it.toSynchronizedItems() }
                    .doOnError { error ->
                        if (error is ShoppingCartConflictFoundException) {
                            error.synchronizedItems.let {
                                shoppingCartRepository.setSnapshotAfterSync(emptyList(), it, true)
                            }
                        }
                    }
        } ?: Single.error(Throwable("no account found"))
    }

    private fun ElementsForSync.toJson(storeId: String) = CheckoutRequestV2Json(
            lastSynchronizedDate = this.snapshot?.lastSyncDate,
            amount = this.snapshot?.price,
            numberItems = this.snapshot?.syncedItems?.count(),
            storeId = storeId,
            carts = this.snapshot?.syncedItems?.toCartsJson()
    )


    private fun List<SnapshotItem>.toCartsJson(): List<CartJson> {
        val listOfCarts = mutableListOf<CartJson>()
        val sellersList = this.mapNotNull { it.sellerId }.toSet()
        sellersList.map { sellerId ->
            val sellerItemsList = this.filter { it.sellerId == sellerId }.toList()
            listOfCarts.add(CartJson(cartType = if (sellerId == ITM_SELLER_ID) PDV else MKP,
                                     numberItems = sellerItemsList.count(),
                                     amount = sellerItemsList.sumByDouble { it.price }.round(),
                                     seller = CartSellerJson(sellerId, sellerItemsList.firstOrNull()?.sellerName
                                             ?: ""),
                                     products = sellerItemsList.map { it.toJson() }
            ))
        }
        return listOfCarts
    }

    private fun SnapshotItem.toJson() = ItemJson(
            itemId = itemId,
            itemParentId = itemParentId,
            quantity = quantity,
            itemInfo = ItemInfoJson(gson.fromJson(productJson, ProductEntity::class.java).benefits.map { it.toBenefitJson() }))

    private fun BenefitEntity.toBenefitJson() = BenefitJson(category = category.toCategoryJson(),
                                                            type = type.toTypeJson(),
                                                            value = value,
                                                            discount = amount,
                                                            endDate = expirationDate?.toOffsetDateTime().toString(),
                                                            bundleSize = bundleSize,
                                                            maxAllowedCount = maxAllowedProductCount,
                                                            startDate = startDate?.toOffsetDateTime().toString(),
                                                            notOutOfDate = notOutOfDate
    )

    private fun BenefitTypeEntity.toTypeJson() = when (this) {
        AMOUNT -> BENEFIT_TYPE_AMOUNT
        PERCENTAGE -> BENEFIT_TYPE_PERCENTAGE
        UNIT -> BENEFIT_TYPE_UNIT
    }

    private fun BenefitCategoryEntity.toCategoryJson() = when (this) {
        PROSPECTUS_BENEFIT -> BENEFIT_CATEGORY_PROSPECTUS
        LOYALTY_CARD_BENEFIT -> BENEFIT_CATEGORY_LOYALTY
        IMMEDIATE_REDUCTION -> BENEFIT_CATEGORY_IMMEDIATE_REDUCTION
        BUNDLE_DISCOUNT -> BENEFIT_CATEGORY_BUNDLE
        GOOD_DEAL -> BENEFIT_CATEGORY_GOOD_DEAL
    }
}
