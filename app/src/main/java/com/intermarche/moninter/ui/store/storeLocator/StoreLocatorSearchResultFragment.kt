package com.intermarche.moninter.ui.store.storeLocator

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Scaffold
import androidx.compose.material.rememberScaffoldState
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorSearchResultFragmentDirections.Companion.goToAddressSearch
import com.intermarche.moninter.ui.store.storeLocator.address.search.RoundSearchView
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import com.intermarche.moninter.ui.utils.navigateBackWithNavControllerOrCloseHostActivity
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class StoreLocatorSearchResultFragment : BaseFragment() {

    companion object {
        fun newInstance() = StoreLocatorSearchResultFragment()
    }

    @Inject
    lateinit var searchDelegateFactory: StoreSearchDelegateFactory
    private val searchDelegate: SearchStoreDelegate by activityViewModels<SearchStoreDelegateImpl> {
        searchDelegateFactory
    }

    @Inject
    lateinit var viewModelFactoryProvider: StoreLocatorSearchResultViewModelProvider

    private val viewModel: StoreLocatorSearchResultViewModel by viewModels {
        viewModelFactoryProvider.create(searchDelegate)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        injector.appComponent().inject(this)
        return inflater.inflate(R.layout.fragment_store_locator_search_result, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ComposeView>(R.id.compose_content)?.apply {
            setContent {
                MonInterTheme {
                    val scaffoldState = rememberScaffoldState()
                    Scaffold(
                        scaffoldState = scaffoldState,
                        topBar = {
                            TopAppBarBack(
                                title = "STORE LOCATOR ",
                                onBack = {
                                    navigateBackWithNavControllerOrCloseHostActivity()
                                }
                            )
                        },
                        modifier = Modifier.fillMaxSize()
                    ) {
                        val searchState = viewModel.currentUserSearch().collectAsState()
                        RoundSearchView(onClick = {
                            findNavController().navigate(goToAddressSearch())
                        }, content = {
                            val textParameters = when (val query = searchState.value) {
                                StoreLocatorSearch.None -> stringResource(
                                    id = R.string.store_locator_search_address_hint
                                ) to ItmColors.grey500
                                is StoreLocatorSearch.Search ->
                                    query.address to ItmColors.grey900
                            }
                            TextContentMR(
                                label = textParameters.first,
                                color = textParameters.second,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 24.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        })
                    }
                }
            }
        }
    }
}
