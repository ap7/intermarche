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
import android.os.Build
import android.provider.CalendarContract
import android.provider.Settings
import android.text.Spannable
import android.util.DisplayMetrics
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.autofill.AutofillManager
import android.view.inputmethod.InputMethodManager
import android.webkit.WebSettings
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.lifecycle.ProcessLifecycleOwner
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.data.wording.WordingRepositoryImp.Companion.RESID_PREFIX
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.domain.NetworkInfo
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.signup.legacy.hintSubscriptionBirthDate
import com.intermarche.moninter.ui.account.signup.legacy.legalSubscriptionBirthDate
import com.intermarche.moninter.ui.account.signup.legacy.minSubscriptionBirthDate
import com.intermarche.moninter.ui.home.UiHomeProspectus
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.prospectus.view.FlutterProspectusActivity
import com.intermarche.moninter.ui.shared.views.ItmWebViewActivity
import com.intermarche.moninter.ui.splash.view.LoginProvider
import com.intermarche.moninter.ui.splash.view.SignInDialog
import com.intermarche.moninter.utils.android.buildCharSequence
import com.intermarche.moninter.utils.android.toSpannable
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.embedding.engine.FlutterEngineCache
import io.flutter.embedding.engine.dart.DartExecutor
import org.threeten.bp.LocalDate
import org.threeten.bp.ZonedDateTime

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

fun Activity.getInstallTime() = packageManager.getPackageInfo(packageName, 0).firstInstallTime

fun Activity.goTo(intent: Intent) {
    startActivity(intent)
}

fun Activity.openWebView(url: String, title: Int) {
    goTo(ItmWebViewActivity.createIntent(this, url, title))
}

fun Activity.webViewIntent(url: String, title: Int, overriderType: String = ""): Intent {
    return ItmWebViewActivity.createIntent(this, url, title, overriderType)
}

fun Activity.goTo(intent: Intent, requestCode: Int) {
    startActivityForResult(intent, requestCode)
}

@Deprecated(
    replaceWith = ReplaceWith("ActivityResultContract"),
    message = "Use android registerForActivityResult",
)
fun Fragment.goTo(intent: Intent, requestCode: Int) {
    startActivityForResult(intent, requestCode)
}

fun Fragment.goTo(intent: Intent) {
    startActivity(intent)
}

val Activity.injector
    get() = DaggerComponentInjector

val Fragment.injector
    get() = DaggerComponentInjector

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

@Suppress("ComplexCondition")
fun Activity.displaySnackbar(
    @StringRes messageRes: Int? = null,
    messageString: String? = null,
    messageCharSequence: CharSequence? = null,
    actionLabelString: String? = null,
    @StringRes actionLabelRes: Int? = null,
    actionLabelCharSequence: CharSequence? = null,
    duration: Int = Snackbar.LENGTH_SHORT,
    snackbarType: SnackbarType = SnackbarType.NORMAL,
    view: View? = null,
    action: ((Snackbar) -> Unit)? = null,
): Snackbar {
    val messageWithFont = buildCharSequence(
        messageString,
        messageRes,
        messageCharSequence,
    ).let {
        val spannable = it.toSpannable()
        spannable.setSpan(
            FontProvider.FontType.OPENSANS,
            0,
            it.length,
            Spannable.SPAN_INCLUSIVE_INCLUSIVE,
        )
        spannable
    }
    val contentView =
        if (this is NavigableActivity) {
            rootView.findViewById(R.id.snack_bar_contenainer)
        } else {
            view ?: rootView
        }
    return Snackbar.make(contentView, messageWithFont, duration)
        .apply {
            if (action != null && (
                    actionLabelString != null ||
                        actionLabelRes != null ||
                        actionLabelCharSequence != null
                    )
            ) {
                setAction(
                    buildCharSequence(actionLabelString, actionLabelRes, actionLabelCharSequence),
                ) { action(this) }
            }
            setActionTextColor(getColorCompat(snackbarType.actionColorResId))
            setBackgroundTint(getColorCompat(snackbarType.backgroundColorRes))
            setTextColor(getColorCompat(snackbarType.textColorRes))
            show()
        }
}

fun Activity.displayPdfFileOrShowError(uri: Uri) {
    if (!openPdfFile(uri)) {
        displaySnackbar(
            messageRes = R.string.order_details_invoice_open_pdf_failed,
            duration = Snackbar.LENGTH_LONG,
        )
    }
}

enum class SnackbarType(
    val actionColorResId: Int,
    val backgroundColorRes: Int,
    val textColorRes: Int,
) {
    NORMAL(R.color.white, R.color.grey800, R.color.white),
    ERROR(R.color.primary, R.color.grey800, R.color.white),
    POSITIVE(R.color.positive_color, R.color.green50, R.color.positive_color),
}

fun Context.toast(message: String, duration: Int = Toast.LENGTH_LONG) =
    Toast.makeText(this, message, duration).show()

fun Context.toast(messageRes: Int, duration: Int = Toast.LENGTH_LONG) =
    Toast.makeText(this, messageRes, duration).show()

fun Context.addEventToCalendar(
    title: String,
    startDate: ZonedDateTime?,
    endDate: ZonedDateTime?,
    availability: Int = CalendarContract.Events.AVAILABILITY_BUSY,
    location: String? = null,
) {
    startActivity(
        Intent(Intent.ACTION_INSERT)
            .setData(CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startDate?.toEpochMilli())
            .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endDate?.toEpochMilli())
            .putExtra(CalendarContract.Events.TITLE, title)
            .putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            .putExtra(CalendarContract.Events.AVAILABILITY, availability),
    )
}

fun Context.showDatePicker(
    listener: DatePickerDialog.OnDateSetListener,
    hintDate: LocalDate? = null,
    titleRes: Int = R.string.full_form_field_birthdate,
    maxDate: Long = legalSubscriptionBirthDate.toEpochMilli(),
    minDate: Long? = minSubscriptionBirthDate.toEpochMilli(),
): DatePickerDialog {
    return (hintDate ?: hintSubscriptionBirthDate).let { date ->
        DatePickerDialog(
            this,
            R.style.custom_datepicker_spinner_style,
            listener,
            date.year,
            date.monthValue.minus(1),
            date.dayOfMonth,
        ).apply {
            setTitle(titleRes)
            datePicker.maxDate = maxDate
            minDate?.let {
                datePicker.minDate = minDate
            }
            show()
        }
    }
}

fun Activity.launchProspectus(paperEnabled: Boolean, prospectus: UiHomeProspectus) {
    if (paperEnabled) {
        openCustomTab(uri = prospectus.catalogUrl.toUri())
    } else {
        goTo(
            FlutterProspectusActivity.createIntent(
                this,
                prospectus.name,
                prospectus.catalogId,
            ),
        )
    }
}

fun Fragment.launchSignInFragment(provider: LoginProvider = LoginProvider.ITM()) {
    return SignInDialog.newInstance(provider).show(childFragmentManager, "SignInDialog")
}

fun FragmentActivity.launchSignInFragment(provider: LoginProvider = LoginProvider.ITM()) {
    return SignInDialog.newInstance(provider).show(supportFragmentManager, "SignInDialog")
}

fun AppCompatActivity.launchSignInFragment(provider: LoginProvider = LoginProvider.ITM()) {
    return SignInDialog.newInstance(provider)
        .show(this@launchSignInFragment.supportFragmentManager, "SignInDialog")
}

val AppCompatActivity.retrieveSignInFragment: SignInDialog?
    get() = (supportFragmentManager.findFragmentByTag("SignInDialog") as? SignInDialog).let { it }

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

const val PDF_FILE_TYPE = "application/pdf"
fun Context.openPdfFile(uri: Uri): Boolean {
    return try {
        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, PDF_FILE_TYPE)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
        this.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        CrashlyticsExceptionReporter.reportNotFatalException(e, "open Pdf file $uri")
        false
    }
}

fun Context.dialPhoneNumber(uri: Uri): Boolean =
    kotlin.runCatching {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = uri
        }
        this.startActivity(intent)
    }.isSuccess

fun Activity.openFileFromUri(uri: Uri) {
    val mime = contentResolver.getType(uri)
    val intent = Intent()
    intent.action = Intent.ACTION_VIEW
    intent.setDataAndType(uri, mime)
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    startActivity(intent)
}

fun Context.goToAppSettings() {
    try {
        startActivity(
            Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", packageName, null),
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    } catch (e: ActivityNotFoundException) {
        CrashlyticsExceptionReporter.reportNotFatalException(e, "goToAppSettings Failed")
    }
}

fun Context.getStringResourceId(c: CharSequence?, id: Int): String {
    return if (c != null && !c.contains("$RESID_PREFIX")) {
        getResourceIdName(id)
    } else {
        c?.toString() ?: getResourceIdName(id)
    }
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

class XanderUserAgentException(val error: Throwable) : Exception(error)

fun Context.getXanderUserAgent(): String? = kotlin.runCatching {
    WebSettings.getDefaultUserAgent(this)
}.onFailure {
    CrashlyticsExceptionReporter.reportNotFatalException(XanderUserAgentException(it))
}.getOrNull()

fun Context.cacheFlutterEngine(engineId: String = MonInterApplication.PROSPECTUS_ENGINE) {
    // Flutter
    val flutterEngine = FlutterEngine(this) // Instantiate a FlutterEngine.
    flutterEngine.dartExecutor.executeDartEntrypoint(
        DartExecutor.DartEntrypoint.createDefault(),
    ) // Start executing Dart code to pre-warm the FlutterEngine.
    FlutterEngineCache.getInstance().put(
        engineId,
        flutterEngine,
    ) // Cache the FlutterEngine to be used by FlutterActivity.
}

fun Context.getFlutterEngine(engineId: String = MonInterApplication.PROSPECTUS_ENGINE): FlutterEngine? {
    val flutterEngineCache = FlutterEngineCache.getInstance()
    if (!flutterEngineCache.contains(engineId)) {
        cacheFlutterEngine(engineId)
    }
    return flutterEngineCache.get(MonInterApplication.PROSPECTUS_ENGINE)
}

fun Context.showAutoFillConfirmation() {
    kotlin.runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val autofillManager: AutofillManager? =
                getSystemService(AutofillManager::class.java)
            autofillManager?.takeIf { it.isAutofillSupported && it.isEnabled }?.commit()
        }
    }
}
