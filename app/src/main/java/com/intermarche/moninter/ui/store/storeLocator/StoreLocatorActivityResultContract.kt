package com.intermarche.moninter.ui.store.storeLocator

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_INCOMPLETE_ACCOUNT_FLOW
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE_TYPE
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.utils.intentFor
import proguard.annotation.Keep

class StoreLocatorActivityResultContract :
    ActivityResultContract<StoreLocatorLauncherParams, Store?>() {

    override fun createIntent(
        context: Context,
        input: StoreLocatorLauncherParams
    ): Intent {
        return if (FeatureFlippingConfig.isStoreLocatorEnabled()) {
            context.intentFor<StoreLocatorActivityV2>().apply {
                putExtra(EXTRA_STORE_TYPE, input.storeType)
                putExtra(EXTRA_INCOMPLETE_ACCOUNT_FLOW, input.isAccountIncompleteFlow)
            }
        } else {
            context.intentFor<StoreLocatorActivity>().apply {
                putExtra(EXTRA_STORE_TYPE, input.storeType.value)
            }
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Store? =
        intent?.takeIf { resultCode == Activity.RESULT_OK }?.getParcelableExtra(EXTRA_STORE)
}

@Keep
class StoreLocatorLauncherParams(
    val storeType: StoreType,
    val isAccountIncompleteFlow: Boolean = false
)
