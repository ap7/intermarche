package com.intermarche.moninter.ui.store.storeLocator.address.search

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.BaseFragment
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.store.storeLocator.LocationPermissionDelegate
import com.intermarche.moninter.ui.store.storeLocator.LocationSettingDelegate
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegate
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegateImpl
import com.intermarche.moninter.ui.store.storeLocator.StoreSearchDelegateFactoryProvider
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorQuery
import com.intermarche.moninter.ui.utils.navigateBackWithNavControllerOrCloseHostActivity
import com.intermarche.moninter.utils.injector
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class StoreLocatorSearchAddressFragment : BaseFragment() {

    companion object {
        fun newInstance() = StoreLocatorSearchAddressFragment()
    }

    private val args by navArgs<StoreLocatorSearchAddressFragmentArgs>()

    @Inject
    lateinit var searchDelegateFactory: StoreSearchDelegateFactoryProvider

    private val searchDelegate: SearchStoreDelegate by activityViewModels<SearchStoreDelegateImpl> {
        searchDelegateFactory.create(args.isIncompleteAccountFlow)
    }

    @Inject
    lateinit var viewModelFactoryProvider: StoreLocatorAddressSearchViewModelFactoryProvider
    private lateinit var locationPermissionDelegate: LocationPermissionDelegate
    private lateinit var locationSettingDelegate: LocationSettingDelegate

    private val viewModel: StoreLocatorAddressSearchViewModel by viewModels {
        viewModelFactoryProvider.create(searchDelegate)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val baseActivity = requireActivity() as BaseActivity
        locationSettingDelegate = LocationSettingDelegate(this)
        locationPermissionDelegate = LocationPermissionDelegate(
            hostActivity = baseActivity,
            registry = requireActivity().activityResultRegistry,
            onPermissionAlreadyGranted = ::checkSettingsAndStartAroundMeSearch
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
                        if (searchDelegate.isSocialAccountCompletionFlow()) {
                            Box(
                                modifier = Modifier.fillMaxWidth()
                                    .background(ItmColors.white)
                            ) {
                                TextContentMR(
                                    labelString = stringResource(
                                        R.string.store_locator_search_account_incomplete_information
                                    ),
                                    modifier = Modifier.padding(
                                        top = 16.dp, bottom = 0.dp,
                                        start = 16.dp, end = 16.dp
                                    )
                                )
                            }
                        }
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
                                        tagManager.tagInteractionStoreLocatorSearchType(true)
                                        locationPermissionDelegate.checkLocationPermission()
                                    }

                                    is StoreLocatorQuery.TextAddress -> {
                                        tagManager.tagInteractionStoreLocatorSearchType(
                                            false
                                        )
                                        saveQueryAndGoToSearchResult(it)
                                    }
                                    is StoreLocatorQuery.ZonedSearch -> Unit
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    // we can not use new API contract with playservices errors dialog.
    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == LocationSettingDelegate.PLAY_ERROR_REQUEST_CODE) {
            // we need to restart all check process, after a possible  availability change
            // on play services.
            locationPermissionDelegate.checkLocationPermission()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        lifecycle.removeObserver(locationPermissionDelegate)
    }

    private fun checkSettingsAndStartAroundMeSearch() {
        locationSettingDelegate.checkApiAndSetting {
            saveQueryAndGoToSearchResult(StoreLocatorQuery.AroundMe)
        }
    }

    private fun saveQueryAndGoToSearchResult(query: StoreLocatorQuery) {
        viewModel.enqueueUserSearchQuery(query)
        val directions = if (args.goToMap) {
            StoreLocatorSearchAddressFragmentDirections
                .goToSearchMapResult(
                    storeType = args.storeType,
                    isIncompleteAccountFlow = args.isIncompleteAccountFlow
                )
        } else {
            StoreLocatorSearchAddressFragmentDirections
                .goToSearchResult(
                    storeType = args.storeType,
                    isIncompleteAccountFlow = args.isIncompleteAccountFlow
                )
        }
        findNavController().navigate(directions)
    }

    override fun sendScreenTag() {
        lifecycleScope.launch {
            searchDelegate.userHasLocalStore().collectLatest {
                tagManager.tagSearchStoreScreen(it)
            }
        }
    }
}
