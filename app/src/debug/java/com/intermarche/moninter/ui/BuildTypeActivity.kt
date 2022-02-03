package com.intermarche.moninter.ui

import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.iterator
import androidx.drawerlayout.widget.DrawerLayout
import com.batch.android.Batch.Debug.startDebugActivity
import com.google.android.material.navigation.NavigationView
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.DebugGraphicCharterBinding
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.onboarding.OnboardingRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.i_annotation.Feature
import com.intermarche.moninter.tools.environmentswitch.Environment
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.HOMOLOGATION
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.INT
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.POSTPROD
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.PREPROD
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.PROD
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.QA
import com.intermarche.moninter.tools.environmentswitch.LocalEnvironmentSwitch
import com.intermarche.moninter.ui.grahiccharter.GraphicCharterViewModel
import com.intermarche.moninter.ui.pdmGenerator.PDMGeneratorActivity
import com.intermarche.moninter.ui.product.productcell.PresentAlternativeHistoryCellProduct
import com.intermarche.moninter.ui.product.productcell.PresentCartCellProduct
import com.intermarche.moninter.ui.product.productcell.PresentCumbersomeCellProduct
import com.intermarche.moninter.ui.shared.composable.DesignSystem
import com.intermarche.moninter.ui.shared.composable.ItmColors
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.PresentDialogs
import com.intermarche.moninter.ui.shared.composable.PresentEmptyStates
import com.intermarche.moninter.ui.shared.composable.PresentMoreMenu
import com.intermarche.moninter.ui.shared.composable.PreviewNewFeatureCompose
import com.intermarche.moninter.ui.shared.composable.SecondaryButton
import com.intermarche.moninter.ui.shared.composable.TopAppBarBack
import com.intermarche.moninter.ui.tagdebug.TagDebugActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

const val FF_DEBUG_STARTING_POSITION = 200

abstract class BuildTypeActivity : AppCompatActivity() {

    @Inject
    lateinit var onboardingRepository: OnboardingRepository

    @Inject
    lateinit var profile: UserProfile

    var appFeatures: List<Feature> = emptyList()

    override fun setContentView(view: View?) {
        injector.appComponent().inject(this)
        super.setContentView(initializeDebugDrawer(view))
    }

    override fun setContentView(view: View?, params: ViewGroup.LayoutParams?) {
        super.setContentView(initializeDebugDrawer(view), params)
    }

    override fun setContentView(layoutResID: Int) {
        super.setContentView(initializeDebugDrawer(inflate(layoutResID)))
    }

    private fun initializeDebugDrawer(nestedView: View?): View {
        appFeatures = FeatureFlippingLocal.appFeatures
        val debugContainerView = inflate(R.layout.debug_drawer_layout, null, false)
        val debugContentView = debugContainerView.findViewById<FrameLayout>(R.id.debug_content_view)
        nestedView?.let {
            debugContentView.addView(
                it,
                ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
            )
        }
        initializeFeatureToggleSection(debugContainerView)
        return debugContainerView
    }

    private fun initializeFeatureToggleSection(debugContainerView: View) {
        var i = 0
        val debugNavigationView =
            debugContainerView.findViewById<NavigationView>(R.id.debug_drawer_navigation)
        populateFeatureFlippingSubMenu(debugContainerView)
        val resetAllButton = debugNavigationView.menu.findItem(R.id.reset_all_features_button)
        resetAllButton.apply {
            setOnMenuItemClickListener {
                appFeatures = FeatureFlippingLocal.appFeatures
                FeatureFlippingLocal.resetFeatureFlippingSharedPref()
                debugNavigationView.menu.removeGroup(R.id.features_flipping_group)
                initializeFeatureToggleSection(debugContainerView)
                true
            }
            this.isVisible = BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")
        }
        val resetHighlightButton = debugNavigationView.menu.findItem(R.id.reset_highlight)
        resetHighlightButton.apply {
            setOnMenuItemClickListener {
                onboardingRepository.reset()
                true
            }
            this.isVisible = BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")
        }

        val resetInstallOnboardingButton =
            debugNavigationView.menu.findItem(R.id.reset_install_onboarding)
        resetInstallOnboardingButton.apply {
            setOnMenuItemClickListener {
                profile.shouldShowOnboarding(true)
                true
            }
            this.isVisible = BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")
        }

        val resetUpdateOnboardingButton =
            debugNavigationView.menu.findItem(R.id.reset_update_onboarding)
        resetUpdateOnboardingButton.apply {
            setOnMenuItemClickListener {
                profile.deleteOnboardingUpdateData()
                true
            }
            this.isVisible = BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")
        }

        val resetLocalUserChoicesButton =
            debugNavigationView.menu.findItem(R.id.reset_local_user_choices)
        resetLocalUserChoicesButton.apply {
            setOnMenuItemClickListener {
                profile.resetUserChoices()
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

        val pdmGeneratorButton = debugNavigationView.menu.findItem(R.id.pdm_generator)
        pdmGeneratorButton.apply {
            setOnMenuItemClickListener {
                goTo(intentFor<PDMGeneratorActivity>())
                true
            }
        }

        val designSystemButton = debugNavigationView.menu.findItem(R.id.design_system)
        designSystemButton.apply {
            setOnMenuItemClickListener {
                showDesignSystem(findViewById<FrameLayout>(R.id.debug_content_view))
                findViewById<DrawerLayout>(R.id.home_drawer_layout).closeDrawers()
                true
            }
        }
        while (i < debugNavigationView.menu.size()) {
            val menuItem = debugNavigationView.menu.getItem(i)
            if (menuItem.groupId == R.id.env_group) {
                // Add a toggle button to each environment menu item
                val menuItemSwitchView = Switch(this)
                menuItemSwitchView.setOnClickListener { _ ->
                    updateEnvironment(
                        debugNavigationView.menu,
                        menuItem
                    )
                }
                menuItem.actionView = menuItemSwitchView

                // Display selected environment
                menuItemSwitchView.isChecked =
                    LocalEnvironmentSwitch.selectedEnvironment() == menuItem.itemId.environment()
            } else if (menuItem.order == FF_DEBUG_STARTING_POSITION) {
                val editSearch = EditText(this)
                if (BuildConfig.BUILD_TYPE in arrayOf("rc", "ct")) {
                    menuItem?.isVisible = false
                } else {
                    editSearch.width = 300
                    editSearch.setSingleLine()
                    editSearch.setOnEditorActionListener { view, actionId, _ ->
                        if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                            debugNavigationView.menu.iterator().forEach {
                                if (view.text.toString().isNotEmpty()) {
                                    if (it.groupId == R.id.features_flipping_group &&
                                        it.order != FF_DEBUG_STARTING_POSITION
                                    ) {
                                        it.isVisible =
                                            it.title.contains(view.text.toString(), true)
                                    }
                                } else {
                                    if (it.groupId == R.id.features_flipping_group &&
                                        it.order != FF_DEBUG_STARTING_POSITION
                                    ) {
                                        it.isVisible = true
                                    }
                                }
                            }
                            view.hideKeyboard()
                            true
                        } else {
                            false
                        }
                    }
                    editSearch.imeOptions = EditorInfo.IME_ACTION_SEARCH
                    menuItem.actionView = editSearch
                }
            } else if (menuItem.groupId == R.id.features_flipping_group) {
                val menuItemSwitchView = Switch(this)
                if (BuildConfig.BUILD_TYPE in arrayOf("rc", "ct")) {
                    menuItem?.isVisible = false
                } else {
                    menuItemSwitchView.setOnClickListener { _ -> toggleFeature(menuItem) }
                    menuItem.actionView = menuItemSwitchView

                    // Display toggled features as checked in the menu
                }
                val currentFeature =
                    appFeatures.firstOrNull { it.name == menuItem.title.toString() }
                currentFeature?.let {
                    menuItemSwitchView.isChecked = FeatureFlippingLocal.isFeatureActivated(it.id)
                }
            }
            i++
        }
    }

    private fun populateFeatureFlippingSubMenu(debugContainerView: View) {
        val groupId = R.id.features_flipping_group
        val debugNavigationView =
            debugContainerView.findViewById<NavigationView>(R.id.debug_drawer_navigation)
        var i = FF_DEBUG_STARTING_POSITION
        debugNavigationView.menu.add(groupId, Menu.NONE, i++, "Recherche")
        appFeatures.map {
            debugNavigationView.menu.add(groupId, Menu.NONE, i++, it.name)
        }
    }

    private fun toggleFeature(menuItem: MenuItem) {
        val menuItemSwitchView: Switch = menuItem.actionView as Switch
        val clickedFeature = appFeatures.firstOrNull { it.name == menuItem.title.toString() }
        clickedFeature?.let {
            FeatureFlippingLocal.updateFeature(it.id, menuItemSwitchView.isChecked)
        }
    }

    private fun updateEnvironment(menu: Menu, menuItem: MenuItem) {
        var i = 0
        while (i < menu.size()) {
            if (menu.getItem(i).groupId == R.id.env_group) {
                val menuItemSwitchView: Switch = menu.getItem(i).actionView as Switch
                menuItemSwitchView.isChecked = menu.getItem(i) == menuItem

                if (menu.getItem(i) == menuItem) {
                    LocalEnvironmentSwitch.updateSelectedEnvironment(
                        Environment(
                            menuItem.itemId.environment(),
                            menuItemSwitchView.isChecked
                        )
                    )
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
            R.id.env_homologation -> HOMOLOGATION
            R.id.env_postprod -> POSTPROD
            else -> PROD
        }
    }

    private fun showDesignSystem(parentView: ViewGroup): View {
        val view = ComposeView(this)

        view.setContent { MainDesignSystemView(view = view) }

        parentView.addView(view)
        return view
    }

    @Composable
    private fun MainDesignSystemView(view: ComposeView) {
        MonInterTheme {
            Column(
                modifier = Modifier
                    .background(ItmColors.white)
                    .verticalScroll(rememberScrollState())
            ) {
                TopAppBarBack(
                    { (view.parent as ViewGroup).removeView(view) },
                    stringResource(R.string.debug_designsystem_title)
                )

                SecondaryButton(
                    R.string.debug_graphical_charter_title,
                    onClick = { showGraphicCharterView(view.parent as ViewGroup) },
                    modifier = Modifier.padding(16.dp)
                )

                DesignSystem()

                Spacer(Modifier.height(16.dp))
                SecondaryDesignSystemView(
                    title = "Empty states",
                    view = view
                ) { PresentEmptyStates() }
                SecondaryDesignSystemView(
                    title = "Dialogs",
                    view = view
                ) { PresentDialogs() }

                SecondaryDesignSystemView(
                    title = "New feature",
                    view = view
                ) { PreviewNewFeatureCompose() }
                SecondaryDesignSystemView(title = "More menu", view = view) {
                    PresentMoreMenu()
                }
                SecondaryDesignSystemView(title = "Tuiles Produit “Panier“", view = view) {
                    PresentCartCellProduct()
                }
                SecondaryDesignSystemView(title = "Tuiles Produit “Alternative History“", view = view) {
                    PresentAlternativeHistoryCellProduct()
                }
                SecondaryDesignSystemView(title = "Tuiles Produit “Encombrants“", view = view) {
                    PresentCumbersomeCellProduct()
                }
            }
        }
    }

    @Composable
    private fun SecondaryDesignSystemView(
        title: String,
        view: ComposeView,
        content: @Composable () -> Unit
    ) {
        SecondaryButton(
            label = title,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            onClick = {
                view.setContent {
                    MonInterTheme {
                        Column(
                            modifier = Modifier
                                .background(ItmColors.white)
                                .verticalScroll(rememberScrollState())
                        ) {
                            TopAppBarBack(
                                { view.setContent { MainDesignSystemView(view) } },
                                title
                            )
                            content()
                        }
                    }
                }
            }
        )
    }

    private fun showGraphicCharterView(parentView: ViewGroup): View {
        val bindings = DebugGraphicCharterBinding.inflate(layoutInflater, parentView, false)
        bindings.model = GraphicCharterViewModel(resources)
        parentView.addView(bindings.root)
        bindings.root.findViewById<Toolbar>(R.id.toolbar).apply {
            setTitle(R.string.debug_graphical_charter_title)
            setNavigationIcon(R.drawable.ic_close)
            setNavigationOnClickListener {
                parentView.removeView(bindings.root)
            }
        }
        return bindings.root
    }
}
