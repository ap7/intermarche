package com.intermarche.moninter.ui.shared.gestures

import android.content.Context
import android.view.MotionEvent
import android.view.ViewConfiguration
import kotlin.math.abs

class TwoFingerLongPressDetector(context: Context,
                                 private val action: () -> Unit) {

    private val touchSlop: Int = ViewConfiguration.get(context).scaledTouchSlop
    private val longPressTimeout: Int = ViewConfiguration.getLongPressTimeout()

    private var primaryFinger: Touch? = null
    private var secondaryFinger: Touch? = null

    fun onTouchEvent(event: MotionEvent): Boolean = when (event.actionMasked) {

        MotionEvent.ACTION_DOWN -> {
            primaryFinger = Touch(event, touchSlop, longPressTimeout)
            secondaryFinger = null
            false
        }

        MotionEvent.ACTION_CANCEL -> {
            reset()
            false
        }

        MotionEvent.ACTION_POINTER_DOWN -> {
            if (secondaryFinger == null) {
                secondaryFinger = Touch(event, touchSlop, longPressTimeout)
                if (!isTwoFingerAction()) reset()
            } else {
                // More than 2 fingers, gesture detection is cancelled
                reset()
            }
            false
        }

        MotionEvent.ACTION_UP -> {
            primaryFinger?.onUp(event)
            secondaryFinger?.onUp(event)
            checkTwoFingerLongPress()
        }

        MotionEvent.ACTION_POINTER_UP -> {
            primaryFinger?.onUp(event)
            secondaryFinger?.onUp(event)
            false
        }

        MotionEvent.ACTION_MOVE -> {
            if (checkMove(event)) {
                // Move gesture, detection is cancelled
                reset()
            }
            false
        }

        else -> false
    }

    private fun isTwoFingerAction() = primaryFinger?.let { secondaryFinger?.isSimultaneousWith(it) == true } ?: false

    private fun checkTwoFingerLongPress(): Boolean {
        primaryFinger?.let { primaryFinger ->
            secondaryFinger?.let { secondaryFinger ->
                if (primaryFinger.isUp && secondaryFinger.isUp) {
                    if (primaryFinger.isLongPress
                            && secondaryFinger.isLongPress
                            && primaryFinger.isSimultaneousWith(secondaryFinger)) {
                        action.invoke()
                        reset()
                        return true
                    }
                    reset()
                }
            } ?: reset()
        } ?: reset()
        return false
    }

    private fun checkMove(event: MotionEvent): Boolean {
        return primaryFinger?.hasMoved(event) == true || secondaryFinger?.hasMoved(event) == true
    }

    private fun reset() {
        primaryFinger = null
        secondaryFinger = null
    }

    // Finger Touch = Down event + Up Event
    private class Touch(downEvent: MotionEvent,
                        private val touchSlop: Int,
                        private val longPressTimeout: Int) {

        private val downTimestamp = downEvent.eventTime
        private val tempCoordinates = MotionEvent.PointerCoords()
        private val pointerId: Int = downEvent.getPointerId(downEvent.actionIndex)
        private val downCoordinates = downEvent.coordinates(pointerId, MotionEvent.PointerCoords())!!

        private var upEvent: MotionEvent? = null
        private val upTimestamp
            get() = upEvent?.eventTime
        val isDown: Boolean
            get() = upEvent == null
        val isUp: Boolean
            get() = !isDown

        fun onUp(event: MotionEvent) {
            if (upEvent == null && event.pointerHasChanged(pointerId)) {
                upEvent = MotionEvent.obtain(event)
            }
        }

        fun hasMoved(event: MotionEvent) = event.coordinates(pointerId, tempCoordinates).run {
            abs(downCoordinates.x - x) > touchSlop || abs(downCoordinates.y - y) > touchSlop
        }

        fun isSimultaneousWith(other: Touch) = if (isDown) other.isDown && downTimestamp.isSimultaneousWith(other.downTimestamp)
        else other.isUp && upTimestamp!!.isSimultaneousWith(other.upTimestamp!!)

        val isLongPress: Boolean
            get() = upTimestamp?.let { it - downTimestamp > longPressTimeout } == true
    }
}

private fun MotionEvent.pointerHasChanged(pointerId: Int) = findPointer(pointerId) == actionIndex
private fun MotionEvent.findPointer(pointerId: Int) = with(findPointerIndex(pointerId)) { if (this > -1) this else null }
private fun MotionEvent.coordinates(pointerId: Int, coordinates: MotionEvent.PointerCoords) = coordinates.also { coords ->
    findPointer(pointerId)?.let { pointerIndex -> getPointerCoords(pointerIndex, coords) }
}

private fun Long.isSimultaneousWith(timestamp: Long) = abs(this - timestamp) < SIMULTANEOUS_ACTION_DELAY_IN_MILLIS

private const val SIMULTANEOUS_ACTION_DELAY_IN_MILLIS = 50
