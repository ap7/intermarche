package com.intermarche.moninter.utils

import android.app.Activity
import android.app.DatePickerDialog
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.ConnectivityManager
import android.net.Uri
import android.provider.CalendarContract
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.webkit.WebSettings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.lifecycle.ProcessLifecycleOwner
import com.criteo.storetailsdk.view.StoFormatOptionType
import com.criteo.storetailsdk.view.StoFormatOptionType.LEGAL
import com.criteo.storetailsdk.view.StoFormatOptionType.NONE
import com.criteo.storetailsdk.view.StoFormatOptionType.PDF
import com.criteo.storetailsdk.view.StoFormatOptionType.REDIRECTION
import com.criteo.storetailsdk.view.StoFormatOptionType.VIDEO
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.data.wording.WordingRepositoryImp.Companion.RESID_PREFIX
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.system.SHOPS_PATH_PATTERN
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.signup.hintSubscriptionBirthDate
import com.intermarche.moninter.ui.account.signup.legalSubscriptionBirthDate
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.embedding.engine.dart.DartExecutor
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime
import timber.log.Timber

inline fun <reified T> Context.intentFor() = Intent(this, T::class.java)
inline fun <reified T : Activity> Context.startActivity() = startActivity(intentFor<T>())

inline fun <reified T : View?> Activity.bindView(viewId: Int): Lazy<T> =
    unsafeLazy { findViewById<View>(viewId) as T }

inline fun <reified T : View?> Fragment.bindView(viewId: Int): Lazy<T> =
    unsafeLazy { view?.findViewById<View>(viewId) as T }

inline fun <reified T : View?> Fragment.findView(viewId: Int): T =
    view?.findViewById<View>(viewId) as T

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

fun Context.inflate(resource: Int, parent: ViewGroup? = null, attachToRoot: Boolean = false) =
    LayoutInflater.from(this).inflate(resource, parent, attachToRoot)

fun Context.isPermissionGranted(permission: String) =
    ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

val Context.connectivityManager: ConnectivityManager
    get() = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

val Context.inputMethodManager: InputMethodManager
    get() = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

val Context.networkInfo: NetworkInfo
    get() {
        val isConnected = connectivityManager.activeNetworkInfo?.run { isConnectedOrConnecting }
            ?: false
        return NetworkInfo(isConnected)
    }

fun Context.getColorCompat(resId: Int) = ContextCompat.getColor(this, resId)

fun Activity.hideKeyboard(view: View?) {
    (view ?: window.currentFocus)?.apply { hideKeyboard() }
}

fun Activity.goTo(intent: Intent) {
    startActivity(intent)
}

fun Activity.goTo(intent: Intent, requestCode: Int) {
    startActivityForResult(intent, requestCode)
}

@Deprecated(
    replaceWith = ReplaceWith("ActivityResultContract"),
    message = "Use android registerForActivityResult"
)
fun Fragment.goTo(intent: Intent, requestCode: Int) {
    startActivityForResult(intent, requestCode)
}

fun Fragment.goTo(intent: Intent) {
    startActivity(intent)
}

val Activity.injector
    get() = (application as MonInterApplication).injector

val Fragment.injector
    get() = (requireContext().applicationContext as MonInterApplication).injector

val Activity.monInterApplication
    get() = (application as MonInterApplication)

val Fragment.monInterApplication
    get() = (requireContext().applicationContext as MonInterApplication)

/**
 * Apply screen brightness to the new value (between 0f and 1f)
 */
fun Activity.setLocalBrightness(value: Float) {
    window.attributes = window.attributes.apply {
        screenBrightness = value
    }
}

fun Context.convertDpToPixel(dp: Int): Int {
    val metrics = this.resources.displayMetrics
    return dp * metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT
}

fun Context.convertPixelToDp(px: Int): Int {
    val metrics = this.resources.displayMetrics
    return px / metrics.densityDpi / DisplayMetrics.DENSITY_DEFAULT
}

val Activity.rootView
    get() = findViewById<ViewGroup>(android.R.id.content) as ViewGroup

fun Activity.displaySnackbar(
    messageResId: Int,
    actionResId: Int,
    duration: Int = Snackbar.LENGTH_SHORT,
    snackbarType: SnackbarType = SnackbarType.NORMAL,
    view: View = rootView,
    action: (Snackbar) -> Unit
): Snackbar {
    return displaySnackbar(
        getString(messageResId),
        actionResId,
        duration,
        snackbarType,
        view,
        action
    )
}

fun Activity.displaySnackbar(
    message: String,
    duration: Int = Snackbar.LENGTH_SHORT,
    snackbarType: SnackbarType = SnackbarType.NORMAL,
    view: View = rootView
): Snackbar {
    return Snackbar.make(view, message.withFont(this, FontProvider.FontType.OPENSANS), duration)
        .apply {
            setActionTextColor(getColorCompat(snackbarType.actionColorResId))
            show()
        }
}

fun Activity.displaySnackbar(
    message: String,
    actionResId: Int,
    duration: Int = Snackbar.LENGTH_SHORT,
    snackbarType: SnackbarType = SnackbarType.NORMAL,
    view: View = rootView,
    action: (Snackbar) -> Unit
): Snackbar {
    return Snackbar.make(view, message.withFont(this, FontProvider.FontType.OPENSANS), duration)
        .apply {
            setAction(actionResId) { action(this) }
            setActionTextColor(getColorCompat(snackbarType.actionColorResId))
            show()
        }
}

fun Activity.displaySnackbar(
    messageResId: Int,
    duration: Int = Snackbar.LENGTH_SHORT,
    view: View = rootView
): Snackbar {
    return makeSnackbar(messageResId, duration, view).apply { show() }
}

fun Activity.makeSnackbar(
    messageResId: Int,
    duration: Int = Snackbar.LENGTH_SHORT,
    view: View = rootView
): Snackbar {
    return Snackbar.make(
        view,
        getString(messageResId).withFont(this, FontProvider.FontType.OPENSANS),
        duration
    )
}

enum class SnackbarType(val actionColorResId: Int) {
    NORMAL(R.color.white),
    ERROR(R.color.red500)
}

fun Context.toast(message: String, duration: Int = Toast.LENGTH_LONG) =
    Toast.makeText(this, message, duration).show()

fun Context.toast(messageRes: Int, duration: Int = Toast.LENGTH_LONG) =
    Toast.makeText(this, messageRes, duration).show()

fun Context.addEventToCalendar(
    title: String,
    startDate: ZonedDateTime,
    endDate: ZonedDateTime,
    availability: Int = CalendarContract.Events.AVAILABILITY_BUSY,
    location: String? = null
) {
    startActivity(
        Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startDate.toEpochMilli())
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endDate.toEpochMilli())
            .putExtra(CalendarContract.Events.TITLE, title)
            .putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            .putExtra(CalendarContract.Events.AVAILABILITY, availability)
    )
}

fun Context.showDatePicker(
    listener: DatePickerDialog.OnDateSetListener,
    hintDate: LocalDate? = null,
    titleRes: Int = R.string.full_form_field_birthdate,
    maxDate: Long = legalSubscriptionBirthDate.toEpochMilli()
): DatePickerDialog {
    return (hintDate ?: hintSubscriptionBirthDate).let { date ->
        DatePickerDialog(
            this,
            R.style.custom_datepicker_spinner_style,
            listener,
            date.year,
            date.monthValue.minus(1),
            date.dayOfMonth
        ).apply {
            setTitle(titleRes)
            datePicker.maxDate = maxDate
            show()
        }
    }
}

fun Fragment.launchSignInFragment() {
    return SignInDialog.newInstance().show(childFragmentManager, "SignInDialog")
}

fun AppCompatActivity.launchSignInFragment() {
    return SignInDialog.newInstance()
        .show(this@launchSignInFragment.supportFragmentManager, "SignInDialog")
}

val AppCompatActivity.retrieveSignInFragment: SignInDialog?
    get() = (supportFragmentManager.findFragmentByTag("SignInDialog") as? SignInDialog).let { it }

fun Fragment.launchSignInActivity(authRequestCode: Int) {
    goTo(requireContext().intentFor<ItmConnectActivity>(), authRequestCode)
}

val Context.isLandscape
    get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

fun Context.copyToClipboard(label: String, text: String) {
    val manager = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    manager.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun Context.shareText(text: String, shareTitle: String) {
    Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }.run {
        startActivity(Intent.createChooser(this, shareTitle))
    }
}

fun Context.openPdvFile(uri: Uri) {
    try {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "application/pdf")
        intent.flags = Intent.FLAG_ACTIVITY_NO_HISTORY
        this.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        CrashlyticsExceptionReporter.reportNotFatalException(e, "open Pdv file")
    }
}

fun FragmentActivity.openRedirectCriteo(
    stoFormatOptionValue: String,
    stoFormatOptionType: StoFormatOptionType
) {
    when (stoFormatOptionType) {
        NONE -> {
        }
        REDIRECTION -> {
            val uri = Uri.parse(stoFormatOptionValue)
            if ((uri.encodedPath ?: "").matches(SHOPS_PATH_PATTERN.toRegex())) {
                uri.lastPathSegment?.let {
                    startActivity(ShopActivity.createIntent(this, uri.lastPathSegment ?: ""))
                }
            } else {
                openCustomTab(uri)
            }
        }
        VIDEO, LEGAL -> {
            val uri = Uri.parse(stoFormatOptionValue)
            openCustomTab(uri)
        }
        PDF -> {
            val uri = Uri.parse(stoFormatOptionValue)
            this.openPdvFile(uri)
        }
    }
}

fun Context.getStringResourceId(c: CharSequence?, id: Int): String {
    return if (c != null && !c.contains("$RESID_PREFIX")) {
        getResourceIdName(id)
    } else c?.toString() ?: getResourceIdName(id)
}

fun Context.getResourceIdName(id: Int): String {
    return try {
        // view id
        resources.getResourceEntryName(id)
    } catch (e: Exception) {
        // fallback
        "no_id"
    }
}

fun Context.dpToPx(dp: Float): Float {
    return dp * (this.resources.displayMetrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)
}

fun Context.spToPx(sp: Float): Float {
    return sp * this.resources.displayMetrics.scaledDensity
}

fun isAppOnForeground() = ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(RESUMED)
fun isAppOnBackground() = !isAppOnForeground()

fun Context.getXanderUserAgent(): String? {
    return try {
        WebSettings.getDefaultUserAgent(this)
    } catch (e: java.lang.Exception) {
        Timber.e("Unable to find a userAgent - Exception: " + e.message)
        null
    }
}

fun Context.cacheFlutterEngine() {
    // Flutter
    val flutterEngine = FlutterEngine(this) // Instantiate a FlutterEngine.
    flutterEngine.dartExecutor.executeDartEntrypoint(
        DartExecutor.DartEntrypoint.createDefault()
    ) // Start executing Dart code to pre-warm the FlutterEngine.
    FlutterEngineCache.getInstance().put(
        MonInterApplication.PROSPECTUS_ENGINE,
        flutterEngine
    ) // Cache the FlutterEngine to be used by FlutterActivity.
}

fun Context.getFlutterEngine(): FlutterEngine? {
    val flutterEngineCache = FlutterEngineCache.getInstance()
    if (!flutterEngineCache.contains(MonInterApplication.PROSPECTUS_ENGINE)) {
        cacheFlutterEngine()
    }
    return flutterEngineCache.get(MonInterApplication.PROSPECTUS_ENGINE)
}
