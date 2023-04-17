package com.intermarche.moninter.ui

import android.os.Bundle
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import javax.inject.Inject

abstract class BaseShoppingCartToolbarFragment : BaseFragment() {
    @Inject
    lateinit var shoppingCartToolbarViewModelFactory: ShoppingCartToolbarViewModelFactory
    protected val shoppingCartToolbarViewModel by viewModels<ShoppingCartToolbarViewModel> {
        shoppingCartToolbarViewModelFactory
    }
    abstract val isToolbarExpanded: Boolean

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        this.lifecycle.addObserver(shoppingCartToolbarViewModel)
        shoppingCartToolbarViewModel.searchClicked.observe(viewLifecycleOwner) { searchType ->
            activity?.handleSearchType(searchType)
        }
        shoppingCartToolbarViewModel.setUpSearchToolbar(isExpanded = isToolbarExpanded)
        view.findViewById<ComposeView>(R.id.toolbar_compose_content)?.apply {
            setContent {
                MonInterTheme {
                    UpdateToolbarContent(shoppingCartToolbarViewModel)
                }
            }
        }
    }
}
