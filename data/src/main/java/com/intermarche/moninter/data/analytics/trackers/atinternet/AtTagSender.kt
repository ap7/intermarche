package com.intermarche.moninter.data.analytics.trackers.atinternet

import com.atinternet.tracker.ATInternet
import com.atinternet.tracker.Cart
import com.atinternet.tracker.CustomVar.CustomVarType.App
import com.atinternet.tracker.CustomVar.CustomVarType.Screen
import com.atinternet.tracker.Gesture
import com.atinternet.tracker.Order
import com.atinternet.tracker.SetConfigCallback
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.price
import org.json.JSONObject

class AtTagSender(private val siteId: Int,
                  private val securedLog: String,
                  private val log: String) {

    private val tracker = ATInternet.getInstance().defaultTracker!!.apply {
        setConfig("enableCrashDetection", true, SetConfigCallback { })
        setSiteId(siteId, SetConfigCallback {  })
        setLog(log, SetConfigCallback {  })
        setSecuredLog(securedLog, SetConfigCallback {  })
    }

    fun setIdentifiedVisitor(rcId: String?) {
        rcId?.let { tracker.IdentifiedVisitor().set(rcId) }
    }

    //================================================
    // Tag building methods
    //================================================

    fun sendScreen(rcId: String?,
                   name: String,
                   level2: Int,
                   screenVars: List<String>,
                   appVars: List<String>,
                   customObject: JSONObject? = null,
                   eCommerceProduct: ATECommerceProduct? = null,
                   chapter1: String? = null,
                   chapter2: String? = null,
                   chapter3: String? = null) {

        setIdentifiedVisitor(rcId)
        val screen = buildScreen(name = name,
                                 level2 = level2,
                                 screenVars = screenVars,
                                 appVars = appVars,
                                 customObject = customObject,
                                 eCommerceProduct = eCommerceProduct,
                                 chapter1 = chapter1,
                                 chapter2 = chapter2,
                                 chapter3 = chapter3)
        screen.sendView()
    }

    fun sendOrder(rcId: String?,
                  name: String, level2: Int, screenVars: List<String>, appVars: List<String>, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null,
                  orderId: String,
                  totalPrice: Double,
                  paymentMethod: Int,
                  shippingFees: Double,
                  deliveryMethod: String,
                  orderVarApps: List<String>,
                  cartItems: Collection<Item>,
                  cartId: String,
                  categoriesById: Map<Int, ProductCategory>) {

        setIdentifiedVisitor(rcId)

        //Build order before create screen
        buildOrder(orderId = orderId, totalPrice = totalPrice, paymentMethod = paymentMethod, shippingFees = shippingFees, deliveryMethod = deliveryMethod, orderVarApps = orderVarApps)

        val screen = buildScreen(name = name, level2 = level2, screenVars = screenVars, appVars = appVars, chapter1 = chapter1, chapter2 = chapter2, chapter3 = chapter3)
        screen.setCart(buildCart(cartId, cartItems, categoriesById))
        tracker.dispatch()
    }

    fun sendCart(rcId: String?,
                 name: String,
                 level2: Int,
                 screenVars: List<String>,
                 appVars: List<String>,
                 eCommerceProduct: ATECommerceProduct?,
                 chapter1: String?,
                 chapter2: String?,
                 chapter3: String?,
                 cartId: String,
                 cartItems: Collection<Item>,
                 categoriesById: Map<Int, ProductCategory>) {
        setIdentifiedVisitor(rcId)

        val screen = buildScreen(name = name, level2 = level2, screenVars = screenVars, appVars = appVars, eCommerceProduct = eCommerceProduct, chapter1 = chapter1, chapter2 = chapter2, chapter3 = chapter3)
        screen.setCart(buildCart(cartId, cartItems, categoriesById))
        screen.sendView()
    }


    fun sendTouch(rcId: String?, name: String, level2: Int, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null) {
        setIdentifiedVisitor(rcId)
        buildGesture(name, level2, chapter1, chapter2, chapter3)
                .sendTouch()
    }

    fun sendNavigation(rcId: String?, name: String, level2: Int, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null) {
        setIdentifiedVisitor(rcId)
        buildGesture(name, level2, chapter1, chapter2, chapter3)
                .sendNavigation()
    }

    fun sendExit(name: String, level2: Int, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null) {
        buildGesture(name, level2, chapter1, chapter2, chapter3)
                .sendExit()
    }

    private fun buildScreen(name: String,
                            level2: Int,
                            screenVars: List<String>,
                            appVars: List<String>,
                            customObject: JSONObject? = null,
                            eCommerceProduct: ATECommerceProduct? = null,
                            chapter1: String? = null,
                            chapter2: String? = null,
                            chapter3: String? = null): com.atinternet.tracker.Screen {
        val screen = tracker.Screens()
                .add(name)
                .setLevel2(level2)
                .setChapter1(chapter1)
                .setChapter2(chapter2)
                .setChapter3(chapter3)

        appVars.forEachIndexed { index, elt ->
            screen.CustomVars().add(index + 1, elt, App)
        }

        screenVars.forEachIndexed { index, elt ->
            screen.CustomVars().add(index + 1, elt, Screen)
        }

        customObject?.let {
            screen.CustomObjects().add(customObject.toString())
        }

        eCommerceProduct?.let {
            screen.Aisle(it.level1).apply {
                this.level2 = it.level2
                this.level3 = it.level3
                this.level4 = it.level4
                this.level5 = it.level5
                this.level6 = it.level6
            }
        }

        return screen
    }


    private fun buildOrder(orderId: String,
                           totalPrice: Double,
                           paymentMethod: Int,
                           shippingFees: Double,
                           deliveryMethod: String,
                           orderVarApps: List<String>) {

        val order: Order = tracker.Orders().add(orderId, totalPrice)

        order.setNewCustomer(true)//TODO when new version setnewCustomerValue
                .setStatus(1)//Status Validé
                .setPaymentMethod(paymentMethod)
                .Amount().set(0.0, totalPrice, 0.0)
                .Delivery().set(0.0, shippingFees, deliveryMethod)

        orderVarApps.forEachIndexed { index, elt ->
            order.CustomVars().add(index + 1, elt)
        }
    }

    private fun buildCart(cartId: String, items: Collection<Item>, categoriesById: Map<Int, ProductCategory>): Cart {
        tracker.Cart().unset()
        val atCart = tracker.Cart().set(cartId)//CartId

        items.forEach { item ->
            val atProduct = atCart.Products().add("${item.product.idProduit}[${item.product.label.toSlugify()}]")
            atProduct.setCategory1(item.product.universeId.let { universId -> "$universId[${categoriesById[universId]?.name?.toSlugify()}]" })
                    .setCategory2(item.product.shelveId.let { shelveId -> "$shelveId[${categoriesById[shelveId]?.name?.toSlugify()}]" })
                    .setCategory3(item.product.familyId.let { familyId -> "$familyId[${categoriesById[familyId]?.name?.toSlugify()}]" })
                    .setQuantity(item.quantityIncrementCount)
                    .setUnitPriceTaxIncluded(item.product.price)
        }
        return atCart

    }

    private fun buildGesture(name: String, level2: Int, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null): Gesture {
        return tracker.Gestures()
                .add(name)
                .setLevel2(level2)
                .setChapter1(chapter1)
                .setChapter2(chapter2)
                .setChapter3(chapter3)

    }
}

/**
 * Representation of a product
 */
data class ATECommerceProduct(val level1: String,
                              val level2: String? = null,
                              var level3: String? = null,
                              var level4: String? = null,
                              var level5: String? = null,
                              var level6: String? = null)
