package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.os.CountDownTimer
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.DiffUtil.DiffResult
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.intermarche.moninter.R
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_JOURS
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping.isFlashSaleEnabled
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.milliSecondsToTime
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toCalendar
import com.intermarche.moninter.utils.toJavaArrayList
import kotlinx.android.synthetic.main.binded_flash_sale.view.*
import org.threeten.bp.ZonedDateTime
import java.util.Calendar
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeUnit.DAYS
import java.util.concurrent.TimeUnit.HOURS
import java.util.concurrent.TimeUnit.MINUTES
import java.util.concurrent.TimeUnit.SECONDS

class ProductListAdapter(private val context: Context,
                         itemCallBacks: ItemCallBacks?,
                         private val isProductReplace: Boolean,
                         private val isUserConnected: Boolean) : RecyclerView.Adapter<ViewHolder>() {

    private var itemCallBacks: ItemCallBacks? = itemCallBacks

    private enum class ViewType {
        EXPANDED, COLLAPSED, LUCKY_CART
    }

    private var models: ArrayList<ProductCellLayout.Model> = ArrayList()
    private val viewsExpanded = mutableSetOf<String>()
    private val countDownTimers = ArrayList<CountDownTimer>()

    //Banner position, unreachable by default.
    private var bannerPosition = 100000
    //Banner display period, unreachable by default.
    private var bannerRepeatAfterPosition = Int.MAX_VALUE

    private var luckyCartBanner: Banner? = null

    fun setLuckyCartBanner(banner: Banner, position: Int, repeatAfter: Int = Int.MAX_VALUE) {
        bannerPosition = position
        bannerRepeatAfterPosition = repeatAfter
        luckyCartBanner = banner
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is ProductCellViewHolder) {
            val model = getItem(position)
            holder.view.apply {
                bind(getItem(position), holder.isExpanded, isProductReplace, isUserConnected = isUserConnected)
                if (holder.countDownTimer != null) {
                    holder.countDownTimer?.cancel()
                }
                model.product.benefits.firstOrNull()?.let { benefit ->
                    benefit.flashSale?.let {
                        holder.countDownTimer = bindFlashSale(hide =
                                                              {
                                                                  flashSaleContainer.go()
                                                                  flashSaleContainer.flash_sale_number.text = ""

                                                              },
                                                              onFinished = {
                                                                  models.removeAt(position)
                                                                  notifyDataSetChanged()
                                                                  itemCallBacks?.onFlashSaleFinished(model.product.idProduit)
                                                              },
                                                              flashSale = it,
                                                              show = {
                                                                  flashSaleContainer.show(true)
                                                                  flashSaleContainer.flash_sale_number.text = resources?.getString(R.string.flash_sale_stock, model.product.stock)
                                                                          ?: ""
                                                              },
                                                              exprationDate = benefit.expirationDate,
                                                              update = { remainingTime, needDay ->
                                                                  if (needDay) {
                                                                      flashSaleContainer.flash_sale_chronometer.text = resources?.getString(R.string.flash_chrono_withDay, remainingTime[DAYS], remainingTime[HOURS], remainingTime[MINUTES], remainingTime[SECONDS])
                                                                              ?: ""
                                                                  } else {
                                                                      flashSaleContainer.flash_sale_chronometer.text = resources?.getString(R.string.flash_chrono_withoutDay, remainingTime[HOURS], remainingTime[MINUTES], remainingTime[SECONDS])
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
                setOnProductClickListener(object : ProductCellLayout.ProductClickListener {

                    override fun onQuickViewClose(model: ProductCellLayout.Model) {
                        viewsExpanded.remove(model.product.idProduit)
                        notifyItemChanged(holder.adapterPosition)
                        itemCallBacks?.onQuickViewClose(holder.adapterPosition)
                    }

                    override fun onQuickViewOpen(model: ProductCellLayout.Model) {
                        viewsExpanded.add(model.product.idProduit)
                        notifyItemChanged(holder.adapterPosition)
                        itemCallBacks?.onQuickViewOpen(holder.adapterPosition, model.product)
                    }

                    override fun onShoppingCartQuantityClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                        itemCallBacks?.onShoppingCartQuantityClick(model)
                    }

                    override fun onShoppingCartClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                        itemCallBacks?.onShoppingCartClick(model)
                    }

                    override fun onShowDetails(product: Product) {
                        itemCallBacks?.onShowDetails(product, holder.view, position)
                    }

                    override fun onAddToShoppingListClick(product: Product) {
                        itemCallBacks?.onAddToShoppingListClick(product)
                    }
                })
            }
        } else {
            holder.setIsRecyclable(false)
        }
    }

    fun getItems() = models.toList()

    override fun getItemCount(): Int {
        // if the list contains ads then item count should be products count + number of ads in list
        // ads are only available after the first selected ad position
        if (luckyCartBanner != null && models.size >= bannerPosition) {
            //ads could be repeated periodically, for example 2 .. 32 .. 62
            //in that case 2 is the desired position, and 30 is the period
            return models.size + 1 + (models.size - bannerPosition) / bannerRepeatAfterPosition
        }
        return models.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        if (viewType == ViewType.LUCKY_CART.ordinal) {
            luckyCartBanner?.let {
                return LuckyCartViewHolder(it.getView(context))
            }

        }

        return ProductCellViewHolder(context.inflate(R.layout.product_list_item, parent) as ProductCellLayout,
                                     viewType == ViewType.EXPANDED.ordinal)

    }

    override fun getItemViewType(position: Int): Int {
        // the ad position can be determined by it's period and the selected position: position % period = ad position
        // for example 62 % 30 = 2 <- that's the position
        return if (luckyCartBanner != null && position % bannerRepeatAfterPosition == bannerPosition) {
            ViewType.LUCKY_CART.ordinal
        } else if (viewsExpanded.contains(getItem(position).product.idProduit))
            ViewType.EXPANDED.ordinal
        else
            ViewType.COLLAPSED.ordinal
    }

    private fun getItem(position: Int): ProductCellLayout.Model {
        return if (position > bannerPosition && luckyCartBanner != null) {
            val positionLc = position - 1 - (position - bannerPosition) / bannerRepeatAfterPosition
            models[positionLc]
        } else {
            models[position]
        }

    }

    fun updateData(models: List<ProductCellLayout.Model>, diff: DiffResult? = null) {
        this.models = models.toJavaArrayList()
        diff?.dispatchUpdatesTo(this) ?: notifyDataSetChanged()
    }

    fun clear() {
        updateData(listOf())
        clearTimers()
    }

    fun clearTimers (){
        countDownTimers.forEach {
            it.cancel()
        }
        countDownTimers.clear()
    }

    /* ******************** */
    /*  ItemCallBacks */
    /* ******************** */

    interface ItemCallBacks {
        fun onShoppingCartClick(model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(model: ProductCellLayout.Model)
        fun onQuickViewOpen(position: Int, product: Product)
        fun onQuickViewClose(position: Int)
        fun onShowDetails(product: Product, view: ProductCellLayout, position: Int)
        fun onAddToShoppingListClick(product: Product)
        fun onFlashSaleFinished(productId: String)
    }


    /* ***************** */
    /*     ViewHolder    */
    /* ***************** */

    class ProductCellViewHolder(val view: ProductCellLayout, var isExpanded: Boolean) : ViewHolder(view) {
        var countDownTimer: CountDownTimer? = null
    }

    class LuckyCartViewHolder(val view: View) : ViewHolder(view)


    /* ***************** */
    /*      DiffUtil      */
    /* ***************** */

    class DiffUtilCallback(private val oldItems: List<ProductCellLayout.Model>,
                           private val newItems: List<ProductCellLayout.Model>) : DiffUtil.Callback() {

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
        fun bindFlashSale(hide: () -> Unit, show: () -> Unit, update: (Map<TimeUnit, Long>, needDay: Boolean) -> Unit, onFinished: () -> Unit, exprationDate: ZonedDateTime?, flashSale: FlashSale): CountDownTimer? {
            if (!isFlashSaleEnabled()) {
                hide.invoke()
                return null
            }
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

