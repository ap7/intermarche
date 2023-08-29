package com.intermarche.moninter.tools.consent

import android.app.Activity
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface ConsentManager {
    fun checkVendor(vendor: Vendors): Boolean
    fun observeVendor(vendor: Vendors): StateFlow<Boolean>
    fun observePurpose(purposes: Purposes): StateFlow<Boolean>
    fun needToShowConstDialog(): SharedFlow<Boolean>
    fun checkPurposes(purposes: Purposes): Boolean
    fun showPreferenceNotice(activity: Activity)
    fun onUserConsentChanged(): SharedFlow<Boolean>

    fun isConsentRequired(): Boolean
}
