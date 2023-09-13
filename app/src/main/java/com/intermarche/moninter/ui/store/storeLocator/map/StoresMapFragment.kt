package com.intermarche.moninter.ui.store.storeLocator.map

import android.app.Activity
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
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegate
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegateImpl
import com.intermarche.moninter.ui.account.signup.legacy.SignUpTypeActivity
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.ChipsState
import com.intermarche.moninter.ui.store.details.StoreDetailsActivityResultContract
import com.intermarche.moninter.ui.store.details.StoreDetailsLauncherParams
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegate
import com.intermarche.moninter.ui.store.storeLocator.SearchStoreDelegateImpl
import com.intermarche.moninter.ui.store.storeLocator.StoreLocatorActivity
import com.intermarche.moninter.ui.store.storeLocator.StoreSearchDelegateFactoryProvider
import com.intermarche.moninter.ui.store.storeLocator.map.StoresMapFragmentDirections.Companion.goToAddressSearch
import com.intermarche.moninter.ui.store.storeLocator.map.StoresMapFragmentDirections.Companion.goToSearchResult
import com.intermarche.moninter.ui.store.storeLocator.storesList.ErrorType
import com.intermarche.moninter.ui.store.storeLocator.storesList.StoresResultUiActions
import com.intermarche.moninter.ui.utils.navigateBackWithNavControllerOrCloseHostActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class StoresMapFragment :
    BaseFragment(),
    SocialAccountSignoutDelegate by SocialAccountSignoutDelegateImpl() {

    private val args by navArgs<StoresMapFragmentArgs>()

    @Inject
    lateinit var searchDelegateFactory: StoreSearchDelegateFactoryProvider
    private val searchDelegate: SearchStoreDelegate by activityViewModels<SearchStoreDelegateImpl> {
        searchDelegateFactory.create(args.flowType)
    }

    @Inject
    lateinit var viewModelFactoryProvider: StoreLocatorMapSearchResultViewModelProvider
    private val viewModel: StoreLocatorMapSearchResultViewModel by viewModels {
        viewModelFactoryProvider.create(searchDelegate)
    }

    private val storeLocatorDetailActivityLauncher = registerForActivityResult(
        StoreDetailsActivityResultContract(),
    ) {
        it?.let {
            if (searchDelegate.isSocialAccountCompletionFlow()) {
                goTo(
                    SignUpTypeActivity.createIntent(
                        requireActivity(),
                        isAccountIncompleteFlow = true,
                        isFromStoreLoc = true,
                    ),
                )
            } else {
                requireActivity().setResult(Activity.RESULT_OK, it)
                requireActivity().finish()
            }
        }
    }

    private val storesListActionListener: (StoresResultUiActions) -> Unit = {
        val storeType = args.storeType
        when (it) {
            is StoresResultUiActions.OpenStoreDetails -> {
                tagManager.tagInteractionStoreInfo(
                    it.uiStore.store.id,
                    it.uiStore.indexInList,
                )
                storeLocatorDetailActivityLauncher.launch(
                    StoreDetailsLauncherParams(storeType, it.uiStore.store),
                )
            }
            is StoresResultUiActions.ChooseStore -> {
                tagManager.tagInteractionOnStoreCellPosition(
                    it.uiStore.indexInList,
                )
                (requireActivity() as StoreLocatorActivity).saveChosenStore(
                    it.uiStore.store,
                    false,
                )
            }
            is StoresResultUiActions.RetryCall -> {
                tagManager.tagInteractionRetrySearchCall()
                when (val error = it.errorType) {
                    is ErrorType.StoresSearchApiError -> searchDelegate.enqueueSearchStoreRequest(
                        position = error.position,
                        zipCode = error.zipCode,
                        city = error.city,
                    )
                    is ErrorType.ReverseAddressApiError -> searchDelegate.enhanceQueryAddress(
                        error.query,
                    )
                    is ErrorType.StoresZonedSearchApiError -> searchDelegate.enhanceQueryAddress(
                        error.zonedSearch,
                    )
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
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
                        showAccountCreationSection =
                        searchDelegate.isSocialAccountCompletionFlow() ||
                            searchDelegate.isAccountCreationFlow(),
                        actions = storesListActionListener,
                        onBackPressed = {
                            if (searchDelegate.isSocialAccountCompletionFlow()) {
                                handleSocialAccountSignOutPopup(requireActivity(), true)
                            } else {
                                navigateBackWithNavControllerOrCloseHostActivity()
                            }
                        },
                        onSearchPressed = {
                            findNavController()
                                .navigate(
                                    goToAddressSearch(
                                        storeType = args.storeType,
                                        flowType = args.flowType,
                                        goToMap = true,
                                    ),
                                )
                        },
                        onFilterSelected = {
                            if (it.state == ChipsState.SELECTED) {
                                tagManager.tagInteractionStoreLocatorPdvFilter(it.label)
                                tagManager.tagScreenFilterSelected()
                            }
                            viewModel.updateFilter(it)
                        },
                        onFabClicked = {
                            tagManager.tagInteractionStoreSearchDisplayMode(true)
                            findNavController().navigate(
                                goToSearchResult(
                                    storeType = args.storeType,
                                    flowType = args.flowType,
                                ),
                            )
                        },
                        onStorePinSelected = {
                            it?.id?.let { id ->
                                tagManager.tagInteractionMapPin(id)
                            }
                            viewModel.selectStorePin(it)
                        },
                        onZoneSearchRequest = {
                            viewModel.enqueueUserSearchQuery(it)
                        },
                    )
                }
            }
        }
    }

    override fun sendScreenTag() {
        tagManager.tagSearchStoreResultScreen()
    }
}
