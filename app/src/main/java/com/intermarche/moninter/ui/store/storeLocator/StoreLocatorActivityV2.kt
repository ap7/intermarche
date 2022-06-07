package com.intermarche.moninter.ui.store.storeLocator

import android.os.Bundle
import androidx.navigation.fragment.NavHostFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.utils.injector

class StoreLocatorActivityV2 : BaseActivity(R.layout.activity_store_locator_v2) {

    lateinit var storeType: StoreType

    private val navHostFragment: NavHostFragment by lazy {
        supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        storeType = StoreType.fromInt(
            intent.getIntExtra(
                StoreLocatorNavConstant.EXTRA_STORE_TYPE,
                StoreType.DRIVE.value
            )
        ) ?: StoreType.DRIVE
        navHostFragment.navController
            .setGraph(R.navigation.store_locator_nav_graph, intent.extras)
    }
}
