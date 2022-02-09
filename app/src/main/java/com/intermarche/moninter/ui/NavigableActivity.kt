package com.intermarche.moninter.ui

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.notification.NotificationRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.NavigableActivity.Type
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.findById
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.tint
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject

const val CUSTOM_CONTEXT = "custom_context_key"

abstract class NavigableActivity(
    private val layoutId: Int,
    protected var type: Type,
    private var isRootActivity: Boolean = false,
    private val useNavigableCoordinatorLayout: Boolean = true,
    remoteConfigFetchEnabled: Boolean = false,
) : BaseActivity(R.layout.navigable_activity, remoteConfigFetchEnabled = remoteConfigFetchEnabled),
    OnTabSelectedListener {

    companion object {
        private const val LOYALTY_POSITION = 3
    }

    private val bottomNavigationTab by bindView<TabLayout>(R.id.nav_bar_navigation_tab)
    protected val contentView by bindView<CoordinatorLayout>(R.id.navigable_coordinator_layout)
    protected val drawerLayout by bindView<DrawerLayout>(R.id.navigable_drawer_layout)
    protected val navigationDrawerContentView by unsafeLazy {
        drawerLayout.findById<FrameLayout>(R.id.navigation_drawer_content)
    }

    @Inject
    lateinit var notificationRepository: NotificationRepository
    val notifDisposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        if (layoutId > 0) {
            if (useNavigableCoordinatorLayout) {
                inflate(
                    R.layout.navigable_coordinator_layout,
                    findViewById(R.id.nav_bar_view_container),
                    true
                )
                inflate(layoutId, findViewById(R.id.navigable_coordinator_layout), true)
            } else {
                inflate(layoutId, findViewById(R.id.nav_bar_view_container), true)
            }
        }
        findViewById<DrawerLayout>(R.id.navigable_drawer_layout)
            .setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        initToolbar()
        if (BottomNavBarHelper.isRubricageCompteEnabled) {
            bottomNavigationTab.removeTabAt(LOYALTY_POSITION)
        }
        initBottomBar()
    }

    private fun notificationStatus() {
        notifDisposable += notificationRepository.fetchNotifications()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                checkAvailableNotifications()
            }, {
                checkAvailableNotifications()
            })
    }

    private fun checkAvailableNotifications() {
        val availableNotifications = notificationRepository.getAvailableNotifications()
        bottomNavigationTab.getTabAt(bottomNavigationTab.tabCount - 1)?.let { tab ->

            availableNotifications.firstOrNull { it.isUnread }?.let {
                tab.setIcon(R.drawable.ic_account_notification)
            } ?: if (tab.isSelected) {
                tab.setIcon(R.drawable.ic_account)
                tab.decorateWithSelectedDrawable()
            } else {
                tab.setIcon(R.drawable.ic_account)
                tab.decorateWithUnselectedDrawable()
            }
        }
    }

    override fun onPause() {
        notifDisposable.clear()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        checkAvailableNotifications()
        notificationStatus()
        bottomNavigationTab.selectTabView(type)
    }

    override fun onTabSelected(tab: Tab) {
        sendNavigationTag(tab.position)
        if (BottomNavBarHelper.resolveIndexForType(type) != tab.position) {
            if (Type.SHELVES == type) tagManager.sendCancelDisplayProductsByCategory()
            goToTab(tab)
        }
    }

    override fun onTabReselected(tab: Tab) {
        sendNavigationTag(tab.position)
    }

    override fun onTabUnselected(tab: Tab) {
        tab.decorateWithUnselectedDrawable()
    }

    override fun onBackPressed() {
        if (!dismissUsabileFragmentsIfNeeded()) {
            if (isRootActivity) {
                NavigationBehaviour.onBackPressed(this)
            } else {
                super.onBackPressed()
            }
        }
    }

    fun initBottomBar() {
        handleCustomContext(intent)
        bottomNavigationTab.apply {
            addOnTabSelectedListener(this@NavigableActivity)
        }
        BottomNavBarHelper.resolveIndexForType(type).takeUnless { it < 0 }?.let {
            bottomNavigationTab.getTabAt(it)?.decorateWithSelectedDrawable()
        }
    }

    fun handleCustomContext(intent: Intent) {
        if (intent.extras?.containsKey(CUSTOM_CONTEXT) == true) {
            (intent.extras?.getSerializable(CUSTOM_CONTEXT) as? Type)?.let {
                isRootActivity = false
                displayUpAsBack(true)
                type = it
            }
        }
    }

    fun resetAsRoot(newType: Type) {
        isRootActivity = true
        displayUpAsBack(false)
        type = newType
    }

    private fun goToTab(tab: Tab) {
        NavigationBehaviour.changeTab(this, tab.position)
        tab.decorateWithSelectedDrawable()
    }

    private fun Tab.decorateWithSelectedDrawable() = updateView(R.color.red500)

    private fun TabLayout.selectTabView(currentType: Type) {
        BottomNavBarHelper.tabList.forEachIndexed { index, type ->
            getTabAt(index)?.apply {
                if (currentType == type) {
                    select()
                    decorateWithSelectedDrawable()
                } else {
                    decorateWithUnselectedDrawable()
                }
            }
        }
    }

    private fun Tab.decorateWithUnselectedDrawable() = updateView(R.color.grey400)

    private fun Tab.updateView(colorResId: Int) {
        val color = getColorCompat(colorResId)
        icon?.tint(color)
    }

    fun updateType(newType: Type) {
        type = newType
    }

    private fun sendNavigationTag(position: Int) =
        BottomNavBarHelper.resolveTypeForPosition(position)?.let {
            when (it) {
                Type.STORE -> tagManager.sendStoreBottomBarNavigationTag()
                Type.SHELVES -> tagManager.sendShelvesBottomBarNavigationTag()
                Type.FAVOURITES -> tagManager.sendFavouritesBottomBarNavigationTag()
                Type.LOYALTY -> tagManager.sendLoyaltyBottomBarNavigationTag()
                Type.ACCOUNT -> tagManager.sendAccountBottomBarNavigationTag()
            }
        }

    enum class Type { STORE, SHELVES, FAVOURITES, LOYALTY, ACCOUNT }
}

object BottomNavBarHelper {

    val isRubricageCompteEnabled by lazy { FeatureFlippingConfig.isRubricageCompteEnabled() }
    val tabList: List<Type> by lazy {
        if (isRubricageCompteEnabled) {
            listOf(Type.STORE, Type.SHELVES, Type.FAVOURITES, Type.ACCOUNT)
        } else {
            listOf(Type.STORE, Type.SHELVES, Type.FAVOURITES, Type.LOYALTY, Type.ACCOUNT)
        }
    }

    fun resolveTypeForPosition(position: Int): Type? = tabList.getOrNull(position)
    fun resolveIndexForType(type: Type): Int = tabList.indexOf(type)
}
