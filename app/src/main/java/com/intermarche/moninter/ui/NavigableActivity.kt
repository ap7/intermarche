package com.intermarche.moninter.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesActivity
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.findById
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject

const val CUSTOM_CONTEXT = "custom_context_key"

abstract class NavigableActivity(
    private val layoutId: Int,
    protected var type: Type,
    private var isRootActivity: Boolean = false,
    private val useNavigableCoordinatorLayout: Boolean = true
) : BaseActivity(R.layout.navigable_activity),
    OnTabSelectedListener {

    private val bottomNavigationTab by bindView<TabLayout>(R.id.nav_bar_navigation_tab)
    protected val contentView by bindView<CoordinatorLayout>(R.id.navigable_coordinator_layout)
    protected val drawerLayout by bindView<DrawerLayout>(R.id.navigable_drawer_layout)
    protected val navigationDrawerContentView by unsafeLazy {
        drawerLayout.findById<FrameLayout>(R.id.navigation_drawer_content)
    }

    @Inject
    lateinit var notificationRepository: NotificationRepository
    val notifDisposable = CompositeDisposable()
    var blockAutoRedirection: Boolean = true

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
            findTabByType(Type.LOYALTY)?.let {
                bottomNavigationTab.removeTab(it)
            }
        }
        initBottomBar()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        initBottomBar()
    }

    private fun addBottomTabs() {
        bottomNavigationTab.apply {
            BottomNavBarHelper.tabList.forEach { currentType ->
                val newTab = newTab()
                newTab.tag = currentType
                newTab.customView = ComposeView(context).also {
                    it.setContent {
                        BottomBarTab(isSelected = newTab.isSelected, type = currentType)
                    }
                }
                addTab(newTab)
            }
        }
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
        val accountTab = findTabByType(Type.ACCOUNT)
        accountTab?.let { tab ->
            availableNotifications.firstOrNull { it.isUnread }?.let {
                tab.orCreateBadge
            } ?: kotlin.run {
                tab.removeBadge()
            }
        }
    }

    private fun findTabByType(type: Type): Tab? {
        for (index in 0 until bottomNavigationTab.tabCount) {
            val tab = bottomNavigationTab.getTabAt(index)
            if (tab?.tag == type) return tab
        }
        return null
    }

    override fun onPause() {
        notifDisposable.clear()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        checkAvailableNotifications()
        notificationStatus()
        findTabByType(type)?.select()
    }

    override fun onTabSelected(tab: Tab) {
        val typeTag = tab.tag
        if (typeTag == Type.SHELVES) {
            if (Type.SHELVES == type) tagManager.sendCancelDisplayProductsByCategory()
        }
        if (!blockAutoRedirection || typeTag != type) {
            goToTab(tab)
        } else {
            blockAutoRedirection = false
        }
    }

    override fun onTabReselected(tab: Tab) {
        // Nothing to do
    }

    override fun onTabUnselected(tab: Tab) {
        // Nothing to do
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

    private fun initBottomBar() {
        if (bottomNavigationTab.tabCount == 0) {
            addBottomTabs()
        }
        handleCustomContext(intent)
        bottomNavigationTab.apply {
            addOnTabSelectedListener(this@NavigableActivity)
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
        sendNavigationTag(tab)
        tab.tag?.let {
            if (it is Type) it.actionSelection.invoke(this)
        }
    }

    fun updateType(newType: Type) {
        type = newType
    }

    private fun sendNavigationTag(tab: Tab) {
        (tab.tag as? Type)?.let {
            tagManager.tagNavigationTab(it)
        }
    }

    @Keep
    enum class Type(
        @StringRes val title: Int,
        @DrawableRes val drawable: Int,
        val actionSelection: (Activity) -> Unit,
        val enabled: Boolean = true,
        val tagName: String
    ) {
        HOME(
            title = R.string.nav_bar_home_page,
            drawable = R.drawable.ic_magasin,
            actionSelection = {
                it.goTo(HomeActivity.createIntent(it))
            },
            tagName = "accueil"
        ),
        SHELVES(
            title = R.string.nav_bar_shelves,
            drawable = R.drawable.ic_rayons,
            {
                it.goTo(
                    com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity.createIntent(
                        it
                    )
                )
            },
            tagName = "rayons"
        ),
        PROMO(
            title = R.string.nav_bar_promo,
            drawable = R.drawable.ic_promos,
            actionSelection = {
                it.goTo(
                    com.intermarche.moninter.ui.store.shop.view.ShopActivity.createIntent(
                        it,
                        shopId = com.intermarche.moninter.domain.product.category.PROMO_SHOP_ID,
                        contextType = PROMO,
                        displayHome = true
                    )
                )
            },
            tagName = "promotions"
        ),
        QUICK_SHOPPING(
            title = R.string.nav_bar_quick_shopping,
            drawable = R.drawable.ic_courses_minute,
            { source ->
                source.goTo(
                    com.intermarche.moninter.ui.favourite.FavouriteActivity.createIntent(
                        source
                    )
                )
            },
            tagName = "courses minute"
        ),
        LOYALTY(
            enabled = !FeatureFlippingConfig.isRubricageCompteEnabled(),
            title = R.string.nav_bar_loyalty,
            drawable = R.drawable.ic_loyalty,
            actionSelection = { source ->
                source.goTo(
                    AccountAdvantagesActivity.createIntent(
                        source
                    )
                )
            },
            tagName = "Fidelite"
        ),
        ACCOUNT(
            title = R.string.nav_bar_account,
            drawable = R.drawable.ic_compte_client,
            actionSelection = { source ->
                source.goTo(
                    com.intermarche.moninter.ui.account.management.AccountActivity.createIntent(
                        source
                    )
                )
            },
            tagName = "compte"
        );

        companion object {
            fun parse(name: String, fallbackValue: Type = SHELVES): Type =
                kotlin.runCatching {
                    valueOf(name)
                }.getOrNull() ?: fallbackValue
        }
    }
}

object BottomNavBarHelper {
    val isRubricageCompteEnabled by lazy { FeatureFlippingConfig.isRubricageCompteEnabled() }

    val tabList: List<Type> by lazy {
        Type.values().sortedBy { it.ordinal }.filter { it.enabled }
    }
}

@Composable
fun BottomBarTab(isSelected: Boolean, type: Type) {
    MonInterTheme {
        Column(
            Modifier
                .fillMaxSize()
        ) {
            if (isSelected) {
                Divider(
                    thickness = 2.dp,
                    color = ItmColors.primary,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Column(
                Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    painter = painterResource(type.drawable),
                    contentDescription = "",
                    modifier = Modifier.size(24.dp),
                    tint = if (isSelected) ItmColors.primary else {
                        ItmColors.grey400
                    }
                )
                Text(
                    text = stringResource(id = type.title),
                    fontSize = 10.sp,
                    fontFamily = intermarcheFont,
                    color = if (isSelected) ItmColors.primary else ItmColors.grey400,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
