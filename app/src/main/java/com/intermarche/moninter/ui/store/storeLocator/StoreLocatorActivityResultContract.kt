package com.intermarche.moninter.ui.store.storeLocator

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE_TYPE
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.utils.intentFor

class StoreLocatorActivityResultContract : ActivityResultContract<StoreType, Store?>() {

    override fun createIntent(context: Context, input: StoreType): Intent {
        return if (FeatureFlippingConfig.isStoreLocatorEnabled()) {
            context.intentFor<StoreLocatorActivityV2>().apply {
                putExtra(EXTRA_STORE_TYPE, input.value)
            }
        } else {
            context.intentFor<StoreLocatorActivity>().apply {
                putExtra(EXTRA_STORE_TYPE, input.value)
            }
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Store? =
        intent?.takeIf { resultCode == Activity.RESULT_OK }?.getParcelableExtra(EXTRA_STORE)
}
