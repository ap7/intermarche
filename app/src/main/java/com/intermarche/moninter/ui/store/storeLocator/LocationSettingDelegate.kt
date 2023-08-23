package com.intermarche.moninter.ui.store.storeLocator

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.app.Activity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.annotation.UiThread
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.LocationSettingsResponse
import com.google.android.gms.location.Priority
import com.google.android.gms.location.SettingsClient
import com.google.android.gms.tasks.Task
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.isPermissionGranted

/**
 * Delegate to handle Play service api Error and Gps Settings
 */
class LocationSettingDelegate(
    private val hostFragment: BaseFragment,
) : DefaultLifecycleObserver {

    companion object {
        const val PLAY_ERROR_REQUEST_CODE = 500
    }

    private val googleApiAvailability by lazy { GoogleApiAvailability.getInstance() }
    private val fusedLocationProviderClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(hostFragment.requireContext())
    }

    private lateinit var resolutionForResult: ActivityResultLauncher<IntentSenderRequest>
    private var needToCheckErrorResolution = false
    private var lastDoAction: (() -> Unit)? = {}

    init {
        hostFragment.lifecycle.addObserver(this)
    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        resolutionForResult = hostFragment.registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult(),
        ) { activityResult ->
            if (activityResult.resultCode == Activity.RESULT_OK) {
                checkLocationSettings()
            } else {
                cleanUpAndShowError()
            }
        }
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        lastDoAction?.takeIf { needToCheckErrorResolution }?.let {
            needToCheckErrorResolution = false
            checkPlayServiceApiOrShowError()
        }
    }

    @UiThread
    @RequiresPermission(anyOf = [ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION])
    fun checkApiAndSetting(action: () -> Unit) {
        val isLocationPermissionGranted =
            hostFragment.requireContext().isPermissionGranted(ACCESS_COARSE_LOCATION) ||
                hostFragment.requireContext().isPermissionGranted(ACCESS_FINE_LOCATION)
        if (isLocationPermissionGranted) {
            needToCheckErrorResolution = false
            lastDoAction = action
            checkPlayServiceApiOrShowError()
        }
    }

    private fun checkPlayServiceApiOrShowError() {
        val state =
            googleApiAvailability.isGooglePlayServicesAvailable(hostFragment.requireContext())
        when (state) {
            ConnectionResult.SUCCESS -> {
                needToCheckErrorResolution = false
                checkLocationApi()
            }
            else -> {
                handlePlayServiceAvailabilityError(state)
            }
        }
    }

    private fun handlePlayServiceAvailabilityError(state: Int) {
        if (googleApiAvailability.isUserResolvableError(state) && !needToCheckErrorResolution) {
            val errorDialog = googleApiAvailability.getErrorDialog(
                hostFragment,
                state,
                PLAY_ERROR_REQUEST_CODE,
            ) {
                cleanUpAndShowError()
            }
            if (errorDialog == null) {
                showUnrecoverableSettingErrorDialog()
            } else if (hostFragment.lifecycle.currentState.isAtLeast(
                    Lifecycle.State.STARTED,
                )
            ) {
                errorDialog.show()
                needToCheckErrorResolution = true
            } else {
                showUnrecoverableSettingErrorDialog()
            }
        } else {
            showUnrecoverableSettingErrorDialog()
        }
    }

    private fun checkLocationApi() {
        googleApiAvailability.checkApiAvailability(fusedLocationProviderClient)
            .addOnCompleteListener { task ->
                if (hostFragment.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                    if (task.isSuccessful) {
                        checkLocationSettings()
                    } else if (!task.isCanceled) {
                        cleanUpAndShowError()
                    }
                }
            }
    }

    private fun checkLocationSettings() {
        val locationRequest = LocationRequest.create().apply {
            interval = 0L
            fastestInterval = 0L
            priority = Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
        val settingsClient: SettingsClient =
            LocationServices.getSettingsClient(hostFragment.requireActivity())
        val task: Task<LocationSettingsResponse> =
            settingsClient.checkLocationSettings(builder.build())

        task.addOnSuccessListener { response ->
            val states = response.locationSettingsStates
            states?.takeIf { it.isLocationPresent && lastDoAction != null }?.let {
                lastDoAction?.invoke() ?: cleanUpAndShowError()
                lastDoAction = null
            } ?: cleanUpAndShowError()
        }
        task.addOnFailureListener { e ->
            if (e is ResolvableApiException) {
                runCatching {
                    val intentSenderRequest = IntentSenderRequest
                        .Builder(e.resolution).build()
                    resolutionForResult.launch(intentSenderRequest)
                }.onFailure {
                    cleanUpAndShowError()
                }
            } else {
                cleanUpAndShowError()
            }
        }
    }

    private fun cleanUpAndShowError() {
        lastDoAction = null
        showUnrecoverableSettingErrorDialog()
    }

    private fun showUnrecoverableSettingErrorDialog() {
        hostFragment.requireContext().showAlertDialog {
            setTitle(R.string.store_locator_play_service_error_title)
            setMessage(R.string.store_locator_play_service_error_content)
            setPositiveButton(R.string.store_locator_play_service_error_action) { _, _ -> }
        }
    }
}
