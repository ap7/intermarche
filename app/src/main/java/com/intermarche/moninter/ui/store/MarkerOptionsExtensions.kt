package com.intermarche.moninter.ui.store

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.support.v4.content.res.ResourcesCompat
import android.support.v4.graphics.drawable.DrawableCompat
import android.util.SparseArray
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.MarkerOptions


fun MarkerOptions.icon(icon: Icon, context: Context) = icon(icon.toBitmapDescriptor(context))
        .anchor(icon.anchor.u, icon.anchor.v)

fun MarkerOptions.icon(store: StoreClusterItem,
                       selected: Boolean = false,
                       context: Context) = icon(store.getIcon(selected), context)

class Icon(val drawable: Int,
           val anchor: Anchor = Anchor.CENTER,
           val isVectorDrawable: Boolean = false) {
    class Anchor(val u: Float,
                 val v: Float) {
        companion object {
            val TOP_LEFT = Anchor(0.0f, 0.0f)
            val TOP_CENTER = Anchor(0.5f, 0.0f)
            val TOP_RIGHT = Anchor(1.0f, 0.0f)
            val CENTER_LEFT = Anchor(0.0f, 0.5f)
            val CENTER = Anchor(0.5f, 0.5f)
            val CENTER_RIGHT = Anchor(1.0f, 0.5f)
            val BOTTOM_LEFT = Anchor(0.0f, 1.0f)
            val BOTTOM_CENTER = Anchor(0.5f, 1.0f)
            val BOTTOM_RIGHT = Anchor(1.0f, 10.0f)
        }
    }
}

private fun Icon.toBitmapDescriptor(context: Context) = if (isVectorDrawable) VectorDrawableBitmapDescriptorFactory.get(drawable, context)
else drawable.toBitmapDescriptor()

private object VectorDrawableBitmapDescriptorFactory {
    private val cache = SparseArray<BitmapDescriptor>()

    fun get(vectorDrawable: Int,
            context: Context): BitmapDescriptor {
        return cache[vectorDrawable] ?: BitmapDescriptorFactory.fromBitmap(context.loadVectorDrawable(vectorDrawable)).also { cache.put(vectorDrawable, it) }
    }
}

private fun Int.toBitmapDescriptor() = BitmapDescriptorFactory.fromResource(this)

private fun Context.loadVectorDrawable(resId: Int, color: Int? = null): Bitmap {
    val vectorDrawable = ResourcesCompat.getDrawable(resources, resId, null)!!
    val bitmap = Bitmap.createBitmap(vectorDrawable.intrinsicWidth,
                                     vectorDrawable.intrinsicHeight,
                                     Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    vectorDrawable.setBounds(0, 0, canvas.width, canvas.height)
    color?.let { DrawableCompat.setTint(vectorDrawable, it) }
    vectorDrawable.draw(canvas)
    return bitmap
}