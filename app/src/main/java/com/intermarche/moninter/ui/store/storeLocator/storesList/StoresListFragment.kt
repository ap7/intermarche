package com.intermarche.moninter.ui.store.storeLocator.storesList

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
import com.intermarche.moninter.ui.utils.navigateBackWithNavControllerOrCloseHostActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class StoresListFragment :
    BaseFragment(),
    SocialAccountSignoutDelegate by SocialAccountSignoutDelegateImpl() {

    private val args by navArgs<StoresListFragmentArgs>()

    @Inject
    lateinit var searchDelegateFactory: StoreSearchDelegateFactoryProvider
    private val searchDelegate: SearchStoreDelegate by activityViewModels<SearchStoreDelegateImpl> {
        searchDelegateFactory.create(args.flowType)
    }

    @Inject
    lateinit var viewModelFactoryProvider: StoreLocatorSearchResultViewModelProvider
    private val viewModel: StoreLocatorListSearchResultViewModel by viewModels {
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
                    is ErrorType.StoresZonedSearchApiError -> Unit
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
                    StoresListScreenCompose(
                        storeListSearchResultState = viewModel.storesListUIState,
                        currentSearchState = searchDelegate.currentUserSearch(),
                        currentFiltersState = searchDelegate.currentFilters(),
                        userHasLocalStore = searchDelegate.userHasLocalStore(),
                        showAccountCreationSection =
                        searchDelegate.isSocialAccountCompletionFlow() ||
                            searchDelegate.isAccountCreationFlow(),
                        storesListActions = storesListActionListener,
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
                                    StoresListFragmentDirections.goToAddressSearch(
                                        args.storeType,
                                        flowType = args.flowType,
                                    ),
                                )
                        },
                        onFilterSelected = {
                            if (it.state == ChipsState.SELECTED) {
                                tagManager.tagInteractionStoreLocatorPdvFilter(it.label)
                                tagManager.tagScreenFilterSelected()
                            }
                            searchDelegate.updateFilter(it)
                        },
                        onFabClicked = {
                            tagManager.tagInteractionStoreSearchDisplayMode(false)
                            findNavController().navigate(
                                StoresListFragmentDirections.goToSearchMapResult(
                                    args.storeType,
                                    flowType = args.flowType,
                                ),
                            )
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
