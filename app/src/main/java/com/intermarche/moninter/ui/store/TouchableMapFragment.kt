package com.intermarche.moninter.ui.store

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.google.android.gms.maps.SupportMapFragment

class TouchableMapFragment : SupportMapFragment() {

    private lateinit var touchableView: ViewGroup
    private var onTouchListener: ((View, MotionEvent) -> Unit)? = null

    var isMapPressed: Boolean = false
        private set

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        touchableView = TouchableWrapper(requireContext()).apply {
            addView(
                super.onCreateView(
                    inflater,
                    container,
                    savedInstanceState,
                ),
            )
        }
        return touchableView
    }

    fun setOnTouchListener(l: (View, MotionEvent) -> Unit) {
        onTouchListener = l
    }

    override fun getView(): View {
        return touchableView.getChildAt(0)
    }

    inner class TouchableWrapper(context: Context) : FrameLayout(context) {
        override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
            when (ev.action) {
                MotionEvent.ACTION_DOWN -> {
                    isMapPressed = true
                }
                MotionEvent.ACTION_UP -> {
                    isMapPressed = false
                }
            }
            onTouchListener?.invoke(touchableView, ev)
            return super.dispatchTouchEvent(ev)
        }
    }
}
