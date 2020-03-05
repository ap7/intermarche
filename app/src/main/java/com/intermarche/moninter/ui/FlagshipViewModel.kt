package com.intermarche.moninter.ui

import android.content.Context
import android.graphics.Rect
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.StoFormatOptionType.NONE
import com.criteo.storetailsdk.view.StoFormatOptionType.REDIRECTION
import com.criteo.storetailsdk.view.StoFormatOptionType.VIDEO
import com.criteo.storetailsdk.view.models.StoButtonContent
import com.criteo.storetailsdk.view.models.StoFormat
import com.criteo.storetailsdk.view.models.StoFormatCustom
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.favourite.FavouriteProductsItemViewModel
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.BaseProductsListListener
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.utils.convertDpToPixel
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import timber.log.Timber
import java.lang.Exception
import java.util.Locale

class FlagshipViewModel(shoppingCart: ShoppingCart,
                        storesManager: UserStoresManager,
                        productSearchRepository: ProductSearchRepository,
                        private val resources: AndroidResources,
                        private val productListener: ProductRegularListener,
                        private val flagShipBannerClickListener: FlagShipBannerClickListener?) : StoFormatViewModel(shoppingCart, storesManager, productSearchRepository) {
    val productsViewModelList = ObservableArrayList<FavouriteProductsItemViewModel>()
    val productsList = mutableListOf<Product>()
    var lastFormat: StoFormatCustom? = null
    var optionValue: String? = null
    var optionType: String? = null
    val banner = ObservableString("")
    var itemsCount = 0
    override fun onShoppingCartChanged(items: Collection<Item>) {
        productsViewModelList.clear()
        productsViewModelList.addAll(productsList.map {
            FavouriteProductsItemViewModel(cellModel = it.toCellModel(item = items.firstOrNull { item -> it.idProduit == item.product.idProduit },
                                                                      locale = Locale.FRANCE,
                                                                      resources = resources),
                                           expandedViews = mutableSetOf(),
                                           resources = resources,
                                           layout = R.layout.flagship_product_item,
                                           listener = productListener)
        })

    }

    fun onBannerClick() {
        optionType?.let { optionType ->
            optionValue?.let { optionValue ->
                val stoFormatType = when (optionType) {
                    "pdf" -> StoFormatOptionType.PDF
                    "redirection" -> REDIRECTION
                    "video" -> VIDEO
                    else -> NONE
                }
                flagShipBannerClickListener?.onFlagShipBannerClick(optionValue, stoFormatType)
            }
        }
    }

    private fun buildStoButtonContents(listAny: Any): ArrayList<StoButtonContent> {
        val stoButtonContents = ArrayList<StoButtonContent>()
        if (listAny is List<*>) {
            listAny.forEach {
                if (it is ArrayList<*>) {
                    val stoButtonContent = StoButtonContent()
                    val productIds = it[3]
                    val isMandatory = it[2]
                    val position = it[0]
                    val buttonName = it[1]
                    if (buttonName is String && (position is String && position.toIntOrNull() != null) && isMandatory is Boolean && productIds is List<*>) {
                        stoButtonContent.position = position.toInt()
                        stoButtonContent.buttonName = buttonName
                        stoButtonContent.isMandatory = isMandatory
                        stoButtonContent.productIds = (productIds as List<*>).filterIsInstance(String::class.java)
                        stoButtonContents.add(stoButtonContent)
                    }
                }
            }
        }
        return stoButtonContents
    }

    override fun handleSotFormatsReceived(formats: MutableList<StoFormat>?) {
        formats?.filterIsInstance(StoFormatCustom::class.java)?.firstOrNull()?.let { stoFormat ->
            try {
                if (lastFormat?.compareTo(stoFormat) != 0) {
                    if (lastFormat == null) lastFormat = stoFormat
                    val stoButtonContents = stoFormat.getValues()["products"]
                    val bannerBg = stoFormat.getValues()["bg_img_mobile"]
                    optionValue = stoFormat.getValues()["option_redirection_url"] as String?
                    optionType = stoFormat.getValues()["option"] as String?
                    bannerBg?.let {
                        banner.set(stoFormat.getPath() + stoFormat.getValues()["bg_img_mobile"])
                        Timber.e("bg_img ${banner.get()}")
                    }
                    if (stoButtonContents is List<*>) {
                        mapProductToButton(buildStoButtonContents(stoButtonContents))
                                .map {
                                    if (it.isMandatory && it.product == null) {
                                        throw NoMandatoryProductAvailable()
                                    } else {
                                        it
                                    }
                                }
                                .observeOn(AndroidSchedulers.mainThread())
                                .doOnSubscribe {
                                    clearFormat()
                                }
                                .toList()
                                .subscribe({ stoButtonContentModels ->
                                               itemsCount = stoButtonContentModels.size
                                               stoButtonContentModels.forEach { stoButtonContentModel ->
                                                   val product = stoButtonContentModel.product
                                                   if (product != null) {
                                                       productsList.add(product)
                                                       productsViewModelList.add(FavouriteProductsItemViewModel(cellModel = stoButtonContentModel.product.toCellModel(stoButtonContentModel.itemShoppingCart, locale = Locale.FRANCE, resources = resources),
                                                                                                                expandedViews = mutableSetOf(),
                                                                                                                resources = resources,
                                                                                                                layout = R.layout.flagship_product_item,
                                                                                                                isMatchParent = stoButtonContentModels.size < 3,
                                                                                                                listener = productListener
                                                       ))
                                                   }

                                               }

                                           },
                                           {
                                               Timber.e(it.toString())
                                           })
                    }

                }
            } catch (e: Exception) {
                Timber.e(e.toString())
                CrashlyticsExceptionReporter.reportNotFatalException(e, "handleSotFormatsReceived")
            }

        }
    }

    override fun clearFormat() {
        productsViewModelList.clear()

    }


    fun getItemDecoration(context: Context): List<ItemDecoration> {
        val space = context.convertDpToPixel(8)
        return listOf<ItemDecoration>(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(outRect: Rect, itemPosition: Int, parent: RecyclerView) {
                with(outRect) {
                    if (itemPosition == 0) {
                        left = space
                    }
                    left = space
                    right = if (itemsCount > 1) {
                        if (itemPosition == itemsCount - 1) {
                            space
                        } else {
                            0
                        }
                    } else {
                        space
                    }
                    bottom = 0
                }
            }
        })
    }


}


class NoMandatoryProductAvailable : Throwable()
interface FlagShipBannerClickListener {
    fun onFlagShipBannerClick(optionValue: String, stoFormatOptionType: StoFormatOptionType)
}