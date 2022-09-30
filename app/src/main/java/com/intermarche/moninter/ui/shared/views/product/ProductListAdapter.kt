package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.compose.ui.platform.ComposeView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.DiptyqueLayoutBinding
import com.intermarche.moninter.databinding.DiptyqueV2LayoutBinding
import com.intermarche.moninter.databinding.ProductListItemBinding
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_JOURS
import com.intermarche.moninter.domain.retailmedia.DisplayFormat
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.LuckyCartBannerCompose
import com.intermarche.moninter.ui.favourite.FavouriteProductsViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueV1ViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueV2ViewModel
import com.intermarche.moninter.ui.shared.retailmedia.DiptyqueViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel
import com.intermarche.moninter.ui.shared.views.DisplayRetailMediaCompose
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DIPTYQUE_BANNER_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DIPTYQUE_BANNER_SEARCH_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DISPLAY_BANNER_POSITION
import com.intermarche.moninter.ui.shared.views.product.BannerConfig.DISPLAY_BANNER_SEARCH_POSITION
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.databinding.GenericAutobindedViewHolder
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.milliSecondsToTime
import com.intermarche.moninter.utils.toCalendar
import com.intermarche.moninter.utils.toJavaArrayList
import java.util.Calendar
import java.util.concurrent.TimeUnit
import org.threeten.bp.ZonedDateTime

@Suppress("LongParameterList", "TooManyFunctions")
class ProductListAdapter(
    private val context: Context,
    private var itemCallBacks: ItemCallBacks?,
    private val isProductReplace: Boolean,
    private val isUserConnected: Boolean,
    private val tagManager: TagManager,
    private val luckyCartClickListener: LuckyCartClickListener,
    private val isSearch: Boolean = false,
    private val onErrorAction: (Int) -> Unit
) : RecyclerView.Adapter<ViewHolder>() {

    enum class ViewType {
        PRODUCT, LUCKY_CART, ALCOHOL_BANNER, DIPTYQUEV1, DISPLAY, LOADER, ERROR, DIPTYQUEV2
    }

    private var displayedModels: List<ItemListModels> = emptyList()
    private var toDisplayModels: List<ItemListModels> = emptyList()

    private val countDownTimers = ArrayList<CountDownTimer>()

    // Banner position, unreachable by default.
    private var bannerPosition = 100000

    // Banner display period, unreachable by default.
    private var bannerRepeatAfterPosition = Int.MAX_VALUE

    private var luckyCartBanner: LuckyCartAd? = null
    private var containsAlcohol: Boolean = false

    private var diptyqueViewModel: DiptyqueViewModel? = null
    private var displayFormat: DisplayFormat? = null

    fun setLuckyCartBanner(banner: LuckyCartAd, position: Int, repeatAfter: Int = Int.MAX_VALUE) {
        bannerPosition = position - 1
        bannerRepeatAfterPosition = repeatAfter
        luckyCartBanner = banner
        updateData(toDisplayModels.filterIsInstance<CellProductModel>(), containsAlcohol)
    }

    private fun setupLuckyCartBanners(
        models: List<ItemListModels>,
        map: MutableMap<Int, ItemListModels>
    ) {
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

    fun setDiptyque(diptyqueViewModel: DiptyqueViewModel?) {
        this.diptyqueViewModel = diptyqueViewModel
        updateData(toDisplayModels.filterIsInstance<CellProductModel>(), containsAlcohol)
    }

    fun setDisplay(displayFormat: DisplayFormat?) {
        this.displayFormat = displayFormat
        updateData(toDisplayModels.filterIsInstance<CellProductModel>(), containsAlcohol)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        when (holder) {
            is LuckyCartViewHolder -> {
                holder.bind(luckyCartBanner)
            }
            is GenericAutobindedViewHolder -> {
                val model = getItem(position)
                if (model is CellProductModel) {
                    val viewModel = ProductItemViewModel(
                        cellModel = model,
                        listener = addOnProductClickListener(
                            itemClickListener = itemCallBacks,
                            position = position
                        ),
                        resources = AndroidResources(context),
                        isUserConnected = isUserConnected,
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
            is ErrorHolder -> {
                val errorModel = getItem(position)
                if (errorModel is ErrorListItem) {
                    holder.setErrorMessage(message = errorModel.errorString)
                }
            }
            else -> {
            }
        }
    }

    fun getItems() = displayedModels.toList()

    override fun getItemCount(): Int {
        return displayedModels.size
    }

    @Suppress("LongMethod")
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
                } ?: createErrorHolder(inflater = inflater, parent = parent)
            }
            ViewType.PRODUCT.ordinal -> {
                GenericAutobindedViewHolder(ProductListItemBinding.inflate(inflater, parent, false))
            }
            ViewType.DIPTYQUEV1.ordinal -> {
                GenericAutobindedViewHolder(DiptyqueLayoutBinding.inflate(inflater, parent, false))
            }
            ViewType.DIPTYQUEV2.ordinal -> {
                GenericAutobindedViewHolder(
                    DiptyqueV2LayoutBinding.inflate(
                        inflater,
                        parent,
                        false
                    )
                )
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
                } ?: createErrorHolder(inflater = inflater, parent = parent)
            }
            ViewType.LOADER.ordinal -> {
                LoadingHolder(
                    inflater.inflate(
                        R.layout.view_paging_adapter_default_loading,
                        parent,
                        false
                    )
                )
            }
            else -> {
                createErrorHolder(inflater = inflater, parent = parent)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is CellProductModel -> ViewType.PRODUCT.ordinal
            is LuckyCartBannerModel -> ViewType.LUCKY_CART.ordinal
            is AlcoholBannerModel -> ViewType.ALCOHOL_BANNER.ordinal
            is DiptyqueV1ViewModel -> ViewType.DIPTYQUEV1.ordinal
            is DiptyqueV2ViewModel -> ViewType.DIPTYQUEV2.ordinal
            is DisplayViewModel -> ViewType.DISPLAY.ordinal
            is LoaderListItem -> ViewType.LOADER.ordinal
            is ErrorListItem -> ViewType.ERROR.ordinal
            else -> -1
        }
    }

    private fun getItem(position: Int): ItemListModels {
        return displayedModels[position]
    }

    fun updateData(
        models: List<CellProductModel>,
        containsAlcohol: Boolean = false,
        forceUpdate: Boolean = false
    ) {
        val updatedModels: ArrayList<ItemListModels> = models.toJavaArrayList()
        this.containsAlcohol = containsAlcohol

// order is important
        val dynamicPositionItems: MutableMap<Int, ItemListModels> = mutableMapOf()
        displayFormat?.let {
            dynamicPositionItems[if (isSearch) DISPLAY_BANNER_SEARCH_POSITION - 1 else DISPLAY_BANNER_POSITION - 1] =
                DisplayViewModel(it)
        }
        diptyqueViewModel?.let {
            dynamicPositionItems[
                (
                    if (isSearch) DIPTYQUE_BANNER_SEARCH_POSITION
                    else DIPTYQUE_BANNER_POSITION
                    ) - 1
            ] =
                it
        }

        luckyCartBanner?.let {
            setupLuckyCartBanners(updatedModels, dynamicPositionItems)
        }

        if (containsAlcohol) {
            dynamicPositionItems[getAlcoholBannerPositions(updatedModels.size) - 1] =
                AlcoholBannerModel
        }

        dynamicPositionItems.keys.sorted().forEach {
            val itemListModel = dynamicPositionItems[it]
            if (models.size > it + 1 && itemListModel != null) {
                updatedModels.add(it, itemListModel)
            }
        }

        toDisplayModels = updatedModels
        if (forceUpdate) {
            notifyDataSetChanged()
        } else {
            DiffUtil.calculateDiff(
                DiffUtilCallBack(
                    newItems = toDisplayModels,
                    oldItems = displayedModels
                )
            )
                .dispatchUpdatesTo(this)
        }
        displayedModels = toDisplayModels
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

    fun setLoader(loading: Boolean, recyclerView: RecyclerView) {
        val models = toDisplayModels.toMutableList()
        models.removeAll { it is LoaderListItem }
        if (loading) {
            models.add(LoaderListItem)
        }

        toDisplayModels = models
        recyclerView.post {
            DiffUtil.calculateDiff(
                DiffUtilCallBack(
                    newItems = toDisplayModels,
                    oldItems = displayedModels
                )
            )
                .dispatchUpdatesTo(this)
            displayedModels = toDisplayModels
        }
    }

    fun setError(error: String?, recyclerView: RecyclerView) {
        val models = toDisplayModels.toMutableList()
        models.removeAll { it is ErrorListItem }
        if (error != null) {
            models.add(ErrorListItem(errorString = error))
        }
        toDisplayModels = models
        recyclerView.post {
            DiffUtil.calculateDiff(
                DiffUtilCallBack(
                    newItems = toDisplayModels,
                    oldItems = displayedModels
                )
            )
                .dispatchUpdatesTo(this)
            displayedModels = toDisplayModels
        }
    }

    private fun createErrorHolder(
        inflater: LayoutInflater,
        parent: ViewGroup
    ): RecyclerView.ViewHolder {
        return ErrorHolder(
            itemView = inflater.inflate(
                R.layout.view_paging_adapter_error_message,
                parent,
                false
            ),
            onRetry = {
                onErrorAction(it.absoluteAdapterPosition)
            }
        )
    }

    /* ******************** */
    /*  ItemCallBacks */
    /* ******************** */

    interface ItemCallBacks {
        fun onShoppingCartClick(model: CellProductModel)
        fun onShoppingCartQuantityClick(model: CellProductModel)
        fun onQuickViewOpen(position: Int, product: Product)
        fun onQuickViewClose(position: Int)
        fun onShowDetails(
            productItemViewModel: ProductItemViewModel,
            view: ViewGroup,
            position: Int
        )

        fun onAddToShoppingListClick(product: Product)
        fun onFlashSaleFinished(productId: String)
        fun onRecommendationClick(product: Product)
    }

    interface LuckyCartClickListener {
        fun onAdClicked(luckyCartAd: LuckyCartAd)
    }

    /* ***************** */
    /*     ViewHolder    */
    /* ***************** */

    class AlcoholBannerViewHolder(val view: View) : ViewHolder(view)
    class ErrorHolder(itemView: View, onRetry: (ErrorHolder) -> Unit) :
        RecyclerView.ViewHolder(itemView) {

        private val errorTextView: TextView = itemView.findViewById(R.id.error_message)
        private val retryButton: Button = itemView.findViewById(R.id.retry_button)

        init {
            retryButton.setOnClickListener {
                onRetry(this)
            }
        }

        fun setErrorMessage(message: CharSequence?) {
            errorTextView.wording = message
        }
    }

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

    class LoadingHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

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
            return if (newItem is CellProductModel && oldItem is CellProductModel) {
                newItem.product.itemId == oldItem.product.itemId
            } else oldItem == newItem
        }

        override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
            val oldItem = oldItems[oldItemPosition]
            val newItem = newItems[newItemPosition]
            return if (newItem is CellProductModel && oldItem is CellProductModel) {
                newItem.quantity == oldItem.quantity && oldItem.product == newItem.product
            } else oldItem == newItem
        }
    }

    companion object {
        private fun addOnProductClickListener(
            itemClickListener: ItemCallBacks?,
            position: Int
        ): FavouriteProductsViewModel.ProductRegularListener {
            return object : FavouriteProductsViewModel.ProductRegularListener {

                override fun onShoppingCartQuantityClick(
                    model: CellProductModel,
                    auctionId: String?
                ) {
                    itemClickListener?.onShoppingCartQuantityClick(model)
                }

                override fun onShoppingCartClick(model: CellProductModel, auctionId: String?) {
                    itemClickListener?.onShoppingCartClick(model)
                }

                override fun onShowDetails(
                    productItemViewModel: ProductItemViewModel,
                    productCellLayout: ViewGroup
                ) {
                    itemClickListener?.onShowDetails(
                        productItemViewModel,
                        productCellLayout,
                        position
                    )
                }

                override fun onAddToFavouriteListClick(product: Product) {
                    itemClickListener?.onAddToShoppingListClick(product)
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
                                millisUntilFinished.milliSecondsToTime(
                                    flashSale.type == PLUSIEURS_JOURS
                                )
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
