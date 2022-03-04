package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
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
import com.intermarche.moninter.databinding.DyptiqueLayoutBinding
import com.intermarche.moninter.databinding.ProductListItemBinding
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_JOURS
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.LuckyCartBannerCompose
import com.intermarche.moninter.ui.criteo.StoButtonContentModel
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.DisplayRetailMediaCompose
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DISPLAY_BANNER_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DISPLAY_BANNER_SEARCH_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DYPTIQUE_BANNER_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DYPTIQUE_BANNER_SEARCH_POSITION
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.GenericAutobindedViewHolder
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.milliSecondsToTime
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toCalendar
import com.intermarche.moninter.utils.toJavaArrayList
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlinx.android.synthetic.main.butterfly_layout.view.*
import org.threeten.bp.ZonedDateTime

@Suppress("LongParameterList")
class ProductListAdapter(
    private val context: Context,
    private var itemCallBacks: ItemCallBacks?,
    private val isProductReplace: Boolean,
    private val isUserConnected: Boolean,
    private val tagManager: TagManager,
    private val luckyCartClickListener: LuckyCartClickListener,
    private val isSearch: Boolean = false
) : RecyclerView.Adapter<ViewHolder>() {

    enum class ViewType {
        PRODUCT, LUCKY_CART, BUTTERFLY, ALCOHOL_BANNER, DYPTIQUE, DISPLAY
    }

    private var models: ArrayList<ItemListModels> = ArrayList()
    private val countDownTimers = ArrayList<CountDownTimer>()

    // Banner position, unreachable by default.
    private var bannerPosition = 100000

    // Banner display period, unreachable by default.
    private var bannerRepeatAfterPosition = Int.MAX_VALUE

    private var luckyCartBanner: LuckyCartAd? = null
    private var attachButterFly: Boolean = false
    private var containsAlcohol: Boolean = false

    private var butterFlyModel: ButterFlyModel? = null
    private var dyptiqueViewModel: DyptiqueViewModel? = null
    private var displayFormat: DisplayFormat? = null
    private var currentPostionButterFlyModel = -1

    fun setLuckyCartBanner(banner: LuckyCartAd, position: Int, repeatAfter: Int = Int.MAX_VALUE) {
        bannerPosition = position - 1
        bannerRepeatAfterPosition = repeatAfter
        luckyCartBanner = banner
        updateData(models.filterIsInstance<CellProductModel>(), attachButterFly, containsAlcohol)
    }

    private fun setupLuckyCartBanners(map: MutableMap<Int, ItemListModels>) {
        if (models.none { it is LuckyCartBannerModel }) {
            val luckyCartPositions =
                getLuckyCartPositions(models.size, bannerPosition, bannerRepeatAfterPosition)
            luckyCartPositions.forEachIndexed { indexInPositions, valueOfPostion ->
                map[valueOfPostion + indexInPositions] = LuckyCartBannerModel
            }
        }
    }

    fun <T> addBannersToModules(
        positions: List<Int>,
        originalItems: ArrayList<T>,
        itemCreator: () -> T
    ): ArrayList<T> {
        positions.forEachIndexed { indexInPositions, valueOfPostion ->
            // When we add a banner it shifts the indexes of the products
            // We need to take it in count when we add multiple banners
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
        if (models.size >= (DYPTIQUE_BANNER_POSITION + 1)) {
            if (models[DYPTIQUE_BANNER_POSITION] is ButterFlyModel) {
                if (butterFlyModel == null) models.removeAt(DYPTIQUE_BANNER_POSITION) else models[DYPTIQUE_BANNER_POSITION] =
                    butterFlyModel
                notifyItemChanged(DYPTIQUE_BANNER_POSITION)
            } else {
                attachButterFly()
            }
        }
    }

    fun setDyptique(dyptiqueViewModel: DyptiqueViewModel?) {
        this.dyptiqueViewModel = dyptiqueViewModel
        updateData(models.filterIsInstance<CellProductModel>(), attachButterFly, containsAlcohol)
    }

    fun setDisplay(displayFormat: DisplayFormat?) {
        this.displayFormat = displayFormat
        updateData(models.filterIsInstance<CellProductModel>(), attachButterFly, containsAlcohol)
    }

    private fun attachButterFly() {
        butterFlyModel?.let {
            if (models.size >= (DYPTIQUE_BANNER_POSITION + 1)) {
                models.add(DYPTIQUE_BANNER_POSITION, it)
            }
            notifyDataSetChanged()
        }
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is LuckyCartViewHolder -> {
                holder.bind(luckyCartBanner)
            }
            is ButterFlyViewHolder -> {
                holder.bind(butterFlyModel)
            }
            is GenericAutobindedViewHolder -> {
                val model = getItem(position)
                if (model is CellProductModel) {
                    val viewModel = ProductItemViewModel(
                        cellModel = model,
                        listener = addOnProductClickListener(
                            itemClickListener = itemCallBacks,
                            position = position,
                            tagManager = tagManager
                        ),
                        resources = AndroidResources(context),
                        isUserConnected = isUserConnected,
                        stoFormat = null,
                        isProductReplace = isProductReplace
                    )
                    holder.data = viewModel
                } else {
                    (model as? AutobindedViewModel)?.let {
                        holder.data = it
                    }
                }
            }
            is DisplayViewHolder -> {
                holder.bind(displayFormat)
            }
            else -> {
            }
        }
    }

    fun getItems() = models.toList()

    override fun getItemCount(): Int {
        return models.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(context)
        return when (viewType) {
            ViewType.LUCKY_CART.ordinal -> {
                luckyCartBanner?.let {
                    LuckyCartViewHolder(
                        inflater.inflate(
                            R.layout.compose_view_container,
                            parent,
                            false
                        ),
                        luckyCartClickListener
                    )
                } ?: ErrorViewHolder(context.inflate(R.layout.empty_item_layout, parent, false))
            }
            ViewType.BUTTERFLY.ordinal -> {
                ButterFlyViewHolder(
                    inflater.inflate(R.layout.butterfly_layout, parent, false),
                    isUserConnected,
                    itemCallBacks
                )
            }
            ViewType.PRODUCT.ordinal -> {
                GenericAutobindedViewHolder(ProductListItemBinding.inflate(inflater, parent, false))
            }
            ViewType.DYPTIQUE.ordinal -> {
                GenericAutobindedViewHolder(DyptiqueLayoutBinding.inflate(inflater, parent, false))
            }

            ViewType.ALCOHOL_BANNER.ordinal -> {
                AlcoholBannerViewHolder(
                    inflater.inflate(
                        R.layout.alcohol_banner_layout,
                        parent,
                        false
                    )
                )
            }
            ViewType.DISPLAY.ordinal -> {
                displayFormat?.let {
                    DisplayViewHolder(
                        inflater.inflate(
                            R.layout.compose_view_container,
                            parent,
                            false
                        ),
                        tagManager,
                        fromCalled = if (isSearch) TagManager.RetailMediaFromCalled.SEARCH
                        else TagManager.RetailMediaFromCalled.RAYON
                    )
                } ?: ErrorViewHolder(
                    inflater.inflate(
                        R.layout.empty_item_layout, parent, false
                    )
                )
            }
            else -> ErrorViewHolder(inflater.inflate(R.layout.empty_item_layout, parent, false))
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is CellProductModel -> ViewType.PRODUCT.ordinal
            is ButterFlyModel -> ViewType.BUTTERFLY.ordinal
            is LuckyCartBannerModel -> ViewType.LUCKY_CART.ordinal
            is AlcoholBannerModel -> ViewType.ALCOHOL_BANNER.ordinal
            is DyptiqueViewModel -> ViewType.DYPTIQUE.ordinal
            is DisplayViewModel -> ViewType.DISPLAY.ordinal

            else -> -1
        }
    }

    private fun getItem(position: Int): ItemListModels {
        return models[position]
    }

    fun updateData(
        models: List<CellProductModel>,
        attachButterFly: Boolean = true,
        containsAlcohol: Boolean = false
    ) {
        val oldModels = this.models.toList()
        this.models = models.toJavaArrayList()

        this.attachButterFly = attachButterFly
        this.containsAlcohol = containsAlcohol

        if (attachButterFly) {
            attachButterFly()
        }

// order is important
        val dynamicPositionItems: MutableMap<Int, ItemListModels> = mutableMapOf()
        displayFormat?.let {
            dynamicPositionItems[if (isSearch) DISPLAY_BANNER_SEARCH_POSITION - 1 else DISPLAY_BANNER_POSITION - 1] =
                DisplayViewModel(it)
        }
        dyptiqueViewModel?.let {
            dynamicPositionItems[
                (
                    if (isSearch) DYPTIQUE_BANNER_SEARCH_POSITION
                    else DYPTIQUE_BANNER_POSITION
                    ) - 1
            ] =
                it
        }

        luckyCartBanner?.let {
            setupLuckyCartBanners(dynamicPositionItems)
        }

        if (containsAlcohol) {
            dynamicPositionItems[getAlcoholBannerPositions(this.models.size) - 1] =
                AlcoholBannerModel
        }

        dynamicPositionItems.keys.sorted().forEach {
            val itemListModel = dynamicPositionItems[it]
            if (models.size > it + 1 && itemListModel != null) {
                this.models.add(it, itemListModel)
            }
        }
        DiffUtil.calculateDiff(
            DiffUtilCallBack(
                newItems = this.models.toList(),
                oldItems = oldModels
            )
        )
            .dispatchUpdatesTo(this)
    }

    fun getAlcoholBannerPositions(size: Int): Int {
        return if (size > 6) 6 else size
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
        fun onShowDetails(
            productItemViewModel: ProductItemViewModel,
            view: ViewGroup,
            position: Int,
            stoFormat: StoFormat?
        )

        fun onAddToShoppingListClick(product: Product)
        fun onFlashSaleFinished(productId: String)
        fun openRedirectButterFly(
            stoFormatOptionValue: String,
            stoFormatOptionType: StoFormatOptionType
        )

        fun onRecommendationClick(product: Product)
    }

    interface LuckyCartClickListener {
        fun onAdClicked(luckyCartAd: LuckyCartAd)
    }

    /* ***************** */
    /*     ViewHolder    */
    /* ***************** */

    class AlcoholBannerViewHolder(val view: View) : ViewHolder(view)

    inner class ButterFlyViewHolder(
        val view: View,
        val isUserConnected: Boolean,
        private val itemClickListener: ItemCallBacks?
    ) : ViewHolder(view) {
        private val productItemBinding = ProductListItemBinding.bind(view.product_list_item)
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
                value?.product?.toCellModel(
                    value.itemShoppingCart,
                    countryLocale,
                    AndroidResources(view.context)
                )?.let { cellModel ->
                    val productItemViewModel = ProductItemViewModel(
                        cellModel = cellModel,
                        resources = AndroidResources(context),
                        listener = addOnProductClickListener(
                            itemClickListener,
                            position = this.adapterPosition,
                            tagManager = tagManager
                        ),
                        stoFormat = butterFlyModel?.stoButterfly,
                        isUserConnected = isUserConnected
                    )
                    productItemBinding.model = productItemViewModel
                    productItemBinding.root.show()
                } ?: kotlin.run {
                    productItemBinding.root.go()
                }
                field = value
            }

        fun bind(butterFlyModel: ButterFlyModel?) {
            val buttonsViews: Map<Int, Button> = mapOf(
                0 to view.button_top_start,
                1 to view.button_top_end,
                2 to view.button_bottom_start,
                3 to view.button_bottom_end
            )
            butterFlyModel?.let { safeButterFlyModel ->

                butterFlyModel.stoButterfly.position = 0

                Glide.with(view.context)
                    .load(butterFlyModel.stoButterfly.getBackgroundImageURL(false))
                    .into(view.banner)
                Glide.with(view.context).load(butterFlyModel.stoButterfly.logoImageURL)
                    .into(view.logo_butterfly)

                val foreground = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    setStroke(
                        view.context?.convertDpToPixel(2)
                            ?: 2,
                        safeButterFlyModel.stoButterfly.borderColor
                    )
                }
                (view.frame_foreground as FrameLayout).foreground = foreground

                view.logo_butterfly.setOnClickListener {
                    val stoFormatOptionType = butterFlyModel.stoButterfly.optionType
                    val stoFormatOptionValue = butterFlyModel.stoButterfly.optionValue
                    if (stoFormatOptionType != null && stoFormatOptionValue != null) {
                        tagManager.sendOpenOptionTagCriteo(
                            stoFormat = butterFlyModel.stoButterfly,
                            stoFormatOptionType = stoFormatOptionType
                        )
                        itemClickListener?.openRedirectButterFly(
                            stoFormatOptionValue,
                            stoFormatOptionType
                        )
                    }
                }

                val rootConstraintLayout = (view.root as ConstraintLayout)
                val set = ConstraintSet()
                set.clone(rootConstraintLayout)
                if (safeButterFlyModel.buttonsButterfly.size == 1) {
                    set.connect(
                        view.logo_butterfly.id,
                        ConstraintSet.END,
                        ConstraintSet.PARENT_ID,
                        ConstraintSet.END
                    )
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
                    val filteredList =
                        safeButterFlyModel.buttonsButterfly.filter { it.product != null }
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
                            view.select(
                                stoButterfly = safeButterFlyModel.stoButterfly,
                                isSelected = index == currentPostionButterFlyModel
                            )
                            view.setOnClickListener { _ ->
                                currentPostionButterFlyModel = index
                                currentStoButtonContentModel = stoButtonContentModel
                                buttonsViews.forEach {
                                    if (it.value.visibility == View.VISIBLE) {
                                        it.value.select(
                                            safeButterFlyModel.stoButterfly,
                                            it.key == currentPostionButterFlyModel
                                        )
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

    inner class ErrorViewHolder(val view: View) : ViewHolder(view)
    class DisplayViewHolder(
        val view: View,
        val tagManager: TagManager,
        val fromCalled: TagManager.RetailMediaFromCalled
    ) : ViewHolder(view) {
        fun bind(displayFormat: DisplayFormat?) {
            (view as? ComposeView)?.setContent {
                DisplayRetailMediaCompose(
                    displayFormat = displayFormat,
                    tagManager = tagManager,
                    fromCalled = fromCalled
                )
            }
        }
    }

    class LuckyCartViewHolder(
        val view: View,
        private val luckyCartClickListener: LuckyCartClickListener
    ) : ViewHolder(view) {
        fun bind(luckyCartAd: LuckyCartAd?) {
            (view as? ComposeView)?.setContent {
                LuckyCartBannerCompose(
                    luckyCartAd = luckyCartAd,
                    inList = true,
                    onLuckyCartAdCLick = {
                        luckyCartClickListener.onAdClicked(it)
                    }
                )
            }
        }
    }

    /* ***************** */
    /*      DiffUtil      */
    /* ***************** */
    class DiffUtilCallBack(
        private val oldItems: List<ItemListModels>,
        private val newItems: List<ItemListModels>
    ) : DiffUtil.Callback() {
        override fun getOldListSize(): Int {
            return oldItems.size
        }

        override fun getNewListSize(): Int {
            return newItems.size
        }

        override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldItem = oldItems[oldItemPosition]
            val newItem = newItems[newItemPosition]
            return if (newItem is CellProductModel && oldItem is CellProductModel)
                newItem.product.itemId == oldItem.product.itemId
            else oldItem == newItem
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldItem = oldItems[oldItemPosition]
            val newItem = newItems[newItemPosition]
            return if (newItem is CellProductModel && oldItem is CellProductModel)
                newItem.quantity == oldItem.quantity
            else oldItem == newItem
        }

        override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int): Any {
            return newItems[newItemPosition]
        }
    }

    companion object {
        private fun addOnProductClickListener(
            itemClickListener: ItemCallBacks?,
            position: Int,
            tagManager: TagManager
        ): FavouriteProductsViewModel.ProductRegularListener {
            return object : FavouriteProductsViewModel.ProductRegularListener {

                override fun onShoppingCartQuantityClick(
                    model: CellProductModel,
                    stoFormat: StoFormat?
                ) {
                    itemClickListener?.onShoppingCartQuantityClick(model, stoFormat)
                }

                override fun onShoppingCartClick(model: CellProductModel, stoFormat: StoFormat?) {
                    itemClickListener?.onShoppingCartClick(model)
                    tagManager.sendProductAddBasketCriteo(model.product, stoFormat, quantity = 1)
                }

                override fun onShowDetails(
                    productItemViewModel: ProductItemViewModel,
                    productCellLayout: ViewGroup,
                    stoFormat: StoFormat?
                ) {
                    itemClickListener?.onShowDetails(
                        productItemViewModel,
                        productCellLayout,
                        position,
                        stoFormat
                    )
                    tagManager.sendOpenProductCriteo(
                        productItemViewModel.cellModel.product,
                        stoFormat
                    )
                }

                override fun onAddToFavouriteListClick(product: Product, stoFormat: StoFormat?) {
                    itemClickListener?.onAddToShoppingListClick(product)
                    tagManager.sendAddToListCriteo(stoFormat, product)
                }

                override fun onRecommendationClick(product: Product) {
                    itemClickListener?.onRecommendationClick(product)
                }
            }
        }

        fun bindFlashSale(
            hide: () -> Unit,
            show: () -> Unit,
            update: (Map<TimeUnit, Long>, needDay: Boolean) -> Unit,
            onFinished: () -> Unit,
            exprationDate: ZonedDateTime?,
            flashSale: FlashSale
        ): CountDownTimer? {
            val endFlashSale = flashSale.endCalendar?.toCalendar()
            val now = Calendar.getInstance()
            if (flashSale.isValid(exprationDate)) {
                val endDateInMillis =
                    if (flashSale.type == PLUSIEURS_JOURS) exprationDate?.toCalendar()?.timeInMillis
                    else endFlashSale?.timeInMillis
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
                            val remainingTime =
                                millisUntilFinished.milliSecondsToTime(flashSale.type == PLUSIEURS_JOURS)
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
