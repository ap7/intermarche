package com.intermarche.moninter.ui

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.cart.view.ShoppingCartActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.ShoppingCartTopAppBarContent
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.SearchType.TEXT_AND_SCAN
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

abstract class BaseShoppingCartToolbarActivity(layoutId: Int) : BaseActivity(layoutId) {
    @Inject
    lateinit var shoppingCartToolbarViewModelFactory: ShoppingCartToolbarViewModelFactory
    protected val shoppingCartToolbarViewModel by viewModels<ShoppingCartToolbarViewModel> {
        shoppingCartToolbarViewModelFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        this.lifecycle.addObserver(shoppingCartToolbarViewModel)
        shoppingCartToolbarViewModel.searchClicked.observe(this) { searchType ->
            handleSearchType(searchType)
        }
        shoppingCartToolbarViewModel.setUpSearchToolbar(isExpanded = false)
        findViewById<ComposeView>(R.id.toolbar_compose_content)?.apply {
            setContent {
                MonInterTheme {
                    UpdateToolbarContent(shoppingCartToolbarViewModel)
                }
            }
        }
    }
}

@Composable
fun UpdateToolbarContent(shoppingCartToolbarViewModel: ShoppingCartToolbarViewModel) {
    val searchState = shoppingCartToolbarViewModel.searchUiStateFlow.collectAsStateWithLifecycle()
    val cartUiState = shoppingCartToolbarViewModel.cartSummaryUiState.collectAsStateWithLifecycle()
    val localContext = LocalContext.current
    ShoppingCartTopAppBarContent(
        modifier = Modifier,
        cartSummaryUiState = cartUiState.value,
        searchState = searchState.value,
        onScanBarCodeRequest = { shoppingCartToolbarViewModel.onScanClicked() },
        onSearchRequest = { shoppingCartToolbarViewModel.onSearchClicked() },
        onCartClickListener = {
            localContext.startActivity(
                ShoppingCartActivity.createIntent(source = localContext)
            )
        }
    )
}

abstract class NavigableShoppingCartToolbarActivity(
    layoutId: Int,
    type: Type,
    isRootActivity: Boolean = false,
    useNavigableCoordinatorLayout: Boolean = true
) : NavigableActivity(
    layoutId,
    type,
    isRootActivity,
    useNavigableCoordinatorLayout
) {

    @Inject
    lateinit var shoppingCartToolbarViewModelFactory: ShoppingCartToolbarViewModelFactory
    protected val shoppingCartToolbarViewModel by viewModels<ShoppingCartToolbarViewModel> {
        shoppingCartToolbarViewModelFactory
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        this.lifecycle.addObserver(shoppingCartToolbarViewModel)
        shoppingCartToolbarViewModel.searchClicked.observe(this) { searchType ->
            handleSearchType(searchType)
        }
        shoppingCartToolbarViewModel.setUpSearchToolbar(isExpanded = isRootActivity)

        findViewById<ComposeView>(R.id.toolbar_compose_content)?.apply {
            setContent {
                MonInterTheme {
                    UpdateToolbarContent(shoppingCartToolbarViewModel)
                }
            }
        }
    }
}

fun Activity.handleSearchType(searchType: SearchType?) {
    searchType?.let {
        when (it) {
            SCAN_ONLY -> goToScanActivity()
            TEXT_AND_SCAN -> goTo(SearchActivity.createIntent(this))
        }
    }
}
