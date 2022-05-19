package com.intermarche.moninter.ui

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import androidx.lifecycle.Observer
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.SearchType.NOT_AVAILABLE
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.SearchType.TEXT_AND_SCAN
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

abstract class BaseShoppingCartToolbarActivity(layoutId: Int) : BaseActivity(layoutId) {
    @Inject
    lateinit var shoppingCartToolbarViewModelFactory: ShoppingCartToolbarViewModelFactory
    private val shoppingCartToolbarViewModel by viewModels<ShoppingCartToolbarViewModel> {
        shoppingCartToolbarViewModelFactory
    }
    abstract val bindings: ViewDataBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        this.lifecycle.addObserver(shoppingCartToolbarViewModel)
        shoppingCartToolbarViewModel.searchClicked.observe(
            this,
            Observer { searchType ->
                searchType?.let {
                    when (it) {
                        SCAN_ONLY -> goToScanActivity()
                        TEXT_AND_SCAN -> goTo(SearchActivity.createIntent(this))
                        NOT_AVAILABLE -> {
                        }
                    }
                }
            }
        )
        bindings.setVariable(BR.shoppingCartToolbarViewModel, shoppingCartToolbarViewModel)
    }
}

abstract class NavigableShoppingCartToolbarActivity(
    layoutId: Int,
    type: Type,
    isRootActivity: Boolean = false,
    useNavigableCoordinatorLayout: Boolean = true,
    remoteConfigFetchEnabled: Boolean = false
) : NavigableActivity(
    layoutId,
    type,
    isRootActivity,
    useNavigableCoordinatorLayout,
    remoteConfigFetchEnabled
) {

    @Inject
    lateinit var shoppingCartToolbarViewModelFactory: ShoppingCartToolbarViewModelFactory
    private val shoppingCartToolbarViewModel by viewModels<ShoppingCartToolbarViewModel> {
        shoppingCartToolbarViewModelFactory
    }
    abstract val bindings: ViewDataBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        this.lifecycle.addObserver(shoppingCartToolbarViewModel)
        shoppingCartToolbarViewModel.searchClicked.observe(
            this,
            { searchType ->
                handleSearchType(searchType)
            }
        )
        bindings.setVariable(BR.shoppingCartToolbarViewModel, shoppingCartToolbarViewModel)
    }
}

fun Activity.handleSearchType(searchType: SearchType?) {
    searchType?.let {
        when (it) {
            SCAN_ONLY -> goToScanActivity()
            TEXT_AND_SCAN -> goTo(SearchActivity.createIntent(this))
            NOT_AVAILABLE -> {
            }
        }
    }
}
