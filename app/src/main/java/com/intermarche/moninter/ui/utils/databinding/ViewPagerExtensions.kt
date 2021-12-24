package com.intermarche.moninter.ui.utils.databinding

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import androidx.databinding.ViewDataBinding
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.widget.fresco.adapter.PagerViewHolder
import com.intermarche.moninter.ui.widget.fresco.adapter.RecyclingPagerAdapter

/* *********************************************
 * Adapters
 * *********************************************/

@BindingAdapter(
    "autobind",
    "currentPage",
    "pageWidthPercent",
    "pageChangedEvent",
    requireAll = false
)
fun autobindPager(
    view: ViewPager,
    viewModels: List<AutobindedViewModel>,
    currentPage: Int?,
    pageWidthPercent: Number?,
    pageChangedEvent: InverseBindingListener?
) {

    if (view.getTag(R.id.binding_init_was_done) as? Boolean != true) {
        view.addOnPageChangeListener(object : OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {}

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                pageChangedEvent?.onChange()
            }
        })
        view.setTag(R.id.binding_init_was_done, true)
    }

    val adapter = view.adapter as? PagerAutoBindedAdapter
        ?: PagerAutoBindedAdapter(view.context).also { view.adapter = it }

    pageWidthPercent?.run {
        adapter.pageWidth = this.toFloat()
    }

    adapter.models = viewModels

    currentPage?.let { view.currentItem = it }
}

@InverseBindingAdapter(attribute = "currentPage", event = "pageChangedEvent")
fun captureCurrentPage(view: ViewPager) = view.currentItem

/* *********************************************
 * Internal
 * *********************************************/

class PagerAutoBindedAdapter(context: Context) : RecyclingPagerAdapter<AutobindedViewHolder>() {

    var pageWidth: Float = 1F

    private val inflater = LayoutInflater.from(context)

    var models: List<AutobindedViewModel> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun getItemViewType(position: Int): Int {
        return models[position].layout
    }

    override fun onCreateViewHolder(parent: ViewGroup?, viewType: Int): AutobindedViewHolder {
        val binding = DataBindingUtil.inflate<ViewDataBinding>(inflater, viewType, parent, false)
        return AutobindedViewHolder(binding)
    }

    override fun getItemCount(): Int = models.count()

    override fun onBindViewHolder(holder: AutobindedViewHolder, position: Int) {
        holder.model = models[position]
    }

    override fun getPageWidth(position: Int): Float {
        return pageWidth
    }
}

class AutobindedViewHolder(private val binding: ViewDataBinding) : PagerViewHolder(binding.root) {
    var model: AutobindedViewModel? = null
        set(value) {
            field = value
            value?.let {
                binding.setVariable(it.variable, it)
                binding.executePendingBindings()
            }
        }
}
