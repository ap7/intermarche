package com.intermarche.moninter.ui

import android.content.Context
import android.content.DialogInterface
import android.support.v7.app.AlertDialog
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.inflate


class AlertDialogHelper(private val context: Context) {

    private val builder = AlertDialog.Builder(context)

    fun setTitle(resId: Int): AlertDialogHelper {
        builder.setCustomTitle(inflateTitle().apply { setText(resId) })
        return this
    }

    fun setTitle(title: CharSequence): AlertDialogHelper {
        builder.setCustomTitle(inflateTitle().apply { text = title })
        return this
    }

    fun setMessage(resId: Int): AlertDialogHelper {
        builder.setView(inflateBody().apply { setText(resId) })
        return this
    }

    fun setMessage(resId: CharSequence): AlertDialogHelper {
        builder.setView(inflateBody().apply { text = resId })
        return this
    }

    fun setPositiveButton(textId: Int, listener: (DialogInterface, Int) -> Unit): AlertDialogHelper {
        builder.setPositiveButton(textId, listener)
        return this
    }

    fun setPositiveButton(text: CharSequence, listener: (DialogInterface, Int) -> Unit): AlertDialogHelper {
        builder.setPositiveButton(text, listener)
        return this
    }


    fun setNegativeButton(textId: Int, listener: (DialogInterface, Int) -> Unit): AlertDialogHelper {
        builder.setNegativeButton(textId, listener)
        return this
    }

    fun setNegativeButton(text: CharSequence, listener: (DialogInterface, Int) -> Unit): AlertDialogHelper {
        builder.setNegativeButton(text, listener)
        return this
    }


    fun create() = builder.create()
    fun show() = builder.show()

    private fun inflateTitle() = context.inflate(R.layout.alertdialog_title) as TextView
    private fun inflateBody() = context.inflate(R.layout.alertdialog_message) as TextView
}

fun Context.createAlertDialog(f: AlertDialogHelper.() -> AlertDialogHelper): AlertDialog {
    return AlertDialogHelper(this).f().create()
}

fun Context.showAlertDialog(f: AlertDialogHelper.() -> AlertDialogHelper): AlertDialog {
    return AlertDialogHelper(this).f().show()
}