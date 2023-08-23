package com.intermarche.moninter.ui.store.storeLocator

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.SnackbarType
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.goToAppSettings
import com.intermarche.moninter.utils.isPermissionGranted

class LocationPermissionDelegate(
    private val hostActivity: AppCompatActivity,
    private val registry: ActivityResultRegistry,
    private val onPermissionAlreadyGranted: () -> Unit,
) : DefaultLifecycleObserver {

    companion object {
        private const val PERMISSION_REQUEST_KEY = "permission_request_key"
    }

    lateinit var permissionsLauncher: ActivityResultLauncher<Array<String>>

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        permissionsLauncher = registry.register(
            PERMISSION_REQUEST_KEY,
            owner,
            ActivityResultContracts.RequestMultiplePermissions(),
        ) { permissionMap ->
            val granted = permissionMap.values.any { it }
            if (granted) {
                onPermissionAlreadyGranted()
            } else {
                onPermissionRefused()
            }
        }
    }

    private fun onPermissionRefused() {
        showPermissionSnackBar(
            hostActivity.getString(R.string.store_locator_permission_go_to_param_action_label),
        ) {
            hostActivity.goToAppSettings()
        }
    }

    private fun showPermissionSnackBar(actionLabel: String, positiveAction: () -> Unit) {
        hostActivity.displaySnackbar(
            messageString = hostActivity.getString(
                R.string.store_locator_permission_rationale_message,
            ),
            actionLabelString = actionLabel,
            duration = Snackbar.LENGTH_LONG,
            snackbarType = SnackbarType.NORMAL,
            action = {
                positiveAction()
            },
        )
    }

    fun checkLocationPermission() {
        val isLocationPermissionGranted =
            hostActivity.isPermissionGranted(ACCESS_COARSE_LOCATION) ||
                hostActivity.isPermissionGranted(ACCESS_FINE_LOCATION)
        when {
            isLocationPermissionGranted -> onPermissionAlreadyGranted()
            shouldShowLocationRationale()
            -> {
                showPermissionSnackBar(
                    hostActivity.getString(R.string.store_locator_permission_rationale_action_label),
                ) {
                    permissionsLauncher.launch(
                        arrayOf(ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION),
                    )
                }
            }
            else -> permissionsLauncher.launch(
                arrayOf(ACCESS_COARSE_LOCATION, ACCESS_FINE_LOCATION),
            )
        }
    }

    private fun shouldShowLocationRationale() =
        hostActivity.shouldShowRequestPermissionRationale(
            ACCESS_COARSE_LOCATION,
        ) || hostActivity.shouldShowRequestPermissionRationale(
            ACCESS_FINE_LOCATION,
        )
}
