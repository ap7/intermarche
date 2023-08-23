package com.intermarche.moninter.ui.shared.gestures

import android.content.Context
import android.os.Handler
import android.view.MotionEvent
import android.view.ViewConfiguration
import kotlin.math.abs

class TwoFingerLongPressDetector(
    context: Context,
    action: () -> Unit,
) {

    private val touchSlop: Int = ViewConfiguration.get(context).scaledTouchSlop
    private val longPressTimeout: Long = ViewConfiguration.getLongPressTimeout().toLong()
    private val handler = Handler { message ->
        if (message.what == MESSAGE_DOUBLE_LONG_PRESS) action.invoke()
        false
    }

    private var primaryFinger: Touch? = null
    private var secondaryFinger: Touch? = null

    fun onTouchEvent(event: MotionEvent): Boolean = false.also {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                primaryFinger = Touch(event, touchSlop)
                secondaryFinger = null
            }

            MotionEvent.ACTION_CANCEL -> {
                reset()
            }

            MotionEvent.ACTION_POINTER_DOWN -> {
                if (secondaryFinger == null) {
                    secondaryFinger = Touch(event, touchSlop)
                    handler.sendEmptyMessageDelayed(MESSAGE_DOUBLE_LONG_PRESS, longPressTimeout)
                    if (!isTwoFingerAction()) reset()
                } else {
                    // More than 2 fingers, gesture detection is cancelled
                    reset()
                }
            }

            MotionEvent.ACTION_UP -> {
                reset()
            }

            MotionEvent.ACTION_POINTER_UP -> {
                reset()
            }

            MotionEvent.ACTION_MOVE -> {
                if (checkMove(event)) {
                    // Move gesture, detection is cancelled
                    reset()
                }
            }
        }
    }

    private fun isTwoFingerAction() =
        primaryFinger?.let { secondaryFinger?.isSimultaneousWith(it) == true } ?: false

    private fun checkMove(event: MotionEvent): Boolean {
        return primaryFinger?.hasMoved(event) == true || secondaryFinger?.hasMoved(event) == true
    }

    private fun reset() {
        handler.removeMessages(MESSAGE_DOUBLE_LONG_PRESS)
        primaryFinger = null
        secondaryFinger = null
    }

    // Finger Touch = Down event
    private class Touch(
        downEvent: MotionEvent,
        private val touchSlop: Int,
    ) {

        private val downTimestamp = downEvent.eventTime
        private val tempCoordinates = MotionEvent.PointerCoords()
        private val pointerId: Int = downEvent.getPointerId(downEvent.actionIndex)
        private val downCoordinates =
            downEvent.coordinates(pointerId, MotionEvent.PointerCoords())!!

        fun hasMoved(event: MotionEvent) = event.coordinates(pointerId, tempCoordinates).run {
            abs(downCoordinates.x - x) > touchSlop || abs(downCoordinates.y - y) > touchSlop
        }

        fun isSimultaneousWith(other: Touch) = downTimestamp.isSimultaneousWith(other.downTimestamp)
    }
}

private fun MotionEvent.findPointer(pointerId: Int) =
    with(findPointerIndex(pointerId)) { if (this > -1) this else null }

private fun MotionEvent.coordinates(pointerId: Int, coordinates: MotionEvent.PointerCoords) =
    coordinates.also { coords ->
        findPointer(pointerId)?.let { pointerIndex -> getPointerCoords(pointerIndex, coords) }
    }

private fun Long.isSimultaneousWith(timestamp: Long) =
    abs(this - timestamp) < SIMULTANEOUS_ACTION_DELAY_IN_MILLIS

private const val SIMULTANEOUS_ACTION_DELAY_IN_MILLIS = 50

private const val MESSAGE_DOUBLE_LONG_PRESS = 12
