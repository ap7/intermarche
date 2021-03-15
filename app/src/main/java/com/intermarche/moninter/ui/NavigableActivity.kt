package com.intermarche.moninter.ui

import android.os.Bundle
import android.widget.FrameLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.google.android.material.tabs.TabLayout.Tab
import com.intermarche.moninter.R
import com.intermarche.moninter.data.advertisement.AdClickAction
import com.intermarche.moninter.data.advertisement.Banner
import com.intermarche.moninter.data.advertisement.OnAdClickListener
import com.intermarche.moninter.domain.notification.NotificationRepository
import com.intermarche.moninter.domain.onboarding.Highlights
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.store.shop.view.ShopActivity
import com.intermarche.moninter.ui.widget.HighlightFeatureView
import com.intermarche.moninter.ui.widget.HighlightFeatureListener
import com.intermarche.moninter.utils.*
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject


abstract class NavigableActivity(private val layoutId: Int,
                                 protected var type: Type,
                                 private val isRootActivity: Boolean = false,
                                 private val useNavigableCoordinatorLayout: Boolean = true,
                                 remoteConfigFetchEnabled:Boolean=false ) : BaseActivity(R.layout.navigable_activity,remoteConfigFetchEnabled= remoteConfigFetchEnabled), OnTabSelectedListener {

    val highlightBottomBar by bindView<HighlightFeatureView>(R.id.highLightNewFeature)
    private val bottomNavigationTab by bindView<TabLayout>(R.id.nav_bar_navigation_tab)
    protected val contentView by bindView<CoordinatorLayout>(R.id.navigable_coordinator_layout)
    protected val drawerLayout by bindView<DrawerLayout>(R.id.navigable_drawer_layout)
    protected val navigationDrawerContentView by unsafeLazy { drawerLayout.findById<FrameLayout>(R.id.navigation_drawer_content) }
    @Inject lateinit var notificationRepository: NotificationRepository
    val notifDisposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        if (layoutId > 0) {
            if (useNavigableCoordinatorLayout) {
                inflate(R.layout.navigable_coordinator_layout, findViewById(R.id.nav_bar_view_container), true)
                inflate(layoutId, findViewById(R.id.navigable_coordinator_layout), true)
            } else {
                inflate(layoutId, findViewById(R.id.nav_bar_view_container), true)
            }
        }
        findViewById<DrawerLayout>(R.id.navigable_drawer_layout)
                .setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        initToolbar()
        initBottomBar()
        highlightBottomBar.updateListener(object : HighlightFeatureListener {
            override fun onHighlightClicked() {
                highlightUtils.hasSeenHighlight(Highlights.HIGHLIGHT_FEATURE_BOTTOM_BAR)
            }
        })
    }

    private fun notificationStatus() {
        if (FeatureFlippingConfig.isNotificationCenterEnabled()) {
            notifDisposable += notificationRepository.fetchNotifications().subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread()).subscribe({
                                                                                                                                                               checkAvailableNotificaitons()
                                                                                                                                                           }, {
                                                                                                                                                               checkAvailableNotificaitons()
                                                                                                                                                           })
        }
    }

    private fun checkAvailableNotificaitons() {
        val availableNotifications = notificationRepository.getAvailableNotifications()
        bottomNavigationTab.getTabAt(bottomNavigationTab.tabCount - 1)?.let {tab ->

            availableNotifications.firstOrNull{it.isUnread}?.let {
                tab.setIcon(R.drawable.ic_account_notification)
            } ?:
            if (tab.isSelected) {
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
        checkAvailableNotificaitons()
        notificationStatus()
        bottomNavigationTab.selectTabView(type)
        highlightUtils.displayFeatureHighlightIfAvailable(highlightBottomBar, Highlights.HIGHLIGHT_FEATURE_BOTTOM_BAR, true)
    }

    override fun onTabSelected(tab: Tab) {
        sendNavigationTag(tab.position)
        if (type.index != tab.position) {
            if (type.index == Type.SHELVES.index) tagManager.sendCancelDisplayProductsByCategory()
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
        if (!dismissUsabileFragmentsIfNeeded()){
            if (isRootActivity) {
                NavigationBehaviour.onBackPressed(this)
            } else {
                super.onBackPressed()
            }
        }
    }


    fun initBottomBar() {
        bottomNavigationTab.apply {
            addOnTabSelectedListener(this@NavigableActivity)
        }
        bottomNavigationTab.getTabAt(type.index)?.decorateWithSelectedDrawable()
    }


    private fun goToTab(tab: Tab) {
        NavigationBehaviour.changeTab(this, tab.position)
        tab.decorateWithSelectedDrawable()
    }


    private fun Tab.decorateWithSelectedDrawable() = updateView(R.color.accent)

    private fun TabLayout.selectTabView(type: Type) {
        getTabAt(type.index)?.apply {
            select()
            decorateWithSelectedDrawable()
        }
        Type.values().forEach { if (it != type) getTabAt(it.index)?.decorateWithUnselectedDrawable() }
    }

    private fun Tab.decorateWithUnselectedDrawable() = updateView(R.color.text_light)

    private fun Tab.updateView(colorResId: Int) {
        val color = getColorCompat(colorResId)
        icon?.tint(color)
    }

    fun updateType(newType: Type) {
        type = newType
    }

    private fun sendNavigationTag(position: Int) = when (position) {
        Type.STORE.index -> tagManager.sendStoreBottomBarNavigationTag()
        Type.SHELVES.index -> tagManager.sendShelvesBottomBarNavigationTag()
        Type.FAVOURITES.index -> tagManager.sendFavouritesBottomBarNavigationTag()
        Type.LOYALTY.index -> tagManager.sendLoyaltyBottomBarNavigationTag()
        Type.ACCOUNT.index -> tagManager.sendAccountBottomBarNavigationTag()
        else -> Unit
    }

    enum class Type(val index: Int) {
        STORE(0), SHELVES(1), FAVOURITES(2), LOYALTY(3), ACCOUNT(4)
    }

    fun addLuckyCartClick(banner: Banner) {
        banner.setOnAdClickListener(object : OnAdClickListener {
            override fun onAdClicked(clickAction: AdClickAction) {
                when (clickAction.type) {
                    AdClickAction.TYPE_BOUTIQUES -> {
                        clickAction.ref?.let { ref ->
                            goTo(ShopActivity.createIntent(this@NavigableActivity, ref, clickAction.src))
                        }
                    }
                }
            }
        })
    }



}
