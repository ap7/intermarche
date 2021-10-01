package com.intermarche.moninter.ui.shared.views.product.filter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Text
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.intermarche.moninter.R
import com.intermarche.moninter.core.product.ProductListResultBase
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.productList.BaseViewModelProductList

class FiltersFragment(private val parentViewModel: BaseParentFiltersViewModel<ProductListResultBase>): DialogFragment() {

    companion object {
        const val FRAGMENT_TAG = "filters"
        fun show(parentViewModel: BaseParentFiltersViewModel<ProductListResultBase>, fragmentManager: FragmentManager) {
            val fragment = FiltersFragment(parentViewModel)
            fragment.show(fragmentManager, FRAGMENT_TAG)
        }
    }

    private val viewModel by viewModels<FiltersViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.AppTheme)
    }

    @ExperimentalMaterialApi
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return ComposeView(requireContext()).apply {
            setContent {
                FiltersScreen(viewModel)
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.singleEvent.observe(this) {
            when(it) {
                FiltersViewModel.SingleEvent.Close -> dismiss()
            }
        }
        viewModel.submitAction(FiltersViewModel.Action.Init(parentViewModel))
    }
}
