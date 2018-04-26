package com.intermarche.moninter.ui.account.management.profile

import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.show

interface FormViewManager {
    val submitButton: LoadingButton
}

fun FormViewManager.showSubmitButton(animated: Boolean = true): Unit = submitButton.show(animated)
