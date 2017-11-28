package com.intermarche.moninter.utils

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.support.design.widget.Snackbar
import android.support.v4.app.Fragment
import android.support.v4.content.ContextCompat
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.ui.RouterActivity


inline fun <reified T> Context.intentFor() = Intent(this, T::class.java)
inline fun <reified T : Activity> Context.startActivity() = startActivity(intentFor<T>())

inline fun <reified T : View?> Activity.bindView(viewId: Int): Lazy<T> = unsafeLazy { findViewById<View>(viewId) as T }
inline fun <reified T : View?> Fragment.bindView(viewId: Int): Lazy<T> = unsafeLazy { view?.findViewById<View>(viewId) as T }

val Context.activityContext: Activity?
    get() = findActivityContext()

private fun Context.findActivityContext(): Activity? {
    var context = this
    while (true) {
        when (context) {
            is Activity -> return context
            is ContextWrapper -> context = context.baseContext
            else -> return null
        }
    }
}

fun Context.inflate(resource: Int, parent: ViewGroup? = null, attachToRoot: Boolean = false) = LayoutInflater.from(this).inflate(resource, parent, attachToRoot)

fun Context.isPermissionGranted(permission: String) =
        ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

val Context.connectivityManager: ConnectivityManager
    get() = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

val Context.inputMethodManager: InputMethodManager
    get() = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

val Context.networkInfo: NetworkInfo
    get() {
        val isConnected = connectivityManager.activeNetworkInfo?.run { isConnectedOrConnecting } ?: false
        return NetworkInfo(isConnected)
    }

fun Context.getColorCompat(resId: Int) = ContextCompat.getColor(this, resId)

fun Activity.hideKeyboard(view: View?) {
    val focusedView = view ?: window.currentFocus ?: return
    inputMethodManager.hideSoftInputFromWindow(focusedView.windowToken, 0)
}

fun Activity.goTo(intent: Intent) {
    RouterActivity.goTo(this, intent)
}

fun Activity.goTo(intent: Intent, requestCode: Int) {
    RouterActivity.goTo(this, intent, requestCode)
}

val Activity.injector
    get() = (application as MonInterApplication).injector

val Activity.monInterApplication
    get() = (application as MonInterApplication)

fun Context.convertDpToPixel(dp: Int): Int {
    val metrics = this.resources.displayMetrics
    return dp * metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT
}

fun Context.convertPixelToDp(px: Int): Int {
    val metrics = this.resources.displayMetrics
    return px / metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT
}

val Activity.rootView
    get() = findViewById<View>(android.R.id.content) as View

fun Activity.displaySnackbar(messageResId: Int,
                             actionResId: Int,
                             duration: Int,
                             snackbarType: SnackbarType = SnackbarType.NORMAL,
                             action: (Snackbar) -> Unit): Snackbar {
    return Snackbar.make(rootView, getString(messageResId).withFont(this, FontProvider.FontType.OPENSANS), duration)
            .apply {
                setAction(actionResId) { action(this) }
                setActionTextColor(getColorCompat(snackbarType.actionColorResId))
                show()
            }
}

fun Activity.displaySnackbar(messageResId: Int, duration: Int): Snackbar {
    return Snackbar.make(rootView, getString(messageResId).withFont(this, FontProvider.FontType.OPENSANS), duration).apply { show() }
}

fun Activity.displaySnackbar(view: View, messageResId: Int, duration: Int): Snackbar =
        Snackbar.make(view, getString(messageResId).withFont(this, FontProvider.FontType.OPENSANS), duration).apply { show() }

enum class SnackbarType(val actionColorResId: Int) {
    NORMAL(R.color.white),
    ERROR(R.color.intermarche_red)
}

fun Context.toast(message: String, duration: Int = Toast.LENGTH_LONG) = Toast.makeText(this, message, duration).show()