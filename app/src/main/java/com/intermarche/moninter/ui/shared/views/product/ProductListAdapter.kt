package com.intermarche.moninter.ui.shared.views.product

import android.content.Context
import android.view.View
import android.content.res.Resources
import android.os.CountDownTimer
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.DiffUtil.DiffResult
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.intermarche.moninter.R
import com.intermarche.moninter.data.advertisement.AdClickAction
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.data.advertisement.OnAdClickListener
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.FlashSale
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.CHAQUE_JOUR
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_HEURES
import com.intermarche.moninter.domain.product.details.TYPE_FLASH_SALE.PLUSIEURS_JOURS
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping.isFlashSaleEnabled
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.milliSecondsToTime
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.toCalendar
import com.intermarche.moninter.utils.toJavaArrayList
import kotlinx.android.synthetic.main.binded_product_list_item.view.*
import org.threeten.bp.ZonedDateTime
import java.text.NumberFormat
import java.util.Calendar
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeUnit.DAYS
import java.util.concurrent.TimeUnit.HOURS
import java.util.concurrent.TimeUnit.MINUTES
import java.util.concurrent.TimeUnit.SECONDS

class ProductListAdapter(private val context: Context,
                         onItemClickListener: OnItemClickListener,
                         private val isProductReplace: Boolean,
                         private val isUserConnected: Boolean) : RecyclerView.Adapter<ViewHolder>() {

    private var itemClickListener: OnItemClickListener = onItemClickListener

    private enum class ViewType {
        EXPANDED, COLLAPSED, LUCKY_CART
    }

    private var models: ArrayList<ProductCellLayout.Model> = ArrayList()
    private val viewsExpanded = mutableSetOf<String>()

    var luckyCartBanner: Banner? = null
        set(value) {
            field = value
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
                                                              },
                                                              onFinished = {
                                                                  models.removeAt(position)
                                                                  notifyDataSetChanged()
                                                              },
                                                              flashSale = it,
                                                              show = {
                                                                  flashSaleContainer.show(true)
                                                              },
                                                              exprationDate = benefit.expirationDate,
                                                              update = { remainingTime, needDay ->
                                                                  if (needDay) {
                                                                      flashSaleContainer.flash_sell_chronometer.text = resources?.getString(R.string.flash_chrono_withDay, remainingTime[DAYS], remainingTime[HOURS], remainingTime[MINUTES], remainingTime[SECONDS])
                                                                              ?: ""
                                                                  } else {
                                                                      flashSaleContainer.flash_sell_chronometer.text = resources?.getString(R.string.flash_chrono_withoutDay, remainingTime[HOURS], remainingTime[MINUTES], remainingTime[SECONDS])
                                                                              ?: ""
                                                                  }

                                                              })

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
                        itemClickListener.onQuickViewClose(holder.adapterPosition)
                    }

                    override fun onQuickViewOpen(model: ProductCellLayout.Model) {
                        viewsExpanded.add(model.product.idProduit)
                        notifyItemChanged(holder.adapterPosition)
                        itemClickListener.onQuickViewOpen(holder.adapterPosition, model.product)
                    }

                    override fun onShoppingCartQuantityClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                        itemClickListener.onShoppingCartQuantityClick(model)
                    }

                    override fun onShoppingCartClick(view: ProductCellLayout, model: ProductCellLayout.Model) {
                        itemClickListener.onShoppingCartClick(model)
                    }

                    override fun onShowDetails(product: Product) {
                        itemClickListener.onShowDetails(product, holder.view, position)
                    }

                    override fun onAddToShoppingListClick(product: Product) {
                        itemClickListener.onAddToShoppingListClick(product)
                    }
                })
            }
        } else {
            holder.setIsRecyclable(false)
        }
    }

    fun getItems() = models.toList()

    override fun getItemCount(): Int {
        if (luckyCartBanner != null && models.size > 1) {
            return models.size + 1 + (models.size - 2) / 30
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
        return if (luckyCartBanner != null && position % 30 == 2) {
            ViewType.LUCKY_CART.ordinal
        } else if (viewsExpanded.contains(getItem(position).product.idProduit))
            ViewType.EXPANDED.ordinal
        else
            ViewType.COLLAPSED.ordinal
    }

    private fun getItem(position: Int): ProductCellLayout.Model {
        return if (position > 2 && luckyCartBanner != null) {
            val positionLc = position - 1 - (position - 2) / 30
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

    }


    /* ******************** */
    /*  OnItemClickListener */
    /* ******************** */

    interface OnItemClickListener {
        fun onShoppingCartClick(model: ProductCellLayout.Model)
        fun onShoppingCartQuantityClick(model: ProductCellLayout.Model)
        fun onQuickViewOpen(position: Int, product: Product)
        fun onQuickViewClose(position: Int)
        fun onShowDetails(product: Product, view: ProductCellLayout, position: Int)
        fun onAddToShoppingListClick(product: Product)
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

