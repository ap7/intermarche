package com.intermarche.moninter.ui.store.storeLocator.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.store.details.StoreDetailActivity
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegate
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegateImpl
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivityV2
import com.intermarche.moninter.ui.store.storeLocator.StoreSearchDelegateFactory
import com.intermarche.moninter.ui.store.storeLocator.map.StoresMapFragmentDirections.Companion.goToAddressSearch
import com.intermarche.moninter.ui.store.storeLocator.map.StoresMapFragmentDirections.Companion.goToSearchResult
import com.intermarche.moninter.ui.store.storeLocator.storesList.ErrorType
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresResultUiActions
import com.intermarche.moninter.ui.utils.navigateBackWithNavControllerOrCloseHostActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class StoresMapFragment : BaseFragment() {

    private val args by navArgs<StoresMapFragmentArgs>()

    @Inject
    lateinit var searchDelegateFactory: StoreSearchDelegateFactory
    private val searchDelegate: SearchStoreDelegate by activityViewModels<SearchStoreDelegateImpl> {
        searchDelegateFactory
    }

    @Inject
    lateinit var viewModelFactoryProvider: StoreLocatorMapSearchResultViewModelProvider
    private val viewModel: StoreLocatorMapSearchResultViewModel by viewModels {
        viewModelFactoryProvider.create(searchDelegate)
    }

    private val storesListActionListener: (StoresResultUiActions) -> Unit = {
        val storeType = args.storeType
        when (it) {
            is StoresResultUiActions.OpenStoreDetails -> {
                goTo(
                    StoreDetailActivity.createIntent(
                        requireContext(),
                        it.store,
                        storeType
                    )
                )
            }
            is StoresResultUiActions.ChooseStore -> {
                (requireActivity() as StoreLocatorActivityV2).saveChosenStore(it.store, false)
            }
            is StoresResultUiActions.RetryCall -> {
                when (val error = it.errorType) {
                    is ErrorType.StoresSearchApiError -> searchDelegate.searchStores(
                        position = error.position,
                        zipCode = error.zipCode,
                        city = error.city
                    )
                    is ErrorType.ReverseAddressApiError -> searchDelegate.reverseAddress(
                        error.query
                    )
                    is ErrorType.StoresZonedSearchApiError -> searchDelegate.reverseAddress(
                        error.zonedSearch
                    )
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        injector.appComponent().inject(this)
        return ComposeView(requireContext()).apply {
            setContent {
                MonInterTheme {
                    StoresMapScreenCompose(
                        storeListSearchResultState = viewModel.storesMapUIState,
                        currentSearchState = viewModel.currentUserSearch(),
                        currentFiltersState = viewModel.currentFilters(),
                        userHasLocalStore = viewModel.userHasLocalStore(),
                        actions = storesListActionListener,
                        onBackPressed = { navigateBackWithNavControllerOrCloseHostActivity() },
                        onSearchPressed = {
                            findNavController()
                                .navigate(
                                    goToAddressSearch(
                                        storeType = args.storeType,
                                        goToMap = true
                                    )
                                )
                        },
                        onFilterSelected = {
                            viewModel.updateFilter(it)
                        },
                        onFabClicked = {
                            findNavController().navigate(
                                goToSearchResult(storeType = args.storeType)
                            )
                        },
                        onStorePinSelected = {
                            viewModel.selectStorePin(it)
                        },
                        onZoneSearchRequest = {
                            viewModel.enqueueUserSearchQuery(it)
                        }
                    )
                }
            }
        }
    }
}
