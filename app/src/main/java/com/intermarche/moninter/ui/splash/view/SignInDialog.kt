package com.intermarche.moninter.ui.splash.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.support.v4.app.DialogFragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.utils.launchSignInActivity

class SignInDialog : DialogFragment() {

    companion object {
        private const val AUTH_REQUEST_CODE = 150

        fun newInstance() = SignInDialog()
    }

    private var callbacks: Callbacks? = null

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        callbacks = (activity as? Callbacks).let { it }
        launchSignInActivity(AUTH_REQUEST_CODE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun getTheme(): Int {
        return R.style.FullScreenDialog
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.splash_screen_layout, container, false)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (resultCode == Activity.RESULT_CANCELED) {
            dismiss()
            return
        }
        when (requestCode) {
            AUTH_REQUEST_CODE ->
                if (resultCode == Activity.RESULT_OK) {
                    callbacks?.onSignInSuccess()
                } else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    callbacks?.onSignInFailure()
                    dismiss()
                }
            else -> {
                super.onActivityResult(requestCode, resultCode, data)
                dismiss()
            }
        }
    }

    interface Callbacks {
        fun onSignInSuccess()
        fun onSignInFailure()
    }
}