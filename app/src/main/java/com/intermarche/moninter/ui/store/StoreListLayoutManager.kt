package com.intermarche.moninter.ui.store

import android.support.design.widget.BottomSheetBehavior
import android.support.design.widget.BottomSheetBehavior.BottomSheetCallback
import android.support.design.widget.BottomSheetBehavior.PEEK_HEIGHT_AUTO
import android.support.design.widget.BottomSheetBehavior.STATE_COLLAPSED
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.view.animation.AnimationUtils
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.StoreCellLayout.Model
import com.intermarche.moninter.ui.store.StoreCellLayout.OnStoreClickListener
import com.intermarche.moninter.ui.store.StoreListHeaderLayout.OnFilterClickListener
import com.intermarche.moninter.utils.findById
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class StoreListLayoutManager(private val rootView: View) {

    private val storesRecyclerView = rootView.findById<RecyclerView>(R.id.store_locator_recyclerview)
    private val bottomSheetBehavior = BottomSheetBehavior.from(storesRecyclerView)
    private val storeHeaderBottom = rootView.findById<StoreLocatorBottomStatusLayout>(R.id.store_locator_header_bottom)
    private val storeHeaderTop = rootView.findById<StoreListHeaderLayout>(R.id.store_locator_header_top)
    private val storeCell = rootView.findById<StoreCellLayout>(R.id.store_locator_selected_store_cell)
    private val storeAdapter = StoreListAdapter(rootView.context)

    var isStoreSelected = false

    var onStoreClickListener: OnStoreClickListener?
        get() = storeAdapter.onStoreClickListener
        set(value) {
            storeAdapter.onStoreClickListener = value
            storeCell.onStoreClickListener = value
        }

    var onFilterClickListener: OnFilterClickListener? = null
        set(value) {
            field = value
            storeHeaderBottom.onFilterClickListener = value
            storeHeaderTop.onFilterClickListener = value
            storeAdapter.onFilterClickListener = value
        }

    var isLoading: Boolean
        get() = storeHeaderBottom.isLoading
        set(value) {
            storeHeaderBottom.isLoading = value
            if (value) {
                state = BottomSheetBehavior.STATE_HIDDEN
            }
        }

    var state: Int
        get() = bottomSheetBehavior.state
        set(value) {
            if (value == STATE_COLLAPSED) resetScroll()
            bottomSheetBehavior.state = value
        }

    init {
        rootView.viewTreeObserver.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                rootView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                bottomSheetBehavior.apply {
                    peekHeight = PEEK_HEIGHT_AUTO
                    skipCollapsed = true
                    isHideable = true
                    setBottomSheetCallback(object : BottomSheetCallback() {
                        override fun onStateChanged(bottomSheet: View, newState: Int) {
                        }

                        override fun onSlide(bottomSheet: View, slideOffset: Float) {
                            if (isStoreSelected)
                                return
                            when {
                                slideOffset >= 1f -> if (bottomSheet.top == rootView.top) storeHeaderTop.visibility = View.VISIBLE
                                slideOffset <= -1f -> storeHeaderBottom.show(200)
                                else -> {
                                    storesRecyclerView.apply {
                                        if (scrollState != RecyclerView.SCROLL_STATE_IDLE) {
                                            stopScroll()
                                            scrollToPosition(0)
                                        }
                                    }
                                    storeHeaderBottom.hide(50)
                                    storeHeaderTop.go()
                                }
                            }
                        }
                    })
                }
            }
        })

        storesRecyclerView.apply {
            layoutManager = LinearLayoutManager(rootView.context, LinearLayoutManager.VERTICAL, false)
            adapter = storeAdapter
            addItemDecoration(DividerItemDecoration(rootView.context, DividerItemDecoration.VERTICAL).apply {
                setDrawable(rootView.context.getDrawable(R.drawable.recyclerview_horizontal_divider))
            })
        }

        storeHeaderBottom.setOnClickListener {
            if (!storeHeaderBottom.isLoading) bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        }

        storeHeaderTop.setOnClickListener {
            bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }
    }

    fun bind(stores: Collection<Model>, myStoreId: String?) {
        storeHeaderBottom.apply {
            bind(stores.size)
            isLoading = false
        }
        storeHeaderTop.bind(stores.size)
        storeAdapter.myStoreId = myStoreId
        storeAdapter.data = stores
    }

    fun selectStore(store: Model, isMyStore: Boolean) {
        isStoreSelected = true
        storeHeaderBottom.hide(50)

        storeCell.apply {
            bind(store, isMyStore)
            if (visibility != View.VISIBLE)
                startAnimation(AnimationUtils.loadAnimation(rootView.context, R.anim.bottom_up))
            show()
        }
    }

    fun deselectStore() {
        isStoreSelected = false
        storeCell.apply {
            if (visibility == View.VISIBLE) {
                go()
                startAnimation(AnimationUtils.loadAnimation(rootView.context, R.anim.bottom_down))
            }
        }
        storeHeaderBottom.show(0)
    }

    private fun resetScroll() {
        storesRecyclerView.scrollToPosition(0)
    }

}