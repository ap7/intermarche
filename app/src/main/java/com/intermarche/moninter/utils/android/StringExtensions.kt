package com.intermarche.moninter.utils.android

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.text.Html
import android.text.Spannable
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StrikethroughSpan
import android.text.style.TextAppearanceSpan
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.domain.account.asMailInput
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.capitalize
import java.util.regex.Pattern

fun CharSequence.toSpannable(): Spannable = SpannableString(this)
fun Spannable.withColor(color: Int) = this.apply { setSpan(ForegroundColorSpan(color)) }
fun Spannable.withStrikethrough() = this.apply { setSpan(StrikethroughSpan()) }
fun Spannable.setSpan(span: Any) = setSpan(span, 0, length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
fun Spannable.withSpan(
    span: Any,
    start: Int = 0,
    end: Int = this.length,
    flags: Int = Spannable.SPAN_INCLUSIVE_EXCLUSIVE,
) = apply { setSpan(span, start, end, flags) }

fun String.toHtmlSpanned(): Spanned {
    val format = replace("\n", "<br>")
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        Html.fromHtml(format, Html.FROM_HTML_MODE_LEGACY)
    } else {
        @Suppress("DEPRECATION")
        Html.fromHtml(format)
    } ?: SpannableString("")
}

fun String.withAppearance(context: Context, @StyleRes appearance: Int) =
    toSpannable().withSpan(TextAppearanceSpan(context, appearance))

fun String.toCategoryFormat(context: Context): String {
    return context.resources.getString(R.string.product_cell_category, this)
}

fun String.containsHtml(): Boolean {
    return Pattern.compile("(<([^>]+)>)").matcher(this).find()
}

@SuppressLint("DefaultLocale")
fun String.capitalized(): String {
    return this.split(" ").joinToString(" ") {
        it.lowercase().capitalize()
    }
}

fun String.isEmailValid(): Either<Boolean, Int> {
    return when {
        this.length > 64 -> Either(false, R.string.signup_error_email_too_long)
        !Pattern.compile(Field.emailValidatorPattern).matcher(this.asMailInput())
            .matches() -> Either(
            false,
            R.string.signup_error_invalid_email,
        )

        else -> Either.OK
    }
}

fun buildCharSequence(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelCharSequence: CharSequence? = null,
): CharSequence {
    return when {
        labelString != null -> labelString
        labelRes != null -> getStringI18N(labelRes)
        labelCharSequence != null -> labelCharSequence
        else -> ""
    }
}

fun String.generateTextWithLink(
    link: String,
    color: Color = ItmColors.primary,
): AnnotatedString {
    val text = this
    return buildAnnotatedString {
        append(text)
        addStyle(
            SpanStyle(
                color = color,
                fontFamily = opensansFont,
                fontWeight = FontWeight.Bold,
            ),
            start = text.indexOf(link),
            end = text.indexOf(link) + link.length,
        )
    }
}
