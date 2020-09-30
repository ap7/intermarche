package com.intermarche.moninter.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.widget.FrameLayout
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import com.batch.android.Batch.Debug.startDebugActivity
import com.google.android.material.navigation.NavigationView
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.featureflipping.Feature
import com.intermarche.moninter.domain.featureflipping.FeatureFlippingIds.DISPLAY_WORDING_FEATURE_ID
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.tools.environmentswitch.Environment
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.HOMOLOGATION
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.INT
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.POSTPROD
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.PREPROD
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.PROD
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.QA
import com.intermarche.moninter.tools.environmentswitch.LocalEnvironmentSwitch
import com.intermarche.moninter.ui.tagdebug.TagDebugActivity
import com.intermarche.moninter.utils.TapTargetUtils
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.intentFor
import timber.log.Timber
import kotlin.math.sqrt


abstract class BuildTypeActivity : AppCompatActivity() {
    var appFeatures: List<Feature> = emptyList()
    lateinit var sensorManager: SensorManager
    var accel = 10F
    var currentAccel = SensorManager.GRAVITY_EARTH
    var lastAccel = SensorManager.GRAVITY_EARTH
    val sensorListener = object : SensorEventListener {
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) { }

        override fun onSensorChanged(event: SensorEvent) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            lastAccel = currentAccel
            currentAccel = sqrt((x*x + y*y + z*z).toDouble()).toFloat()
            val delta = currentAccel - lastAccel
            accel = accel * 0.9F + delta
            if (accel > 15) {
                Timber.d("shake! $accel $delta")
                val isChecked = LocalFeatureFlipping.isFeatureActivated(DISPLAY_WORDING_FEATURE_ID)
                LocalFeatureFlipping.updateFeature(DISPLAY_WORDING_FEATURE_ID, !isChecked)

                // restart activity
                finish()
                overridePendingTransition(0, 0)
                startActivity(intent)
                overridePendingTransition(0, 0);
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    override fun onResume() {
        sensorManager.registerListener(sensorListener, sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER), SensorManager.SENSOR_DELAY_NORMAL)
        super.onResume()
    }

    override fun onPause() {
        sensorManager.unregisterListener(sensorListener)
        super.onPause()
    }

    override fun setContentView(view: View?) {
        super.setContentView(initializeDebugDrawer(view))
    }

    override fun setContentView(view: View?, params: ViewGroup.LayoutParams?) {
        super.setContentView(initializeDebugDrawer(view), params)
    }

    override fun setContentView(layoutResID: Int) {
        super.setContentView(initializeDebugDrawer(inflate(layoutResID)))
    }

    private fun initializeDebugDrawer(nestedView: View?): View {
        appFeatures = LocalFeatureFlipping.appFeatures
        val debugContainerView = inflate(R.layout.debug_drawer_layout, null, false)
        val debugContentView = debugContainerView.findViewById<FrameLayout>(R.id.debug_content_view)
        nestedView?.let { debugContentView.addView(it, ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)) }
        initializeFeatureToggleSection(debugContainerView)
        return debugContainerView
    }

    private fun initializeFeatureToggleSection(debugContainerView: View) {
        var i = 0
        val debugNavigationView = debugContainerView.findViewById<NavigationView>(R.id.debug_drawer_navigation)
        populateFeatureFlippingSubMenu(debugContainerView)
        val resetAllButton = debugNavigationView.menu.findItem(R.id.reset_all_features_button)
        resetAllButton.apply {
            setOnMenuItemClickListener {
                appFeatures = LocalFeatureFlipping.appFeatures
                LocalFeatureFlipping.resetFeatureFlippingSharedPref()
                debugNavigationView.menu.removeGroup(R.id.features_flipping_group)
                initializeFeatureToggleSection(debugContainerView)
                true
            }
            this.isVisible = BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")
        }
        val resetHighlightButton = debugNavigationView.menu.findItem(R.id.reset_highlight)
        resetHighlightButton.apply {
            setOnMenuItemClickListener {
                TapTargetUtils.resetHighlight()
                true
            }
            this.isVisible = BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")
        }

        val batchDebuggerButton = debugNavigationView.menu.findItem(R.id.batch_debugger_button)
        batchDebuggerButton.apply {
            setOnMenuItemClickListener {
                startDebugActivity(this@BuildTypeActivity)
                true
            }
        }
        val analyticsDebuggerButton = debugNavigationView.menu.findItem(R.id.analytics)
        analyticsDebuggerButton.apply {
            setOnMenuItemClickListener {
                goTo(intentFor<TagDebugActivity>())
                true
            }
        }
        while (i < debugNavigationView.menu.size()) {
            val menuItem = debugNavigationView.menu.getItem(i)
            if (menuItem.groupId == R.id.env_group) {
                // Add a toggle button to each environment menu item
                val menuItemSwitchView = Switch(this)
                menuItemSwitchView.setOnClickListener { _ -> updateEnvironment(debugNavigationView.menu, menuItem) }
                menuItem.actionView = menuItemSwitchView

                // Display selected environment
                menuItemSwitchView.isChecked = LocalEnvironmentSwitch.selectedEnvironment() == menuItem.itemId.environment()
            } else if (menuItem.groupId == R.id.features_flipping_group) {
                val menuItemSwitchView = Switch(this)
                if (BuildConfig.BUILD_TYPE in arrayOf("rc", "ct")) {
                    menuItem?.isVisible = false
                } else {
                    menuItemSwitchView.setOnClickListener { _ -> toggleFeature(menuItem) }
                    menuItem.actionView = menuItemSwitchView

                    // Display toggled features as checked in the menu
                }
                val currentFeature = appFeatures.firstOrNull { it.featureName == menuItem.title.toString() }
                currentFeature?.let {
                    menuItemSwitchView.isChecked = LocalFeatureFlipping.isFeatureActivated(it.featureId)
                }
            }
            i++
        }
    }

    private fun populateFeatureFlippingSubMenu(debugContainerView: View) {
        val groupId = R.id.features_flipping_group
        val debugNavigationView = debugContainerView.findViewById<NavigationView>(R.id.debug_drawer_navigation)
        var i = 200
        appFeatures.map {
            debugNavigationView.menu.add(groupId, Menu.NONE, i++, it.featureName)
        }
    }

    private fun toggleFeature(menuItem: MenuItem) {
        val menuItemSwitchView: Switch = menuItem.actionView as Switch
        val clickedFeature = appFeatures.firstOrNull { it.featureName == menuItem.title.toString() }
        clickedFeature?.let {
            LocalFeatureFlipping.updateFeature(it.featureId, menuItemSwitchView.isChecked)

        }
    }

    private fun updateEnvironment(menu: Menu, menuItem: MenuItem) {
        var i = 0
        while (i < menu.size()) {
            if (menu.getItem(i).groupId == R.id.env_group) {
                val menuItemSwitchView: Switch = menu.getItem(i).actionView as Switch
                menuItemSwitchView.isChecked = menu.getItem(i) == menuItem

                if (menu.getItem(i) == menuItem) {
                    LocalEnvironmentSwitch.updateSelectedEnvironment(Environment(menuItem.itemId.environment(), menuItemSwitchView.isChecked))
                }
            }
            i++
        }
    }

    private fun Int.environment(): EnvironmentEnum {
        return when (this) {
            R.id.env_qa -> QA
            R.id.env_int -> INT
            R.id.env_preprod -> PREPROD
            R.id.env_prod -> PROD
            R.id.env_homologation->HOMOLOGATION
            R.id.env_postprod->POSTPROD
            else -> PROD
        }
    }
}
