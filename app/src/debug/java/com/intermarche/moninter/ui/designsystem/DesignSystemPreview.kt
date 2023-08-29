package com.intermarche.moninter.ui.shared.composable

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.SearchDesignSystemScreen
import com.intermarche.moninter.ui.designsystem.ToggleSection
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilterChips
import com.intermarche.moninter.ui.designsystem.atoms.ItmOutlinedRadioButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmRadioButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmSwitch
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.PresentColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.molecuespreviews.PresentDialogs
import com.intermarche.moninter.ui.designsystem.molecules.ItmRatingGlobal
import com.intermarche.moninter.ui.designsystem.molecules.ItmRatingPost
import com.intermarche.moninter.ui.designsystem.organisms.PresentEmptyStates
import com.intermarche.moninter.ui.designsystem.organisms.PresentMoreMenu
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.designsystem.utils.ChipsState
import com.intermarche.moninter.ui.product.productcell.PresentAlternativeHistoryCellProduct
import com.intermarche.moninter.ui.product.productcell.PresentBenefitsCompact
import com.intermarche.moninter.ui.product.productcell.PresentBenefitsFragmented
import com.intermarche.moninter.ui.product.productcell.PresentCartCellProduct
import com.intermarche.moninter.ui.product.productcell.PresentCumbersomeCellProduct

@Composable
fun MainDesignSystemView(
    view: ComposeView,
    onClickOldGraphicCharter: () -> Unit,
) {
    MonInterTheme {
        Column(
            modifier = Modifier
                .background(ItmColors.white)
                .fillMaxSize(),
        ) {
            TopAppBarBack(
                onBack = { (view.parent as ViewGroup).removeView(view) },
                actionIcon = R.drawable.ic_search_filled,
                onClickAction = {
                    view.setContent {
                        MonInterTheme {
                            SearchDesignSystemScreen(
                                onBack = {
                                    view.setContent {
                                        MainDesignSystemView(
                                            view,
                                            {},
                                        )
                                    }
                                },
                            )
                        }
                    }
                },
                titleRes = R.string.debug_designsystem_title,
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .background(ItmColors.white)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
            ) {
                var expandFoundations by remember { mutableStateOf(false) }

                ToggleSection(
                    label = "Foundations",
                    expanded = expandFoundations,
                    onExpand = { expandFoundations = !expandFoundations },
                ) {
                    if (!it) {
                        TextContentLR(labelString = "Colors, Typography")
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            var expandColors = remember { mutableStateOf(false) }
                            ToggleSection(
                                label = "Colors",
                                expanded = expandColors.value,
                                onExpand = { expandColors.value = !expandColors.value },
                            ) {
                                if (it) {
                                    PresentColors()
                                }
                            }

                            var expandTypography = remember { mutableStateOf(false) }
                            ToggleSection(
                                label = "Typography",
                                expanded = expandTypography.value,
                                onExpand = { expandTypography.value = !expandTypography.value },
                            ) {
                                if (it) {
                                    PresentTypography()
                                }
                            }
                        }
                    }
                }

                var expandAtoms by remember { mutableStateOf(false) }
                ToggleSection(
                    label = "Atoms",
                    expanded = expandAtoms,
                    onExpand = { expandAtoms = !expandAtoms },
                ) {
                    if (!it) {
                        TextContentLR(
                            labelString = "Badges, Buttons, Radio buttons, Switches, Text Fields",
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            TextTitle2(labelString = "Badges")
                            Row {
                                ItmFilterChips(
                                    "Chips Selected",
                                    onClick = {},
                                    state = ChipsState.SELECTED,
                                )
                                Spacer(Modifier.width(8.dp))
                                ItmFilterChips(
                                    "Chips Enabled",
                                    onClick = {},
                                    state = ChipsState.ENABLED,
                                )
                                Spacer(Modifier.width(8.dp))
                                ItmFilterChips(
                                    "Chips Disabled",
                                    onClick = {},
                                    state = ChipsState.DISABLED,
                                )
                            }

                            TextTitle2("Buttons")

                            ItmFilledButton(labelString = "Primary", onClick = {})
                            ItmTextButton(
                                onClick = {},
                                labelString = "Secondary disabled",
                                enabled = false,
                            )
                            ItmTextButton(onClick = {}, labelString = "Secondary", enabled = true)

                            val checkedState = remember { mutableStateOf(true) }
                            Row {
                                TextContentMR(
                                    labelString = "Switch",
                                    modifier = Modifier.weight(1f),
                                )
                                ItmSwitch(
                                    checked = checkedState.value,
                                    onCheckedChange = { checkedState.value = it },
                                )
                            }

                            Row {
                                TextContentMR(
                                    labelString = "Switch disabled",
                                    modifier = Modifier.weight(1f),
                                )
                                ItmSwitch(
                                    checked = checkedState.value,
                                    enabled = false,
                                    onCheckedChange = { checkedState.value = it },
                                )
                            }

                            ItmRadioButton(
                                isSelected = checkedState.value,
                                labelString = "Radio button",
                                onSelected = { checkedState.value = true },
                            )

                            ItmRadioButton(
                                isSelected = checkedState.value,
                                labelString = "Radio button disabled",
                                enabled = false,
                                onSelected = { checkedState.value = true },
                            )

                            ItmOutlinedRadioButton(
                                isSelected = checkedState.value,
                                labelString = "Radio button disabled",
                                enabled = false,
                                onSelected = { checkedState.value = true },
                            )

                            SecondaryDesignSystemView(
                                title = "Text fields (outlined)",
                                view = view,
                            ) { PresentOutlinedTextFields() }

                            SecondaryDesignSystemView(
                                title = "Text fields (filled)",
                                view = view,
                            ) { PresentFilledTextFields() }

                            var toggleSection by remember { mutableStateOf(false) }
                            ToggleSection(
                                label = "ToggleSection",
                                expanded = toggleSection,
                                onExpand = { toggleSection = !toggleSection },
                            ) {
                                if (it) {
                                    TextContentMR("Expanded")
                                } else {
                                    TextContentMR("Wraped")
                                }
                            }
                        }
                    }

                    var expandMolecules by remember { mutableStateOf(false) }
                    ToggleSection(
                        label = "Molecules",
                        expanded = expandMolecules,
                        onExpand = { expandMolecules = !expandMolecules },
                    ) {
                        if (!it) {
                            TextContentLR(labelString = "Dialogs, Toast")
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                SecondaryDesignSystemView(
                                    title = "Dialogs",
                                    view = view,
                                ) { PresentDialogs() }

                                ItmRatingGlobal(rating = 3.7F, globalLabel = "(3.7/5) Avis")
                                ItmRatingPost(
                                    rating = 3.7F,
                                    postName = "Constance",
                                    postDate = "posté le 01/11/2022",
                                    comment = "Comment",
                                )
                            }
                        }
                    }

                    var expandOrganismes by remember { mutableStateOf(false) }
                    ToggleSection(
                        label = "Organisms",
                        expanded = expandOrganismes,
                        onExpand = { expandOrganismes = !expandOrganismes },
                    ) {
                        if (!it) {
                            TextContentLR(
                                labelString = "Product Cell, Bars, Empty states, More Menu, Dialog products list",
                            )
                        } else {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                SecondaryDesignSystemView(
                                    title = "Tuiles Produit “Panier“",
                                    view = view,
                                ) {
                                    PresentCartCellProduct()
                                }
                                SecondaryDesignSystemView(
                                    title = "Tuiles Produit “Alternative History“",
                                    view = view,
                                ) {
                                    PresentAlternativeHistoryCellProduct()
                                }
                                SecondaryDesignSystemView(
                                    title = "Tuiles Produit “Encombrants“",
                                    view = view,
                                ) {
                                    PresentCumbersomeCellProduct()
                                }

                                TopAppBarBack(onBack = {}, titleString = "TopAppBarBack")

                                SecondaryDesignSystemView(
                                    title = "Empty states",
                                    view = view,
                                ) { PresentEmptyStates() }
                                SecondaryDesignSystemView(title = "More menu", view = view) {
                                    PresentMoreMenu()
                                }
                                SecondaryDesignSystemView(
                                    title = "Dialog avec liste de produits",
                                    view = view,
                                ) {
                                    PresentDialogProductList()
                                }

                                SecondaryDesignSystemView(
                                    title = "Badge Promotion Compact",
                                    view = view,
                                ) {
                                    PresentBenefitsCompact()
                                }

                                SecondaryDesignSystemView(
                                    title = "Badge Promotion Framgmented",
                                    view = view,
                                ) {
                                    PresentBenefitsFragmented()
                                }
                            }
                        }
                    }
                }

                ItmTextButton(
                    labelRes = R.string.debug_graphical_charter_title,
                    onClick = onClickOldGraphicCharter,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun SecondaryDesignSystemView(
    title: String,
    view: ComposeView,
    content: @Composable () -> Unit,
) {
    ItmTextButton(
        labelString = title,
        onClick = {
            view.setContent {
                MonInterTheme {
                    Column(
                        modifier = Modifier
                            .background(ItmColors.white)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        TopAppBarBack(
                            { view.setContent { MainDesignSystemView(view, {}) } },
                            title,
                        )
                        content()
                    }
                }
            }
        },
    )
}
