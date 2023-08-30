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
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.databinding.CommonsLoaderBinding
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.account.management.ItmConnectActivity
import com.intermarche.moninter.ui.account.management.ItmConnectActivity.Companion.LOGIN_PROVIDER_KEY
import com.intermarche.moninter.ui.account.management.socialAccount.SocialAccountCompletionActivity
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.shared.viewmodel.LoaderAutobindedViewModel
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import javax.inject.Inject

class SignInDialog : DialogFragment() {

    @Inject
    lateinit var tagManager: TagManager

    private var loginProvider: LoginProvider = LoginProvider.ITM()

    companion object {
        fun newInstance(provider: LoginProvider = LoginProvider.ITM()) = SignInDialog().apply {
            arguments = Bundle().apply {
                putParcelable(LOGIN_PROVIDER_KEY, provider)
            }
        }
    }

    private val itmConnectLauncherContract = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        when (it.resultCode) {
            Activity.RESULT_CANCELED -> dismiss()
            Activity.RESULT_OK -> {
                val isSocialLoginSuccess = it?.data?.hasExtra(
                    SocialAccountCompletionActivity.FINISH_SOCIAL_ACCOUNT_COMPLETION_SUCCESS,
                ) == true
                val provider = when (val value = loginProvider) {
                    is LoginProvider.Apple -> value.copy(
                        isAccountIncompleteCompletion = isSocialLoginSuccess,
                    )

                    is LoginProvider.Google -> value.copy(
                        isAccountIncompleteCompletion = isSocialLoginSuccess,
                    )

                    is LoginProvider.ITM -> value
                }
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
            loginProvider = parcelable(LOGIN_PROVIDER_KEY) ?: LoginProvider.ITM()
            itmConnectLauncherContract.launch(
                ItmConnectActivity.createIntent(requireActivity(), loginProvider),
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
        savedInstanceState: Bundle?,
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
sealed class LoginProvider(open val trackingLabel: String, open val isActivated: Boolean) :
    Parcelable {
    @Keep
    @Parcelize
    data class ITM(override val trackingLabel: String = "itm") :
        LoginProvider(trackingLabel, isActivated = true)

    @Keep
    @Parcelize
    data class Google(
        val isAccountIncompleteCompletion: Boolean = false,
        override val trackingLabel: String = "google",
        override val isActivated: Boolean = FeatureFlippingConfig.isSocialLoginWithGoogleEnabled(),
    ) : LoginProvider(trackingLabel, isActivated)

    @Keep
    @Parcelize
    data class Apple(
        val isAccountIncompleteCompletion: Boolean = false,
        override val trackingLabel: String = "apple",
        override val isActivated: Boolean = FeatureFlippingConfig.isSocialLoginWithAppleEnabled(),
    ) : LoginProvider(trackingLabel, isActivated)
}
