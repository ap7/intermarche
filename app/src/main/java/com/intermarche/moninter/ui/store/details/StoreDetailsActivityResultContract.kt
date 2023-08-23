package com.intermarche.moninter.ui.store.details

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Parcelable
import androidx.activity.result.contract.ActivityResultContract
import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.details.legacy.StoreDetailActivityLegacy
import com.intermarche.moninter.utils.intentFor
import kotlinx.android.parcel.Parcelize

class StoreDetailsActivityResultContract :
    ActivityResultContract<StoreDetailsLauncherParams, Intent?>() {
    override fun createIntent(context: Context, input: StoreDetailsLauncherParams): Intent {
        val intent = if (FeatureFlippingConfig.isNewStoreDetailUiEnabled()) {
            context.intentFor<StoreDetailActivity>().apply {
                putExtra(StoreLocatorNavConstant.EXTRA_STORE_ID, input.store.id)
            }
        } else {
            context.intentFor<StoreDetailActivityLegacy>().apply {
                putExtra(StoreLocatorNavConstant.EXTRA_STORE, input.store)
            }
        }
        return intent.apply {
            putExtra(StoreLocatorNavConstant.EXTRA_STORE_TYPE, input.storeType.value)
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): Intent? {
        return intent?.takeIf { resultCode == Activity.RESULT_OK }
    }
}

@Parcelize
@Keep
data class StoreDetailsLauncherParams(
    val storeType: StoreType,
    val store: Store,
) : Parcelable
