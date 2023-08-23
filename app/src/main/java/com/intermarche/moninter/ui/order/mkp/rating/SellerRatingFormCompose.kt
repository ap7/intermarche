package com.intermarche.moninter.ui.order.mkp.rating

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.order.marketplace.rating.RatingSubject.UiType.RADIO_BUTTON
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmRadioButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.molecules.ModifiableRatingCompose
import com.intermarche.moninter.ui.designsystem.organisms.EmptyState
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState

@Composable
fun SellerRatingFormScreen(
    uiState: State<UiRatingFormState>,
    actions: (SellerRatingFormActions) -> Unit,
) {
    val state = uiState.value
    when {
        state.isLoading -> ItmLoaderLarge()
        state.error != null -> {
            ErrorState(
                throwable = state.error,
                onClickPrimaryAction = {
                    actions.invoke(SellerRatingFormActions.RetryFetchForm)
                },
            )
        }
        state.ratingFormList != null -> {
            SellerRatingFormCompose(
                state.globalRating,
                state.ratingFormList,
                state.isValidationLoading,
                onGlobalRatingChange = {
                    actions.invoke(SellerRatingFormActions.GlobalRatingChange(it))
                },
                onFormSubjectValueChange = {
                    actions.invoke(SellerRatingFormActions.FormSubjectValueChange(it))
                },
                onValidationClick = {
                    actions.invoke(SellerRatingFormActions.SendRatings)
                },
            )
        }
    }
}

@Composable
fun SellerRatingFormCompose(
    globalRating: Int?,
    ratingFormList: List<UiRatingSubject>,
    isValidationLoading: Boolean = false,
    onGlobalRatingChange: (Float) -> Unit,
    onFormSubjectValueChange: (UiRatingSubject) -> Unit,
    onValidationClick: () -> Unit,
) {
    if (ratingFormList.isEmpty()) {
        EmptyState(titleRes = R.string.error_unexpected)
    } else {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            LazyColumn(
                verticalArrangement = Arrangement.Top,
                modifier = Modifier.weight(1F),
            ) {
                item {
                    GlobalSellerRatingCompose(
                        globalRating,
                        onGlobalRatingChange = {
                            onGlobalRatingChange.invoke(it)
                        },
                    )
                    Spacer(modifier = Modifier.height(40.dp))
                }
                items(
                    items = ratingFormList,
                    key = { it.code },
                    itemContent = {
                        if (it.type == RADIO_BUTTON) {
                            RadioButtonRatingCaseCompose(ratingSubject = it, onChange = { subject ->
                                onFormSubjectValueChange.invoke(subject)
                            })
                        } else {
                            GradeRatingCaseCompose(ratingSubject = it, onChange = { subject ->
                                onFormSubjectValueChange.invoke(subject)
                            })
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    },
                )
            }
            val isValidationEnabled = globalRating != null && !ratingFormList.any {
                it.chosenValue.isNullOrBlank()
            }
            PrimaryFieldsIndicationCompose()
            Spacer(modifier = Modifier.height(24.dp))
            ItmFilledButton(
                labelRes = R.string.validate,
                enabled = isValidationEnabled,
                isLoading = isValidationLoading,
                modifier = Modifier.fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
                onClick = {
                    onValidationClick.invoke()
                },
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun GlobalSellerRatingCompose(
    globalRating: Int?,
    onGlobalRatingChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextContentMB(stringResource(id = R.string.global_rate))
        ModifiableRatingCompose(
            modifier = Modifier
                .align(Alignment.CenterVertically),
            stepSize = 1.0F,
            rating = kotlin.runCatching { globalRating?.toFloat() ?: 0F }
                .getOrDefault(0F),
            onRatingChangeListener = {
                onGlobalRatingChange.invoke(it)
            },
        )
    }
}

@Composable
fun RadioButtonRatingCaseCompose(
    ratingSubject: UiRatingSubject,
    onChange: (UiRatingSubject) -> Unit,
) {
    Column {
        TextContentMB(labelString = ratingSubject.label)
        val currentValue = ratingSubject.chosenValue?.toBoolean()
        Row(Modifier.fillMaxWidth()) {
            ItmRadioButton(
                isSelected = currentValue == true,
                labelRes = R.string.yes,
                onSelected = {
                    onChange.invoke(
                        ratingSubject.copy(
                            chosenValue = true.toString(),
                        ),
                    )
                },
            )
            Spacer(modifier = Modifier.width(64.dp))
            ItmRadioButton(
                isSelected = currentValue == false,
                labelRes = R.string.no,
                onSelected = {
                    onChange.invoke(
                        ratingSubject.copy(
                            chosenValue = false.toString(),
                        ),
                    )
                },
            )
        }
    }
}

@Composable
fun GradeRatingCaseCompose(
    ratingSubject: UiRatingSubject,
    onChange: (UiRatingSubject) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextContentMB(ratingSubject.label)
        ModifiableRatingCompose(
            rating = kotlin.runCatching { ratingSubject.chosenValue?.toFloat() ?: 0F }
                .getOrDefault(0F),
            stepSize = 1.0F,
            onRatingChangeListener = {
                onChange.invoke(
                    ratingSubject.copy(
                        chosenValue = it.toInt().toString(),
                    ),
                )
            },
        )
    }
}

@Composable
fun PrimaryFieldsIndicationCompose() {
    TextContentSR(
        stringResource(id = R.string.mkp_seller_rating_primary_field),
        color = ItmColors.grey500,
    )
}

@Preview
@Composable
fun GlobalSellerRatingPreview() {
    GlobalSellerRatingCompose(4) {}
}

@Preview
@Composable
fun PrimaryFieldsIndicationPreview() {
    PrimaryFieldsIndicationCompose()
}
