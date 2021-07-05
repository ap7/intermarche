package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.CountDownTimer
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.constraintlayout.widget.Guideline
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.bumptech.glide.Glide
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.models.StoButterfly
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_JOURS
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.criteo.StoButtonContentModel
import com.intermarche.moninter.ui.shared.views.product.ProductCellLayout.ProductClickListener
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter.ViewType.ALCOHOL_BANNER
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter.ViewType.BUTTERFLY
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter.ViewType.LUCKY_CART
import com.intermarche.moninter.ui.shared.views.product.ProductListAdapter.ViewType.PRODUCT
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.milliSecondsToTime
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toCalendar
import com.intermarche.moninter.utils.toJavaArrayList
import kotlinx.android.synthetic.main.binded_flash_sale.view.*
import kotlinx.android.synthetic.main.butterfly_layout.view.*
import org.threeten.bp.ZonedDateTime
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeUnit.DAYS
import java.util.concurrent.TimeUnit.HOURS
import java.util.concurrent.TimeUnit.MINUTES
import java.util.concurrent.TimeUnit.SECONDS

class ProductListAdapter(private val context: Context,
                         private var itemCallBacks: ItemCallBacks?,
                         private val isProductReplace: Boolean,
                         private val isUserConnected: Boolean,
                         private val tagManager: TagManager) : RecyclerView.Adapter<ViewHolder>() {

    private enum class ViewType {
        PRODUCT, LUCKY_CART, BUTTERFLY, ALCOHOL_BANNER
    }

    private var models: ArrayList<ItemListModels> = ArrayList()
    private val countDownTimers = ArrayList<CountDownTimer>()

    //Banner position, unreachable by default.
    private var bannerPosition = 100000

    //Banner display period, unreachable by default.
    private var bannerRepeatAfterPosition = Int.MAX_VALUE

    private var luckyCartBanner: Banner? = null
    private var attachButterFly: Boolean = false
    private var containsAlcohol: Boolean = false

    private var butterFlyModel: ButterFlyModel? = null
    private var currentPostionButterFlyModel = -1


    fun setLuckyCartBanner(banner: Banner, position: Int, repeatAfter: Int = Int.MAX_VALUE) {
        bannerPosition = position
        bannerRepeatAfterPosition = repeatAfter
        luckyCartBanner = banner
        updateData(models.filterIsInstance<CellProductModel>(), attachButterFly, containsAlcohol)
    }

    private fun setupLuckyCartBanners() {
        if (models.none { it is LuckyCartBannerModel }) {
            val luckyCartPositions = getLuckyCartPositions(models.size, bannerPosition, bannerRepeatAfterPosition)
            addBannersToModules(luckyCartPositions, models) { LuckyCartBannerModel }
        }
    }

    inline fun <T> addBannersToModules(positions: List<Int>, originalItems: ArrayList<T>, itemCreator: () -> T): ArrayList<T> {
        positions.forEachIndexed { indexInPositions, valueOfPostion ->
            //When we add a banner it shifts the indexes of the products
            //We need to take it in count when we add multiple banners
            originalItems.add(valueOfPostion + indexInPositions, itemCreator.invoke())
        }
        return originalItems
    }

    fun getLuckyCartPositions(size: Int, startPosition: Int, repeatCycle: Int): List<Int> {
        return mutableListOf<Int>().apply {
            var index = 0
            while (index < size) {
                if (index % repeatCycle == startPosition) {
                    add(index)
                }
                index++
            }
        }
    }

    fun setButterFly(butterFlyModel: ButterFlyModel?) {
        this.butterFlyModel = butterFlyModel
        if (models.size >= (CRITEO_BANNER_POSITION + 1)) {
            if (models[CRITEO_BANNER_POSITION] is ButterFlyModel) {
                if (butterFlyModel == null) models.removeAt(CRITEO_BANNER_POSITION) else models[CRITEO_BANNER_POSITION] = butterFlyModel
                notifyItemChanged(CRITEO_BANNER_POSITION)
            } else {
                attachButterFly()
            }
        }
    }

    private fun attachButterFly() {
        butterFlyModel?.let {
            if (models.size >= (CRITEO_BANNER_POSITION + 1)) {
                models.add(CRITEO_BANNER_POSITION, it)
            }
            notifyDataSetChanged()
        }

    }


    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is ProductCellViewHolder -> {
                val model = getItem(position)
                if (model is CellProductModel) {
                    holder.view.apply {
                        bind(model, isProductReplace, isUserConnected = isUserConnected)
                        if (holder.countDownTimer != null) {
                            holder.countDownTimer?.cancel()
                        }
                        model.product.benefits.firstOrNull()?.let { benefit ->
                            benefit.flashSale?.let {
                                holder.countDownTimer = bindFlashSale(hide =
                                                                      {
                                                                          flashSaleContainer.go()
                                                                          flashSaleContainer.flash_sale_number.wording = ""
                                                                      },
                                                                      onFinished = {
                                                                          models.removeAt(position)
                                                                          notifyDataSetChanged()
                                                                          itemCallBacks?.onFlashSaleFinished(model.product.getIdProduct())

                                                                      },
                                                                      flashSale = it,
                                                                      show = {
                                                                          flashSaleContainer.flash_sale_chronometer.textSize = 9F
                                                                          flashSaleContainer.flash_sale_number.textSize = 9F
                                                                          flashSaleContainer.flash_sale_title.textSize = 9F
                                                                          flashSaleContainer.show(true)
                                                                          flashSaleContainer.flash_sale_number.wording = resources?.getString(R.string.flash_sale_stock, model.product.stock)
                                                                                  ?: ""
                                                                      },
                                                                      exprationDate = benefit.expirationDate,
                                                                      update = { remainingTime, needDay ->
                                                                          if (needDay) {
                                                                              flashSaleContainer.flash_sale_chronometer.wording = resources?.getString(R.string.flash_chrono_withDay, remainingTime[DAYS], remainingTime[HOURS], remainingTime[MINUTES], remainingTime[SECONDS])
                                                                                      ?: ""
                                                                          } else {
                                                                              flashSaleContainer.flash_sale_chronometer.wording = resources?.getString(R.string.flash_chrono_withoutDay, remainingTime[HOURS], remainingTime[MINUTES], remainingTime[SECONDS])
                                                                                      ?: ""
                                                                          }

                                                                      })
                                        ?.apply {
                                            countDownTimers.add(this)
                                        }

                            } ?: kotlin.run {
                                flashSaleContainer.go()
                            }
                        } ?: kotlin.run {
                            flashSaleContainer.go()
                        }
                        setOnProductClickListener(addOnProductClickListener(itemClickListener = itemCallBacks, productCellLayout = holder.view, position = position, stoFormat = null, tagManager = tagManager))
                    }
                }
            }
            is ButterFlyViewHolder -> {
                holder.bind(butterFlyModel)
            }
            is AlcoholBannerViewHolder -> {
                //Noting to bind
            }

        }

    }


    fun getItems() = models.toList()

    override fun getItemCount(): Int {
        return models.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        return when (viewType) {
            ViewType.LUCKY_CART.ordinal -> {
                luckyCartBanner?.getView(parent, true)?.let { LuckyCartViewHolder(it) }
                        ?: ErrorViewHolder(context.inflate(R.layout.empty_item_layout, parent, false))
            }
            ViewType.BUTTERFLY.ordinal -> {
                ButterFlyViewHolder(context.inflate(R.layout.butterfly_layout, parent, false), isUserConnected, itemCallBacks)
            }
            ViewType.PRODUCT.ordinal -> {
                ProductCellViewHolder(context.inflate(R.layout.product_list_item, parent, false) as ProductCellLayout)
            }
            ViewType.ALCOHOL_BANNER.ordinal -> {
                AlcoholBannerViewHolder(context.inflate(R.layout.alcohol_banner_layout, parent, false))
            }
            else -> ErrorViewHolder(context.inflate(R.layout.empty_item_layout, parent, false))
        }


    }

    override fun getItemViewType(position: Int): Int {

        return when (getItem(position)) {
            is CellProductModel -> PRODUCT.ordinal
            is ButterFlyModel -> BUTTERFLY.ordinal
            is LuckyCartBannerModel -> LUCKY_CART.ordinal
            is AlcoholBannerModel -> ALCOHOL_BANNER.ordinal
        }
    }

    private fun getItem(position: Int): ItemListModels {
        return models[position]

    }

    fun updateData(models: List<CellProductModel>, attachButterFly: Boolean = true, containsAlcohol: Boolean = false) {
        this.models = models.toJavaArrayList()

        this.attachButterFly = attachButterFly
        this.containsAlcohol = containsAlcohol

        if (attachButterFly) {
            attachButterFly()
        }


        luckyCartBanner?.let {
            setupLuckyCartBanners()
        }


        if (containsAlcohol && FeatureFlippingConfig.isMlAlcoolEnabled()) {
            addBannersToModules(getAlcoholBannerPositions(this.models.size), this.models) { AlcoholBannerModel }
        }

        notifyDataSetChanged()
    }

    fun getAlcoholBannerPositions(size: Int): List<Int> {
        return if (size > 0) {
            return listOf(if (size > 6) 6 else size)
        } else listOf()
    }

    fun clear() {
        updateData(listOf())
        clearTimers()
    }

    fun clearTimers() {
        countDownTimers.forEach {
            it.cancel()
        }
        countDownTimers.clear()
    }

    /* ******************** */
    /*  ItemCallBacks */
    /* ******************** */

    interface ItemCallBacks {
        fun onShoppingCartClick(model: CellProductModel)
        fun onShoppingCartQuantityClick(model: CellProductModel, stoFormat: StoFormat?)
        fun onQuickViewOpen(position: Int, product: Product)
        fun onQuickViewClose(position: Int)
        fun onShowDetails(product: Product, view: ProductCellLayout, position: Int, stoFormat: StoFormat?)
        fun onAddToShoppingListClick(product: Product)
        fun onFlashSaleFinished(productId: String)
        fun openRedirectButterFly(stoFormatOptionValue: String, stoFormatOptionType: StoFormatOptionType)
        fun onRecommendationClick(product: Product)
    }


    /* ***************** */
    /*     ViewHolder    */
    /* ***************** */

    class ProductCellViewHolder(val view: ProductCellLayout) : ViewHolder(view) {
        var countDownTimer: CountDownTimer? = null
    }


    class AlcoholBannerViewHolder(val view: View) : ViewHolder(view)

    inner class ButterFlyViewHolder(val view: View, val isUserConnected: Boolean, private val itemClickListener: ItemCallBacks?) : ViewHolder(view) {
        private val productCellLayout: ProductCellLayout = view.product_list_item as ProductCellLayout
        private var sendBrowseTag: Boolean = false
        private var currentStoButtonContentModel: StoButtonContentModel? = null
            set(value) {
                butterFlyModel?.stoButterfly?.let {
                    val productBrowsed = value?.product
                    if (productBrowsed != null && sendBrowseTag) {
                        tagManager.sendBrowseTagCriteo(it, productBrowsed)
                    }
                    sendBrowseTag = true
                }
                value?.product?.toCellModel(value.itemShoppingCart, Locale.FRANCE, AndroidResources(view.context))?.let { cellModel ->
                    productCellLayout.show()
                    productCellLayout.bind(model = cellModel, isProductReplace = false, isUserConnected = isUserConnected)
                    productCellLayout.setOnProductClickListener(addOnProductClickListener(itemClickListener, productCellLayout, position = this.adapterPosition, stoFormat = butterFlyModel?.stoButterfly, tagManager = tagManager))
                } ?: kotlin.run {
                    productCellLayout.go()
                }
                field = value
            }


        fun bind(butterFlyModel: ButterFlyModel?) {
            val buttonsViews: Map<Int, Button> = mapOf(0 to view.button_top_start, 1 to view.button_top_end, 2 to view.button_bottom_start, 3 to view.button_bottom_end)
            butterFlyModel?.let { safeButterFlyModel ->

                butterFlyModel.stoButterfly.position = 0

                Glide.with(view.context).load(butterFlyModel.stoButterfly.getBackgroundImageURL(false)).into(view.banner)
                Glide.with(view.context).load(butterFlyModel.stoButterfly.logoImageURL).into(view.logo_butterfly)

                val foreground = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    setStroke(view.context?.convertDpToPixel(2)
                                      ?: 2, safeButterFlyModel.stoButterfly.borderColor)
                }
                (view.frame_foreground as FrameLayout).foreground = foreground

                view.logo_butterfly.setOnClickListener {
                    val stoFormatOptionType = butterFlyModel.stoButterfly.optionType
                    val stoFormatOptionValue = butterFlyModel.stoButterfly.optionValue
                    if (stoFormatOptionType != null && stoFormatOptionValue != null) {
                        tagManager.sendOpenOptionTagCriteo(stoFormat = butterFlyModel.stoButterfly, stoFormatOptionType = stoFormatOptionType)
                        itemClickListener?.openRedirectButterFly(stoFormatOptionValue, stoFormatOptionType)
                    }
                }


                val rootConstraintLayout = (view.root as ConstraintLayout)
                val set = ConstraintSet()
                set.clone(rootConstraintLayout)
                if (safeButterFlyModel.buttonsButterfly.size == 1) {
                    set.connect(view.logo_butterfly.id, ConstraintSet.END, ConstraintSet.PARENT_ID, ConstraintSet.END)
                    set.applyTo(rootConstraintLayout)
                    currentStoButtonContentModel = safeButterFlyModel.buttonsButterfly[0]
                    buttonsViews.values.forEach { it.go() }

                } else {
                    set.clear(view.logo_butterfly.id, ConstraintSet.END)
                    set.applyTo(rootConstraintLayout)
                    val guidelineTop = (view.guideline_horizontal_top as Guideline)
                    val guidelineBottom = (view.guideline_horizontal as Guideline)
                    if (safeButterFlyModel.buttonsButterfly.size == 2) {
                        guidelineTop.setGuidelinePercent(0.25F)
                        guidelineBottom.setGuidelinePercent(0.75F)
                    } else {
                        guidelineTop.setGuidelinePercent(0F)
                        guidelineBottom.setGuidelinePercent(0.5F)
                    }
                    val filteredList = safeButterFlyModel.buttonsButterfly.filter { it.product != null }
                    buttonsViews.forEach { buttonView ->
                        val index = buttonView.key
                        val view = buttonView.value
                        if (index > (filteredList.size - 1)) {
                            view.go()
                        } else {
                            view.show()
                            val stoButtonContentModel = filteredList[index]
                            stoButtonContentModel.stoButtonContent.position = index
                            view.wording = stoButtonContentModel.stoButtonContent.buttonName
                            if (currentPostionButterFlyModel == -1) {
                                currentStoButtonContentModel = stoButtonContentModel
                                currentPostionButterFlyModel = 0
                            } else if (index == currentPostionButterFlyModel) {
                                currentStoButtonContentModel = stoButtonContentModel
                            }
                            view.select(stoButterfly = safeButterFlyModel.stoButterfly, isSelected = index == currentPostionButterFlyModel)
                            view.setOnClickListener { _ ->
                                currentPostionButterFlyModel = index
                                currentStoButtonContentModel = stoButtonContentModel
                                buttonsViews.forEach {
                                    if (it.value.visibility == View.VISIBLE) {
                                        it.value.select(safeButterFlyModel.stoButterfly, it.key == currentPostionButterFlyModel)
                                    }
                                }
                            }
                        }
                    }

                }
            } ?: view.go()

        }

        private fun Button.select(stoButterfly: StoButterfly, isSelected: Boolean) {
            this.setTextColor(if (isSelected) stoButterfly.buttonSelectedTextColor else stoButterfly.buttonTextColor)
            this.setBackgroundColor(if (isSelected) stoButterfly.buttonSelectedColor else stoButterfly.buttonColor)
        }
    }

    class ErrorViewHolder(val view: View) : ViewHolder(view)


    class LuckyCartViewHolder(val view: View) : ViewHolder(view)


    /* ***************** */
    /*      DiffUtil      */
    /* ***************** */

    class DiffUtilCallback(private val oldItems: List<CellProductModel>,
                           private val newItems: List<CellProductModel>) : DiffUtil.Callback() {

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldItems[oldItemPosition].product.idProduit == newItems[newItemPosition].product.idProduit
        }

        override fun getOldListSize() = oldItems.size

        override fun getNewListSize() = newItems.size

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            return oldItems[oldItemPosition].quantity == newItems[newItemPosition].quantity
        }

        override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any? {
            return newItems[newItemPosition]
        }
    }

    companion object {
        const val CRITEO_BANNER_POSITION = 3
        private fun addOnProductClickListener(itemClickListener: ItemCallBacks?, productCellLayout: ProductCellLayout, position: Int, stoFormat: StoFormat? = null, tagManager: TagManager): ProductClickListener {
            return object : ProductClickListener {


                override fun onShoppingCartQuantityClick(view: ProductCellLayout, model: CellProductModel) {
                    itemClickListener?.onShoppingCartQuantityClick(model, stoFormat)
                }

                override fun onShoppingCartClick(view: ProductCellLayout, model: CellProductModel) {
                    itemClickListener?.onShoppingCartClick(model)
                    tagManager.sendProductAddBasketCriteo(model.product, stoFormat, quantity = 1)
                }

                override fun onShowDetails(product: Product) {
                    itemClickListener?.onShowDetails(product, productCellLayout, position, stoFormat)
                    tagManager.sendOpenProductCriteo(product, stoFormat)

                }

                override fun onAddToShoppingListClick(product: Product) {
                    itemClickListener?.onAddToShoppingListClick(product)
                    tagManager.sendAddToListCriteo(stoFormat, product)

                }

                override fun onRecommendationClick(product: Product) {
                    itemClickListener?.onRecommendationClick(product)
                }
            }
        }

        fun bindFlashSale(hide: () -> Unit, show: () -> Unit, update: (Map<TimeUnit, Long>, needDay: Boolean) -> Unit, onFinished: () -> Unit, exprationDate: ZonedDateTime?, flashSale: FlashSale): CountDownTimer? {
            val endFlashSale = flashSale.endCalendar
            val now = Calendar.getInstance()
            val flashSaleBenefitExpirationDate = exprationDate?.toCalendar()
            if (flashSale.isValid(flashSaleBenefitExpirationDate)) {
                val endDateInMillis = if (flashSale.type == PLUSIEURS_JOURS) flashSaleBenefitExpirationDate?.timeInMillis else endFlashSale?.timeInMillis
                if (endDateInMillis == null) {
                    hide.invoke()
                    return null
                } else {
                    show.invoke()
                    return object : CountDownTimer(endDateInMillis - now.timeInMillis, 1000) {
                        override fun onFinish() {
                            onFinished.invoke()
                        }

                        override fun onTick(millisUntilFinished: Long) {
                            val remainingTime = millisUntilFinished.milliSecondsToTime(flashSale.type == PLUSIEURS_JOURS)
                            update.invoke(remainingTime, flashSale.type == PLUSIEURS_JOURS)
                        }
                    }.start()

                }
            } else {
                hide.invoke()
                return null
            }
        }
    }
}

fun Product.getProductIdStoTracker() = this.idProduitNtf ?: this.idProduit
