package com.intermarche.moninter.ui.splash.view

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.DialogFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.databinding.CommonsLoaderBinding
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.management.ItmConnectActivity.Companion.CONNECT_WITH_GOOGLE_KEY
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionActivity
import com.intermarche.moninter.ui.shared.viewmodel.LoaderAutobindedViewModel
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class SignInDialog : DialogFragment() {

    @Inject
    lateinit var tagManager: TagManager

    companion object {
        fun newInstance(withGoogle: Boolean = false) = SignInDialog().apply {
            arguments = Bundle().apply {
                putBoolean(CONNECT_WITH_GOOGLE_KEY, withGoogle)
            }
        }
    }

    private val itmConnectLauncherContract = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        when (it.resultCode) {
            Activity.RESULT_CANCELED -> dismiss()
            Activity.RESULT_OK -> {
                val isSocialLoginSuccess = it?.data?.hasExtra(
                    SocialAccountCompletionActivity.FINISH_SOCIAL_ACCOUNT_COMPLETION_SUCCESS
                ) == true
                callbacks?.onLoginSuccessForFreshVisitor(isSocialLoginSuccess)
                callbacks?.onSignInSuccess()
                dismiss()
            }
            else -> dismiss()
        }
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
        requiredArguments {
            val connectWithGoogle = getBoolean(CONNECT_WITH_GOOGLE_KEY, false)
            itmConnectLauncherContract.launch(
                ItmConnectActivity.createIntent(requireActivity(), connectWithGoogle)
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
    }

    override fun getTheme(): Int {
        return R.style.AppTheme_Callback
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val contextThemeWrapper =
            ContextThemeWrapper(activity, R.style.AppTheme)
        return inflater.cloneInContext(contextThemeWrapper)
            .inflate(R.layout.commons_loader, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = CommonsLoaderBinding.bind(view)
        binding.model = LoaderAutobindedViewModel()
    }

    interface Callbacks {
        fun onLoginSuccessForFreshVisitor(showAccountCreationSnackbar: Boolean) = Unit
        fun onSignInSuccess() = Unit
        fun onSignInFailure()
    }
}
