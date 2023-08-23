package com.intermarche.moninter.ui.account.recaptcha

import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.safetynet.SafetyNet
import com.google.android.recaptcha.Recaptcha
import com.google.android.recaptcha.RecaptchaAction
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.launch

class RecaptchaMangerImpl : RecaptchaManager {
    override fun checkCaptcha(
        activity: FragmentActivity,
        captchaKey: String,
        captchaLog: RecaptchaManager.CaptchaLog,
        actionAfterRecaptcha: (String?) -> Unit,
        onErrorAction: () -> Unit,
    ) {
        if (FeatureFlippingConfig.isRecaptchaEnterpriseEnabled()) {
            activity.lifecycleScope.launch {
                Recaptcha.getClient(activity.application, captchaKey)
                    .mapCatching { client ->
                        client.execute(RecaptchaAction.custom(captchaLog.value)).getOrThrow()
                    }.onSuccess { token ->
                        actionAfterRecaptcha(token)
                    }.onFailure {
                        onErrorAction()
                    }
            }
        } else {
            SafetyNet.getClient(activity).verifyWithRecaptcha(BuildConfig.SAFETYNET_KEY)
                .addOnSuccessListener(activity) { response ->
                    val userResponseToken = response.tokenResult
                    actionAfterRecaptcha(userResponseToken)
                }
                .addOnFailureListener(activity) {
                    onErrorAction()
                }
        }
    }
}
