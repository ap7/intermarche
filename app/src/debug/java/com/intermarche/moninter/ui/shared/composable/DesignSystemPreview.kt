package com.intermarche.moninter.ui.shared.composable

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ui.product.productcell.PresentAlternativeHistoryCellProduct
import com.intermarche.moninter.ui.product.productcell.PresentCartCellProduct
import com.intermarche.moninter.ui.product.productcell.PresentCumbersomeCellProduct

@Composable
fun MainDesignSystemView(
    view: ComposeView,
    onClickOldGraphicCharter: () -> Unit
) {
    MonInterTheme {
        Column() {
            TopAppBarBack(
                { (view.parent as ViewGroup).removeView(view) },
                stringResource(R.string.debug_designsystem_title)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .background(ItmColors.white)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {

                SecondaryButton(
                    R.string.debug_graphical_charter_title,
                    onClick = onClickOldGraphicCharter,
                    modifier = Modifier.padding(16.dp)
                )

                TextTitle1(label = "Foundation")

                var expandColors = remember { mutableStateOf(false) }
                ToggleSection(
                    label = "Colors",
                    expanded = expandColors.value,
                    onExpand = { expandColors.value = !expandColors.value }
                ) {
                    if (it) {
                        PresentColors()
                    }
                }

                var expandTypography = remember { mutableStateOf(false) }
                ToggleSection(
                    label = "Typography",
                    expanded = expandTypography.value,
                    onExpand = { expandTypography.value = !expandTypography.value }
                ) {
                    if (it) {
                        PresentTypography()
                    }
                }
                TextTitle1("Components")

                TextTitle2("Boutons")
                PrimaryButton(onClick = {}, label = "Primary")
                SecondaryButton(onClick = {}, label = "Secondary disabled", enabled = false)
                SecondaryButton(onClick = {}, label = "Secondary", enabled = true)

                TextTitle2("-")

                Row {
                    Chips("Chips Selected", onClick = {}, state = Query.FilterState.SELECTED)
                    Spacer(Modifier.width(8.dp))
                    Chips("Chips Enabled", onClick = {}, state = Query.FilterState.ENABLED)
                    Spacer(Modifier.width(8.dp))
                    Chips("Chips Disabled", onClick = {}, state = Query.FilterState.DISABLED)
                }

                TopAppBarBack(onBack = {}, title = "TopAppBarBack")

                ToggleSection(label = "ToggleSection", expanded = false, onExpand = {}) {
                    if (it) {
                        BodyText("Expanded")
                    } else {
                        BodyText("Wraped")
                    }
                }

                SecondaryDesignSystemView(
                    title = "Empty states",
                    view = view
                ) { PresentEmptyStates() }
                SecondaryDesignSystemView(
                    title = "Dialogs",
                    view = view
                ) { PresentDialogs() }

                SecondaryDesignSystemView(
                    title = "New feature",
                    view = view
                ) { PreviewNewFeatureCompose() }
                SecondaryDesignSystemView(title = "More menu", view = view) {
                    PresentMoreMenu()
                }
                SecondaryDesignSystemView(title = "Tuiles Produit “Panier“", view = view) {
                    PresentCartCellProduct()
                }
                SecondaryDesignSystemView(
                    title = "Tuiles Produit “Alternative History“",
                    view = view
                ) {
                    PresentAlternativeHistoryCellProduct()
                }
                SecondaryDesignSystemView(title = "Tuiles Produit “Encombrants“", view = view) {
                    PresentCumbersomeCellProduct()
                }
                SecondaryDesignSystemView(title = "Dialog avec liste de produits", view = view) {
                    PresentDialogProductList()
                }
            }
        }
    }
}

@Composable
private fun SecondaryDesignSystemView(
    title: String,
    view: ComposeView,
    content: @Composable () -> Unit
) {
    SecondaryButton(
        label = title,
        onClick = {
            view.setContent {
                MonInterTheme {
                    Column(
                        modifier = Modifier
                            .background(ItmColors.white)
                            .verticalScroll(rememberScrollState())
                    ) {
                        TopAppBarBack(
                            { view.setContent { MainDesignSystemView(view, {}) } },
                            title
                        )
                        content()
                    }
                }
            }
        }
    )
}
