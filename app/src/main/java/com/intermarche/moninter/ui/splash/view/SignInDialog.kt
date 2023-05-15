package com.intermarche.moninter.ui.splash.view

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import android.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.Keep
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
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
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize

class SignInDialog : DialogFragment() {

    @Inject
    lateinit var tagManager: TagManager

    private var connectWithGoogle: Boolean = false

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
                val provider = if (connectWithGoogle) {
                    LoginProvider.Google(isSocialLoginSuccess)
                } else LoginProvider.ITM()
                lifecycleScope.launch {
                    tagManager.tagContext.updateUserProvider(provider.trackingLabel)
                }
                callbacks?.onSignInSuccess(provider)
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
            connectWithGoogle = getBoolean(CONNECT_WITH_GOOGLE_KEY, false)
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
        fun onSignInSuccess(loginProvider: LoginProvider)
        fun onSignInFailure()
    }
}

@Keep
sealed class LoginProvider(open val trackingLabel: String) : Parcelable {
    @Keep
    @Parcelize
    data class ITM(override val trackingLabel: String = "itm") : LoginProvider(trackingLabel)

    @Keep
    @Parcelize
    data class Google(
        val isAccountIncompleteCompletion: Boolean = false,
        override val trackingLabel: String = "google"
    ) : LoginProvider(trackingLabel)
}
