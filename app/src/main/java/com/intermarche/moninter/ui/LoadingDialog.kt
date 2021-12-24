package com.intermarche.moninter.ui

import android.content.Context
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R

fun Context.displayLoadingDialog() = loadingDialog().show()

fun Context.loadingDialog(theme: Int = R.style.AppTheme_Dialog_Loading): AlertDialog =
    AlertDialog.Builder(this, theme).run {
        setView(R.layout.loading_dialog)
        setCancelable(false)
        create()
    }
