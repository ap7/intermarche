package com.intermarche.moninter.ui.store.storeLocator

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.shared.entities.parcelable
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE_LOC_FLOW_TYPE
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE_TYPE
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.utils.intentFor

class StoreLocatorActivityResultContract :
    ActivityResultContract<StoreLocatorLauncherParams, Store?>() {

    override fun createIntent(
        context: Context,
        input: StoreLocatorLauncherParams,
    ): Intent {
        return context.intentFor<StoreLocatorActivity>().apply {
            putExtra(EXTRA_STORE_TYPE, input.storeType)
            putExtra(EXTRA_STORE_LOC_FLOW_TYPE, input.flowType)
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Store? =
        intent?.takeIf { resultCode == Activity.RESULT_OK }?.parcelable(EXTRA_STORE)
}

@Keep
class StoreLocatorLauncherParams(
    val storeType: StoreType,
    val flowType: StoreLocFlowType = StoreLocFlowType.USUAL_FLOW,
)
