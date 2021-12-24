package com.intermarche.moninter.ui.shared.logic

import com.intermarche.moninter.core.currency
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.EmptyCart
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.FilledCart
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary.Model.UnavailableCart
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import java.util.Locale

fun observeShoppingCartForToolbar(
    storesManager: UserStoresManager,
    shoppingCart: ShoppingCart,
    locale: Locale = Locale.getDefault()
): Observable<ToolbarShoppingCartSummary.Model> =
    storesManager
        .observeStoreStatus()
        .flatMap { storeStatus ->
            if ((storeStatus as? StorePresent)?.store?.eCommerceIsAvailable() == true) {
                shoppingCart.observeToolbar()
                    .map { total ->
                        if (total == 0) EmptyCart
                        else FilledCart(
                            PriceFormatter.format(
                                locale,
                                currency,
                                if (FeatureFlippingConfig.isMkpV2Enabled()) shoppingCart.getTotalCartsPrice() else shoppingCart.totalPriceItm + shoppingCart.totalPriceMkp
                            ),
                            total
                        )
                    }
            } else {
                Observable.just(UnavailableCart)
            }
        }
