package com.intermarche.moninter.tools.consent

import com.intermarche.moninter.tools.Purposes
import com.intermarche.moninter.ui.BaseActivity
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface ConsentManager {
    fun checkVendor(vendor: Vendors): Boolean
    fun observeVendor(vendor: Vendors): StateFlow<Boolean>
    fun observePurpose(purposes: Purposes): StateFlow<Boolean>
    fun needToShowConstDialog(): SharedFlow<Boolean>
    fun checkPurposes(purposes: Purposes): Boolean
    fun showPreferenceNotice(activity: BaseActivity)
    fun onUserConsentChanged(): SharedFlow<Boolean>
}
