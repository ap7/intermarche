package com.intermarche.moninter.ui.criteo

import android.content.Context
import android.graphics.Rect
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableBoolean
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.StoFormatOptionType.NONE
import com.criteo.storetailsdk.view.StoFormatOptionType.REDIRECTION
import com.criteo.storetailsdk.view.StoFormatOptionType.VIDEO
import com.criteo.storetailsdk.view.models.StoButtonContent
import com.criteo.storetailsdk.view.models.StoFormat
import com.criteo.storetailsdk.view.models.StoFormatCustom
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel.ProductRegularListener
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.product.toCellModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.countryLocale
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

open class FlagshipViewModel(
    private val shoppingCart: ShoppingCart,
    storesManager: UserStoresManager,
    productSearchRepository: ProductSearchRepository,
    private val resources: AndroidResources,
    private val productListener: ProductRegularListener,
    private val flagShipBannerClickListener: FlagShipBannerClickListener?,
    private val tagManager: TagManager,
    override val layout: Int = R.layout.flagship_layout,
    override val variable: Int = BR.model,
) : StoFormatViewModel(shoppingCart, storesManager, productSearchRepository), AutobindedViewModel {
    val productsViewModelList = ObservableArrayList<ProductItemViewModel>()
    val productsList = mutableListOf<Product>()
    var visible: ObservableBoolean = ObservableBoolean(false)
    var stoFormatCustom: StoFormatCustom? = null
    var optionValue: String? = null
    var optionType: String? = null
    val banner = ObservableString("")
    var itemsCount = 0
    override fun onShoppingCartChanged(items: Collection<Item>) {
        productsViewModelList.clear()
        productsViewModelList.addAll(
            productsList.map {
                ProductItemViewModel(
                    cellModel = it.toCellModel(
                        item = items.firstOrNull { item -> it.idProduit == item.product.idProduit },
                        locale = countryLocale,
                        resources = resources,
                        lotListProducts = shoppingCart.lotListProducts
                    ),
                    expandedViews = mutableSetOf(),
                    resources = resources,
                    layout = R.layout.flagship_product_item,
                    isMatchParent = productsList.size < 3,
                    stoFormat = stoFormatCustom,
                    listener = productListener
                )
            }
        )
    }

    fun onBannerClick() {
        var optionVal = ""
        optionType?.let { optionType ->
            optionValue?.let { optionValue ->
                optionVal = optionValue
                val stoFormat = stoFormatCustom
                val stoFormatType = when (optionType) {
                    "pdf" -> {
                        if (stoFormat != null) optionVal =
                            stoFormat.path + stoFormat.values["option_file"]
                        StoFormatOptionType.PDF
                    }
                    "redirection" -> REDIRECTION
                    "video" -> VIDEO
                    else -> NONE
                }
                if (stoFormat != null) tagManager.sendOpenOptionTagCriteo(stoFormat, stoFormatType)
                flagShipBannerClickListener?.onFlagShipBannerClick(optionVal, stoFormatType)
            }
        }
    }

    private fun buildStoButtonContents(listAny: Any): List<StoButtonContent> {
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
                        stoButtonContent.productIds =
                            (productIds as? List<*>)?.filterIsInstance(String::class.java)
                                ?.filter { productId -> productId.toIntOrNull() != null }
                        if (stoButtonContent.productIds.isNotEmpty()) {
                            stoButtonContents.add(stoButtonContent)
                        }
                    }
                }
            }
        }
        return stoButtonContents
    }

    override fun handleSotFormatsReceived(formats: MutableList<StoFormat>?) {
        formats?.filterIsInstance(StoFormatCustom::class.java)?.firstOrNull()?.let { stoFormat ->
            if (stoFormatCustom == null || stoFormatCustom?.uniqueID != stoFormat.uniqueID) {
                stoFormat.position = 0
                try {
                    val stoButtonContents = stoFormat.values["products"]
                    val bannerBg = stoFormat.values["bg_img_mobile"]
                    optionValue = stoFormat.values["option_redirection_url"] as String?
                    optionType = stoFormat.values["option"] as String?
                    if (stoButtonContents is List<*>) {
                        compositeDisposable += mapProductToButton(
                            buildStoButtonContents(
                                stoButtonContents
                            )
                        )
                            .toSortedList { button1, button2 ->
                                button1.stoButtonContent.position.compareTo(button2.stoButtonContent.position)
                            }
                            .map { list ->
                                if (list.any { it.stoButtonContent.isMandatory && it.product == null }) {
                                    throw NoMandatoryProductAvailable(list.mapNotNull { it.product }.size)
                                }
                                val filtedList = list.filterNotNull().filter {
                                    it.product != null
                                }
                                productsList.clear()
                                productsList.addAll(filtedList.mapNotNull { it.product })
                                filtedList.map {
                                    ProductItemViewModel(
                                        cellModel = it.product!!.toCellModel(
                                            it.itemShoppingCart,
                                            locale = countryLocale,
                                            resources = resources,
                                            lotListProducts = shoppingCart.lotListProducts
                                        ),
                                        expandedViews = mutableSetOf(),
                                        resources = resources,
                                        layout = R.layout.flagship_product_item,
                                        isMatchParent = filtedList.size < 3,
                                        listener = productListener,
                                        stoFormat = stoFormat
                                    )
                                }
                            }
                            .subscribeOn(Schedulers.io())
                            .observeOn(AndroidSchedulers.mainThread())
                            .subscribe(
                                {
                                    productsViewModelList.clear()
                                    productsViewModelList.addAll(it)

                                    if (it.isEmpty()) {
                                        visible.set(false)
                                    } else {
                                        bannerBg?.let {
                                            banner.set(stoFormat.path + stoFormat.values["bg_img_mobile"])
                                            Timber.e("bg_img ${banner.get()}")
                                        }
                                        stoFormatCustom = stoFormat
                                        visible.set(true)
                                        tagManager.sendStoFormatBind(
                                            stoFormat,
                                            availability = it.size
                                        )
                                    }
                                },
                                {
                                    visible.set(false)
                                    if (it is NoMandatoryProductAvailable) tagManager.sendStoFormatBind(
                                        stoFormat,
                                        availability = it.productAvailablesCount,
                                        nodisplay = true
                                    )
                                    Timber.e(it.toString())
                                }
                            )
                    }
                } catch (e: Exception) {
                    Timber.e(e.toString())
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        e,
                        "handleSotFormatsReceived"
                    )
                }
            }
        }
    }

    override fun clearFormat() {
        productsViewModelList.clear()
        stoFormatCustom = null
    }

    fun getItemDecoration(context: Context): List<ItemDecoration> {
        val space = context.convertDpToPixel(4)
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

class NoMandatoryProductAvailable(val productAvailablesCount: Int) : Throwable()
interface FlagShipBannerClickListener {
    fun onFlagShipBannerClick(optionValue: String, stoFormatOptionType: StoFormatOptionType)
}
