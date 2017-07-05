package com.intermarche.moninter.ui.store

import android.support.design.widget.BottomSheetBehavior
import android.support.design.widget.BottomSheetBehavior.BottomSheetCallback
import android.support.v7.widget.LinearLayoutManager
import android.support.v7.widget.RecyclerView
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.store.StoreCellLayout.OnStoreClickListener
import com.intermarche.moninter.utils.findById

class StoreListLayoutManager(private val rootView: View) {

    private val storesRecyclerView = rootView.findById<RecyclerView>(R.id.store_locator_recyclerview)
    private val bottomSheetBehavior = BottomSheetBehavior.from(storesRecyclerView)
    private val storeHeaderBottom = rootView.findById<StoreLocatorBottomStatusLayout>(R.id.store_locator_header_bottom)
    private val storeHeaderTop = rootView.findById<StoreListHeaderLayout>(R.id.store_locator_header_top)
    private val storeAdapter = StoreListAdapter(rootView.context)

    var onStoreClickListener: OnStoreClickListener?
        get() = storeAdapter.onStoreClickListener
        set(value) {
            storeAdapter.onStoreClickListener = value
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
            bottomSheetBehavior.state = value
        }

    init {
        rootView.viewTreeObserver.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                rootView.viewTreeObserver.removeOnGlobalLayoutListener(this)
                bottomSheetBehavior.apply {
                    peekHeight = rootView.height - rootView.width * 9 / 16
                    state = BottomSheetBehavior.STATE_HIDDEN
                    skipCollapsed = true
                    isHideable = true
                    setBottomSheetCallback(object : BottomSheetCallback() {
                        private var lastState: Int = Integer.MIN_VALUE
                        private var lastSlideOffset: Float = Float.MIN_VALUE

                        override fun onStateChanged(bottomSheet: View, newState: Int) {
                            when (newState) {
                                BottomSheetBehavior.STATE_COLLAPSED -> {
                                }
                                BottomSheetBehavior.STATE_HIDDEN -> {
                                }
                            }
                            lastState = newState
                        }

                        override fun onSlide(bottomSheet: View, slideOffset: Float) {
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
                                    storeHeaderTop.visibility = View.GONE
                                }
                            }
                            lastSlideOffset = slideOffset
                        }
                    })
                }
            }
        })

        storesRecyclerView.apply {
            layoutManager = LinearLayoutManager(rootView.context, LinearLayoutManager.VERTICAL, false)
            adapter = storeAdapter
        }

        storeHeaderBottom.setOnClickListener {
            if (!storeHeaderBottom.isLoading) bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    fun bind(stores: Collection<StoreCellLayout.Model>) {
        storeHeaderBottom.apply {
            bind(stores.size)
            isLoading = false
        }
        storeHeaderTop.bind(stores.size)
        storeAdapter.data = stores
    }

}