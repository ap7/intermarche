package com.intermarche.moninter.ui

import android.content.Context
import android.content.DialogInterface
import android.content.DialogInterface.OnDismissListener
import android.graphics.Typeface
import android.text.method.MovementMethod
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.FontProvider
import com.intermarche.moninter.utils.FontProvider.FontType.OPENSANS
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.inflateStub

class AlertDialogHelper(private val context: Context) {

    private val builder = MaterialAlertDialogBuilder(context)
    private var icon: Int? = null
    private var title: CharSequence? = null

    fun setIcon(icon: Int): AlertDialogHelper {
        this.icon = icon
        return this
    }

    fun setTitle(resId: Int): AlertDialogHelper {
        title = context.getString(resId)
        return this
    }

    fun setTitle(title: CharSequence): AlertDialogHelper {
        this.title = title
        return this
    }

    fun setMessage(resId: Int): AlertDialogHelper {
        builder.setView(inflateBody().apply { setText(resId) })
        return this
    }

    fun setMessage(text: CharSequence): AlertDialogHelper {
        builder.setView(inflateBody().apply { setText(text) })
        return this
    }

    fun setMessage(text: CharSequence, movementMethod: MovementMethod): AlertDialogHelper {
        builder.setView(
            inflateBody().apply {
                setText(text)
                this.movementMethod = movementMethod
            }
        )
        return this
    }

    fun setPositiveButton(
        textId: Int,
        listener: (DialogInterface, Int) -> Unit
    ): AlertDialogHelper {
        builder.setPositiveButton(textId, listener)
        return this
    }

    fun setPositiveButton(
        text: CharSequence,
        listener: (DialogInterface, Int) -> Unit
    ): AlertDialogHelper {
        builder.setPositiveButton(text, listener)
        return this
    }

    fun setNegativeButton(
        textId: Int,
        listener: (DialogInterface, Int) -> Unit
    ): AlertDialogHelper {
        builder.setNegativeButton(textId, listener)
        return this
    }

    fun setNegativeButton(
        text: CharSequence,
        listener: (DialogInterface, Int) -> Unit
    ): AlertDialogHelper {
        builder.setNegativeButton(text, listener)
        return this
    }

    fun setNeutralButton(textId: Int, listener: (DialogInterface, Int) -> Unit): AlertDialogHelper {
        builder.setNegativeButton(textId, listener)
        return this
    }

    fun setNeutralButton(
        text: CharSequence,
        listener: (DialogInterface, Int) -> Unit
    ): AlertDialogHelper {
        builder.setNeutralButton(text, listener)
        return this
    }

    fun setCancelable(isCancelable: Boolean): AlertDialogHelper {
        builder.setCancelable(isCancelable)
        return this
    }

    fun setOnDismissListener(dismissListener: OnDismissListener): AlertDialogHelper {
        builder.setOnDismissListener(dismissListener)
        return this
    }

    fun create(): AlertDialog = builder.apply {
        if (icon != null || title != null) {
            configureTitle()
        }
    }.create()

    fun show() = create().apply { show() }

    private fun configureTitle() = inflateTitle().apply {
        title?.let { inflateStub<TextView>(R.id.text_stub).wording = it }
        icon?.let { inflateStub<ImageView>(R.id.icon_stub).setImageResource(it) }
        builder.setCustomTitle(this)
    }

    private fun inflateTitle() = context.inflate(R.layout.alertdialog_title) as ViewGroup
    private fun inflateBody() = context.inflate(R.layout.alertdialog_message) as TextView
}

private fun setButtonsFonts(dialog: AlertDialog) {
    dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
        isAllCaps = false
        typeface = FontProvider.getFont(context, OPENSANS, Typeface.BOLD)
    }
    dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.apply {
        isAllCaps = false
        typeface = FontProvider.getFont(context, OPENSANS, Typeface.BOLD)
    }
    dialog.getButton(AlertDialog.BUTTON_NEUTRAL)?.apply {
        isAllCaps = false
        typeface = FontProvider.getFont(context, OPENSANS, Typeface.BOLD)
    }
}

fun Context.createAlertDialog(f: AlertDialogHelper.() -> AlertDialogHelper): AlertDialog {
    return AlertDialogHelper(this).f().create().apply {
        setButtonsFonts(this)
    }
}

fun Context.showAlertDialog(f: AlertDialogHelper.() -> AlertDialogHelper): AlertDialog {
    return AlertDialogHelper(this).f().show().apply {
        setButtonsFonts(this)
    }
}
