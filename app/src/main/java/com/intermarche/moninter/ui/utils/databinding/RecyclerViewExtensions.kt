package com.intermarche.moninter.ui.utils.databinding

import android.content.Context
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import androidx.annotation.LayoutRes
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.HORIZONTAL
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import androidx.recyclerview.widget.RecyclerView.LayoutParams
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import androidx.recyclerview.widget.RecyclerView.State
import androidx.recyclerview.widget.RecyclerView.VERTICAL
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import androidx.recyclerview.widget.SnapHelper
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.OnSnapPositionChangeListener
import com.intermarche.moninter.ui.utils.SnapOnScrollListener
import com.intermarche.moninter.ui.utils.databinding.LayoutManagerTypes.GridLayoutManagerType
import com.intermarche.moninter.ui.utils.databinding.LayoutManagerTypes.LinearLayoutManagerType
import com.intermarche.moninter.utils.convertDpToPixel
import timber.log.Timber

/**
 * Extensions for RecyclerView DataBinding
 */

@BindingAdapter("contentViewLayout", "contentModels", requireAll = true)
fun setViewAndModels(
    recycler: RecyclerView,
    @LayoutRes contentViewLayout: Int,
    contentModels: List<Any>?
) {
    if (recycler.layoutManager == null) {
        recycler.layoutManager = LinearLayoutManager(recycler.context, VERTICAL, false)
    }
    if (recycler.adapter == null || recycler.adapter !is GenericViewModelAdapter) {
        recycler.adapter = GenericViewModelAdapter(recycler.context)
    }
    (recycler.adapter!! as GenericViewModelAdapter).apply {
        template = contentViewLayout
        replaceData(contentModels.orEmpty())
    }
}

@BindingAdapter(
    "autobind",
    "layoutManager",
    "firstPosition",
    "lastPosition",
    "firstPositionChangedEvent",
    "lastPositionChangedEvent",
    "lastPositionReached",
    "adaptPagingUpdate",
    "forceLayoutManager",
    "onItemClick",
    "itemsAnimationRes",
    "layoutManagerType",
    requireAll = false
)
fun autobind(
    recycler: RecyclerView,
    autobindedViewModels: List<AutobindedViewModel>?,
    layoutManager: LayoutManager?,
    firstPosition: Int?,
    lastPosition: Int?,
    firstPositionChangedEvent: InverseBindingListener?,
    lastPositionChangedEvent: InverseBindingListener?,
    lastPositionReachedEvent: InverseBindingListener?,
    adaptPagingUpdate: Boolean?,
    forceLayoutManager: Boolean? = false,
    onItemClickListener: OnItemClickListener<AutobindedViewModel>? = null,
    itemsAnimationRes: Int? = null,
    layoutManagerType: LayoutManagerTypes? = null
) {

    if (recycler.adapter == null || recycler.adapter !is AutobindedViewModelAdapter) {
        recycler.adapter = AutobindedViewModelAdapter(recycler.context)
    }

    layoutManagerType?.let {
        recycler.layoutManager = when (it) {
            is GridLayoutManagerType -> GridLayoutManager(recycler.context, it.spanCount)
            is LinearLayoutManagerType -> LinearLayoutManager(
                recycler.context,
                it.orientaion,
                false
            )
        }
    } ?: run {
        if (!sameLayoutManger(
                new = layoutManager,
                old = recycler.layoutManager
            ) || forceLayoutManager == true
        ) {
            recycler.layoutManager =
                layoutManager ?: LinearLayoutManager(recycler.context, VERTICAL, false)
        }
    }

    (recycler.adapter as? AutobindedViewModelAdapter)?.apply {
        onItemClickListener?.let { setOnItemClickListener(it) }
        setItemsAnimation(
            if (itemsAnimationRes != null && itemsAnimationRes > 0)
                AnimationUtils.loadAnimation(recycler.context, itemsAnimationRes) else null
        )
        replaceData(autobindedViewModels.orEmpty(), adaptPagingUpdate)
    }

    onScroll(
        recycler = recycler,
        firstPosition = firstPosition,
        lastPosition = lastPosition,
        firstPositionChangedEvent = firstPositionChangedEvent,
        lastPositionChangedEvent = lastPositionChangedEvent,
        lastPositionReached = lastPositionReachedEvent
    )
}

sealed class LayoutManagerTypes {
    class GridLayoutManagerType(val spanCount: Int) : LayoutManagerTypes()
    class LinearLayoutManagerType(val orientaion: Int) : LayoutManagerTypes()
}

@BindingAdapter("verticalSpaceDp", "horizontalSpaceDp", requireAll = false)
fun setBasicItemDecoration(recycler: RecyclerView, verticalSapceDp: Int?, horizontalSpaceDp: Int?) {
    if (verticalSapceDp != null || horizontalSpaceDp != null) {
        recycler.addItemDecoration(object : ItemDecoration() {
            val marginVertical = recycler.context.convertDpToPixel(verticalSapceDp ?: 0)
            val marginHorizontal = recycler.context.convertDpToPixel(horizontalSpaceDp ?: 0)
            val isHorizontal = (recycler.layoutManager as LinearLayoutManager?)
                ?.orientation == HORIZONTAL

            override fun getItemOffsets(
                outRect: Rect,
                view: View,
                parent: RecyclerView,
                state: State
            ) {
                super.getItemOffsets(outRect, view, parent, state)
                val position = parent.getChildAdapterPosition(view)
                val isFirst = position == 0
                val isLast = position == (parent.adapter?.itemCount ?: 0) - 1
                with(outRect) {
                    left = if (!isHorizontal || isFirst) marginHorizontal else marginHorizontal / 2
                    right = if (!isHorizontal || isLast) marginHorizontal else marginHorizontal / 2
                    top = if (isHorizontal || isFirst) marginVertical else marginVertical / 2
                    bottom = if (isHorizontal || isLast) marginVertical else marginVertical / 2
                }
            }
        })
    }
}

@BindingAdapter("flagShipAutoBind")
fun flagShipAutoBind(
    recycler: RecyclerView,
    autobindedViewModels: List<AutobindedViewModel>?
) {
    recycler.adapter?.let {
        val newLayoutManager = if (autobindedViewModels?.size ?: 1 == 2) GridLayoutManager(
            recycler.context,
            2
        ) else LinearLayoutManager(recycler.context, RecyclerView.HORIZONTAL, false)
        if (!sameLayoutManger(newLayoutManager, recycler.layoutManager)) {
            recycler.layoutManager = newLayoutManager
        }
    } ?: kotlin.run {
        recycler.layoutManager =
            LinearLayoutManager(recycler.context, RecyclerView.HORIZONTAL, false)
        recycler.adapter = AutobindedViewModelAdapter(recycler.context)
    }
    val adapter = recycler.adapter
    (adapter as AutobindedViewModelAdapter).apply {
        this.replaceData(autobindedViewModels.orEmpty(), false)
    }
}

private fun sameLayoutManger(new: LayoutManager?, old: LayoutManager?): Boolean {
    return when (old) {
        is GridLayoutManager -> if (new is GridLayoutManager) old.spanCount == new.spanCount else false
        is LinearLayoutManager -> if (new is LinearLayoutManager) new.orientation == old.orientation else false
        is StaggeredGridLayoutManager -> if (new is StaggeredGridLayoutManager) new.orientation == old.orientation && new.spanCount == old.spanCount else false
        else -> false
    }
}

@BindingAdapter("itemDecoration")
fun setItemDecoration(
    recycler: RecyclerView,
    oldItemsDecoration: Collection<ItemDecoration>?,
    itemsDecoration: Collection<ItemDecoration>?
) {
    oldItemsDecoration?.forEach { recycler.removeItemDecoration(it) }
    itemsDecoration?.forEach { recycler.addItemDecoration(it) }
}

enum class ITEM_DIVIDER_ORIENTATION(val orientaion: Int) {
    HORIZONTAL(LinearLayout.HORIZONTAL), VERTICAL(LinearLayout.VERTICAL)
}

@BindingAdapter("itemDividerColor", "itemDividerOrientation", requireAll = false)
fun setDividerItemSeparator(
    recycler: RecyclerView,
    color: Int?,
    orientation: ITEM_DIVIDER_ORIENTATION
) {
    val itemsDecoration = DividerItemDecoration(recycler.context, orientation.orientaion).apply {
        color?.let {
            setDrawable(ColorDrawable(color))
        }
    }
    recycler.addItemDecoration(itemsDecoration)
}

@BindingAdapter("scrollToPosition")
fun scrollToPosition(recycler: RecyclerView, position: Int?) {
    if (position != null && position >= 0) {
        recycler.smoothScrollToPosition(position)
    }
}

private fun onScroll(
    recycler: RecyclerView,
    firstPosition: Int?,
    lastPosition: Int?,
    firstPositionChangedEvent: InverseBindingListener?,
    lastPositionChangedEvent: InverseBindingListener?,
    lastPositionReached: InverseBindingListener?
) {
    if (recycler.getTag(R.id.binding_init_was_done) as? Boolean != true && (firstPositionChangedEvent != null || lastPositionChangedEvent != null || lastPositionReached != null)) {
        recycler.addOnScrollListener(object : OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                firstPositionChangedEvent?.onChange()
                lastPositionChangedEvent?.onChange()
            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (!recyclerView.canScrollVertically(1) && newState == RecyclerView.SCROLL_STATE_IDLE) {
                    lastPositionReached?.onChange()
                }
            }
        })
        recycler.setTag(R.id.binding_init_was_done, true)
    }

    when {
        firstPosition != null -> recycler.scrollToPosition(firstPosition)
        lastPosition != null -> recycler.scrollToPosition(lastPosition)
    }
}

@InverseBindingAdapter(attribute = "firstPosition", event = "firstPositionChangedEvent")
fun captureFirstPosition(view: RecyclerView): Int {
    return when (val layoutManager = view.layoutManager) {
        is GridLayoutManager -> layoutManager.findFirstVisibleItemPosition()
        is LinearLayoutManager -> layoutManager.findFirstVisibleItemPosition()
        else -> 0.also { Timber.e("Could not find item position for unknown manager type ${layoutManager?.javaClass}") }
    }
}

@InverseBindingAdapter(attribute = "lastPosition", event = "lastPositionChangedEvent")
fun captureLastPosition(view: RecyclerView): Int {
    val layoutManager = view.layoutManager
    return when (layoutManager) {
        is GridLayoutManager -> layoutManager.findLastVisibleItemPosition()
        is LinearLayoutManager -> layoutManager.findLastVisibleItemPosition()
        else -> 0.also { Timber.e("Could not find item position for unknown manager type ${layoutManager?.javaClass}") }
    }
}

@BindingAdapter("onScrollListener")
fun addSOnScrollListener(view: RecyclerView, onScrollListener: OnScrollListener?) {
    onScrollListener?.let {
        view.addOnScrollListener(it)
    }
}

@BindingAdapter("visibleRecyclerView")
fun setVisibleRecyclerView(view: View, visibleRecyclerView: Boolean) {
    val layoutParams = view.layoutParams
    layoutParams.height = if (visibleRecyclerView) LayoutParams.WRAP_CONTENT else 0
    view.layoutParams = layoutParams
}

@BindingAdapter("itemTouchHelper", "attachItemTouchHelper")
fun setItemTouchHelper(
    view: RecyclerView,
    itemTouchHelper: ItemTouchHelper?,
    attach: Boolean = true
) {
    itemTouchHelper?.let {
        itemTouchHelper.attachToRecyclerView(if (attach) view else null)
    }
}

class GenericViewModelAdapter(context: Context) : RecyclerView.Adapter<GenericViewHolder>() {

    private val inflater = LayoutInflater.from(context)

    @LayoutRes
    var template: Int = 0

    val viewModels: MutableList<Any> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenericViewHolder {
        val binding = DataBindingUtil.inflate<ViewDataBinding>(inflater, template, parent, false)

        return GenericViewHolder(binding)
    }

    override fun getItemCount(): Int = viewModels.size

    override fun onBindViewHolder(holder: GenericViewHolder, position: Int) {
        holder.data = viewModels[position]
    }

    fun replaceData(contentModels: List<Any>) {
        viewModels.clear()
        viewModels.addAll(contentModels)
        notifyDataSetChanged()
    }
}

class GenericViewHolder(private val binding: ViewDataBinding) : ViewHolder(binding.root) {

    var data: Any? = null
        set(value) {
            field = value
            binding.setVariable(BR.model, value)
            binding.executePendingBindings()
        }
}

class AutobindedViewModelAdapter(context: Context) :
    RecyclerView.Adapter<GenericAutobindedViewHolder>() {

    private val inflater = LayoutInflater.from(context)

    private var itemClickListener: OnItemClickListener<AutobindedViewModel>? = null
    private var itemsAnimation: Animation? = null
    val viewModels: MutableList<AutobindedViewModel> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenericAutobindedViewHolder {
        val binding = DataBindingUtil.inflate<ViewDataBinding>(inflater, viewType, parent, false)
        return GenericAutobindedViewHolder(binding)
    }

    override fun getItemCount(): Int = viewModels.size

    override fun getItemViewType(position: Int): Int {
        return viewModels[position].layout
    }

    override fun onBindViewHolder(holder: GenericAutobindedViewHolder, position: Int) {
        val viewModel = viewModels[position]
        holder.data = viewModel
        itemClickListener?.let { itemClickListener ->
            holder.itemView.setOnClickListener {
                itemClickListener.onItemClick(viewModel)
            }
        }
    }

    override fun onViewAttachedToWindow(holder: GenericAutobindedViewHolder) {
        super.onViewAttachedToWindow(holder)
        if (itemsAnimation != null) {
            holder.itemView.startAnimation(itemsAnimation)
        }
    }

    override fun onViewDetachedFromWindow(holder: GenericAutobindedViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.itemView.clearAnimation()
    }

    fun replaceData(contentModels: List<AutobindedViewModel>, adaptPagingUpdate: Boolean?) {
        viewModels.forEach {
            it.onCleared()
        }
        val initiaList = mutableListOf<AutobindedViewModel>()
        initiaList.clear()
        initiaList.addAll(viewModels)
        viewModels.clear()
        viewModels.addAll(contentModels)
        // Useful for paging when updating list, recycler will not scroll to top
        adaptPagingUpdate?.let {
            if (!it) {
                notifyDataSetChanged()
                return
            }
            val diff =
                DiffUtil.calculateDiff(DiffUtilAutoBindedItemsCallback(initiaList, viewModels))
            diff.dispatchUpdatesTo(this)
        } ?: kotlin.run {
            notifyDataSetChanged()
        }
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    fun setOnItemClickListener(listener: OnItemClickListener<AutobindedViewModel>) {
        itemClickListener = listener
    }

    fun setItemsAnimation(animation: Animation?) {
        if (itemsAnimation != animation) {
            itemsAnimation = animation
            notifyDataSetChanged()
        }
    }
}

class GenericAutobindedViewHolder(private val binding: ViewDataBinding) : ViewHolder(binding.root) {

    var data: AutobindedViewModel? = null
        set(value) {
            field = value
            if (value != null) {
                binding.setVariable(value.variable, value)
                binding.executePendingBindings()
            }
        }
}

interface AutobindedViewModel {
    val layout: Int
    val variable: Int
    fun onCleared() {}
}

interface OnItemClickListener<T> {
    fun onItemClick(item: T)
}

class DiffUtilAutoBindedItemsCallback(
    private val oldItems: List<AutobindedViewModel>,
    private val newItems: List<AutobindedViewModel>
) : DiffUtil.Callback() {

    override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
        val oldItem = oldItems[oldItemPosition]
        val newItem = newItems[newItemPosition]

        return when {
            oldItem == newItem -> true
            else -> false
        }
    }

    override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int) =
        oldItems[oldItemPosition] == newItems[newItemPosition]

    override fun getChangePayload(oldItemPosition: Int, newItemPosition: Int) =
        newItems[newItemPosition]

    override fun getOldListSize() = oldItems.size

    override fun getNewListSize() = newItems.size
}

fun SnapHelper.getSnapPosition(recyclerView: RecyclerView): Int {
    val layoutManager = recyclerView.layoutManager ?: return RecyclerView.NO_POSITION
    val snapView = findSnapView(layoutManager) ?: return RecyclerView.NO_POSITION
    return layoutManager.getPosition(snapView)
}

fun RecyclerView.attachSnapHelperWithListener(
    snapHelper: SnapHelper,
    behavior: SnapOnScrollListener.Behavior = SnapOnScrollListener.Behavior.NOTIFY_ON_SCROLL_STATE_IDLE,
    onSnapPositionChangeListener: OnSnapPositionChangeListener
) {
    snapHelper.attachToRecyclerView(this)
    val snapOnScrollListener =
        SnapOnScrollListener(snapHelper, behavior, onSnapPositionChangeListener)
    addOnScrollListener(snapOnScrollListener)
}
