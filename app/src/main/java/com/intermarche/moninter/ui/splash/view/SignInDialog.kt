package com.intermarche.moninter.ui.splash.view

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.launchSignInActivity
import javax.inject.Inject

class SignInDialog : DialogFragment() {

    @Inject
    lateinit var tagManager: TagManager

    companion object {
        private const val AUTH_REQUEST_CODE = 150

        fun newInstance() = SignInDialog()
    }

    private val callbacks: Callbacks?
        get() = when {
            activity is Callbacks -> activity as? Callbacks
            parentFragment is Callbacks -> parentFragment as? Callbacks
            else -> null
        }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        injector.appComponent().inject(this)
        launchSignInActivity(AUTH_REQUEST_CODE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun getTheme(): Int {
        return R.style.FullScreenDialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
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
                    requireActivity().let {
                        tagManager.tagEvent(
                            it.applicationContext,
                            eventLabel = getString(R.string.event_label_succes),
                            appellant = getString(R.string.interaction_signin_sign_in)
                        )
                    }
                    callbacks?.onSignInSuccess()
                    dismiss()
                } else if (resultCode == ItmConnectActivity.FAIL_RESULT_CODE) {
                    requireActivity().let {
                        tagManager.tagEvent(
                            it.applicationContext,
                            eventLabel = getString(R.string.event_label_fail),
                            appellant = getString(R.string.interaction_signin_sign_in)
                        )
                    }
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
