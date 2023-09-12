package com.intermarche.moninter.ui.store.storeLocator

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.warningLightColor
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.store.storeLocator.address.search.RoundSearchView
import com.intermarche.moninter.ui.store.storeLocator.address.search.model.StoreLocatorSearch
import com.intermarche.moninter.ui.store.storeLocator.storesList.QuickFiltersCompose
import com.intermarche.moninter.ui.store.storeLocator.storesList.UiStoreQuickFilter
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Suppress("TooManyFunctions")
@Composable
fun StoresResultScreenCompose(
    currentSearchState: StateFlow<StoreLocatorSearch>,
    currentFiltersState: StateFlow<List<UiStoreQuickFilter>>,
    userHasLocalStore: StateFlow<Boolean>,
    showAccountCreationSection: Boolean = false,
    onBackPressed: () -> Unit,
    onSearchPressed: () -> Unit,
    onFilterSelected: (UiStoreQuickFilter) -> Unit,
    floatingActionButton: @Composable () -> Unit,
    content: @Composable () -> Unit,
) {
    val hasLocalStore = userHasLocalStore.collectAsStateWithLifecycle().value
    Scaffold(
        topBar = {
            TopAppBarBack(
                titleRes = if (showAccountCreationSection) {
                    R.string.account_incomplete_title
                } else if (hasLocalStore) {
                    R.string.store_locator_flow_title_when_store_present
                } else {
                    R.string.store_locator_flow_title
                },
                onBack = { onBackPressed() },
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it),
            ) {
                if (showAccountCreationSection) {
                    AccountCreationInformationCompose()
                }
                SearchBarCompose(currentSearchState) {
                    onSearchPressed()
                }
                CityWarningDelivery(currentSearchState)
                QuickFiltersCompose(currentFiltersState, onFilterSelected = {
                    onFilterSelected(it)
                })
                content()
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
            ) {
                floatingActionButton()
            }
        }
    }
}

@Composable
fun AccountCreationInformationCompose(modifier: Modifier = Modifier) {
    TextContentMR(
        labelString = stringResource(
            R.string.store_locator_search_account_incomplete_information,
        ),
        modifier = modifier.fillMaxWidth()
            .background(ItmColors.white)
            .padding(
                top = 16.dp,
                bottom = 0.dp,
                start = 16.dp,
                end = 16.dp,
            ),
    )
}

@Composable
fun CityWarningDelivery(
    currentSearchState: StateFlow<StoreLocatorSearch>,
) {
    val searchResult = currentSearchState.collectAsStateWithLifecycle().value
    if (searchResult is StoreLocatorSearch.AddressSearch && searchResult.warningDeliveryCity) {
        ItmCard(
            modifier = Modifier.padding(16.dp),
            containerColor = warningLightColor,
            withElevation = false,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(8.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_delivery_warning),
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                )
                TextContentSR(
                    labelAnnotatedString = buildAnnotatedString {
                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(stringResource(id = R.string.store_locator_shipping_warning_title))
                        }
                        append(" ${stringResource(id = R.string.store_locator_shipping_warning_message)}")
                    },
                )
            }
        }
    }
}

@Composable
fun SearchBarCompose(
    currentSearchState: StateFlow<StoreLocatorSearch>,
    onSearchPressed: () -> Unit,
) {
    val searchState = currentSearchState.collectAsStateWithLifecycle()
    RoundSearchView(onClick = {
        onSearchPressed()
    }, content = {
        val textParameters = when (val query = searchState.value) {
            StoreLocatorSearch.None -> stringResource(
                id = R.string.store_locator_search_address_hint,
            ) to ItmColors.grey500
            is StoreLocatorSearch.AddressSearch ->
                query.address to ItmColors.defaultTextColor
            is StoreLocatorSearch.SearchByZone ->
                stringResource(
                    id = R.string.store_locator_map_zone_search_label,
                ) to ItmColors.defaultTextColor
            is StoreLocatorSearch.AroundMeSearch ->
                stringResource(
                    id = R.string.store_locator_around_me_search_label,
                ) to ItmColors.defaultTextColor
        }
        TextContentMR(
            labelString = textParameters.first,
            color = textParameters.second,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    })
}
