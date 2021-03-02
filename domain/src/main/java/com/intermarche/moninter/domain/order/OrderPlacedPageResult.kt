package com.intermarche.moninter.domain.order

import android.graphics.Color
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.ShippingTypeEnum
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import org.threeten.bp.ZonedDateTime

data class OrderPlacedPageResult(
        val total:Int,
        val page:Int,
        val size:Int,
        val customerId : String,
        val ordersPlaced:List<OrderPlacedV2>
)

data class ShippingDetails(
        val label : String,
        val price: Double,
        val shippingTypeEnum : ShippingTypeEnum,
        val leadTimeToShipDate : String
)
data class OrderPlacedV2(
        val id : String,
        val status : ORDER_STATUS,
        val amount : Double,
        val createdDate : ZonedDateTime,
        val seller : CartSeller,
        val shippingDetails: ShippingDetails?,
        val itemCount : Int
)

data class OrderPlacedSlot(
        val beginDate: ZonedDateTime,
        val endDate:ZonedDateTime
)

data class OrderPlacedItem(
        val id : Int,
        val itemParentId : String,
        val quantity : Int,
        val price : Double,
        val label : String,
        val picture : String
)



