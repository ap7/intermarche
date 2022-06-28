package com.intermarche.moninter.ui.store.storeLocator.address.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.store.storeLocator.LocationPermissionDelegate
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegate
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegateImpl
import com.intermarche.moninter.ui.store.storeLocator.StoreSearchDelegateFactory
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import com.intermarche.moninter.ui.utils.navigateBackWithNavControllerOrCloseHostActivity
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class StoreLocatorSearchAddressFragment : BaseFragment() {

    companion object {
        fun newInstance() = StoreLocatorSearchAddressFragment()
    }

    private val args by navArgs<StoreLocatorSearchAddressFragmentArgs>()

    @Inject
    lateinit var searchDelegateFactory: StoreSearchDelegateFactory
    private val searchDelegate: SearchStoreDelegate by activityViewModels<SearchStoreDelegateImpl> {
        searchDelegateFactory
    }

    @Inject
    lateinit var viewModelFactoryProvider: StoreLocatorAddressSearchViewModelFactoryProvider
    private lateinit var locationPermissionDelegate: LocationPermissionDelegate

    private val viewModel: StoreLocatorAddressSearchViewModel by viewModels {
        viewModelFactoryProvider.create(searchDelegate)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locationPermissionDelegate = LocationPermissionDelegate(
            hostActivity = requireActivity() as AppCompatActivity,
            registry = requireActivity().activityResultRegistry,
            onPermissionAlreadyGranted = {
                saveQueryAndGoToSearchResult(StoreLocatorQuery.AroundMe)
            }
        ).also {
            lifecycle.addObserver(it)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        injector.appComponent().inject(this)
        return inflater.inflate(R.layout.fragment_store_locator_search_address, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<ComposeView>(R.id.compose_content)?.apply {
            setContent {
                MonInterTheme {
                    Column(
                        modifier = Modifier
                            .background(ItmColors.blueGrey)
                            .fillMaxSize()
                    ) {
                        val uiState = viewModel.addressSearchState.collectAsState()
                        StoreLocatorSearchAddressScreenCompose(
                            uiState = uiState.value,
                            onSearchTextChanged = { viewModel.updateSearchAddress(it) },
                            onNavigateBack = {
                                navigateBackWithNavControllerOrCloseHostActivity()
                            },
                            onQuerySelected = {
                                searchDelegate.resetFilters()
                                when (it) {
                                    StoreLocatorQuery.AroundMe -> {
                                        locationPermissionDelegate.checkLocationPermission()
                                    }

                                    is StoreLocatorQuery.TextAddress -> {
                                        saveQueryAndGoToSearchResult(it)
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    private fun saveQueryAndGoToSearchResult(query: StoreLocatorQuery) {
        viewModel.enqueueUserSearchQuery(query)
        val directions = if (args.goToMap) {
            StoreLocatorSearchAddressFragmentDirections
                .goToSearchMapResult(args.storeType)
        } else {
            StoreLocatorSearchAddressFragmentDirections
                .goToSearchResult(args.storeType)
        }
        findNavController().navigate(directions)
    }
}
