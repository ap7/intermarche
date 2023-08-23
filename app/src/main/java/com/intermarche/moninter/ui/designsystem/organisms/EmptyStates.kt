package com.intermarche.moninter.ui.designsystem.organisms

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.ui.designsystem.ToggleSection
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes

@Composable
fun EmptyStateFromModel(
    emptyStateModel: EmptyStateModel,
    modifier: Modifier = Modifier,
) {
    val title = if (emptyStateModel.errorThrowable != null) {
        AnnotatedString(stringResource(emptyStateModel.errorThrowable.toCommonErrorStringRes()))
    } else {
        toNullableAnnotatedString(
            emptyStateModel.titleString,
            emptyStateModel.titleRes,
            emptyStateModel.titleAnnotatedString,
            emptyStateModel.titleResData,
        ) ?: AnnotatedString(stringResource(R.string.error_unexpected))
    }

    EmptyState(
        titleAnnotatedString = title,
        descString = emptyStateModel.descString,
        descRes = emptyStateModel.descRes,
        descAnnotatedString = emptyStateModel.descAnnotatedString,
        descResData = emptyStateModel.descResData,
        imageRef = emptyStateModel.imageRef,
        primaryActionLabelString = emptyStateModel.primaryActionLabelString,
        primaryActionLabelRes = emptyStateModel.primaryActionLabelRes,
        primaryActionLabelAnnotatedString = emptyStateModel.primaryActionLabelAnnotatedString,
        primaryActionLabelResData = emptyStateModel.primaryActionLabelResData,
        primaryAction = emptyStateModel.primaryAction,
        secondaryActionLabelString = emptyStateModel.secondaryActionLabelString,
        secondaryActionLabelRes = emptyStateModel.secondaryActionLabelRes,
        secondaryActionLabelAnnotatedString = emptyStateModel.secondaryActionLabelAnnotatedString,
        secondaryActionLabelResData = emptyStateModel.secondaryActionLabelResData,
        secondaryAction = emptyStateModel.secondaryAction,
        modifier = modifier,
    )
}

@Composable
fun EmptyState(
    titleString: String? = null,
    @StringRes titleRes: Int? = null,
    titleAnnotatedString: AnnotatedString? = null,
    titleResData: LabelHolder? = null,
    descString: String? = null,
    @StringRes descRes: Int? = null,
    descAnnotatedString: AnnotatedString? = null,
    descResData: LabelHolder? = null,
    imageRef: Int? = R.drawable.img_no_product,
    primaryActionLabelString: String? = null,
    @StringRes primaryActionLabelRes: Int? = null,
    primaryActionLabelAnnotatedString: AnnotatedString? = null,
    primaryActionLabelResData: LabelHolder? = null,
    primaryAction: (() -> Unit)? = null,
    secondaryActionLabelString: String? = null,
    @StringRes secondaryActionLabelRes: Int? = null,
    secondaryActionLabelAnnotatedString: AnnotatedString? = null,
    secondaryActionLabelResData: LabelHolder? = null,
    secondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    EmptyStateView(
        title = toAnnotatedString(titleString, titleRes, titleAnnotatedString, titleResData),
        desc = toNullableAnnotatedString(descString, descRes, descAnnotatedString, descResData),
        imageRef = imageRef,

        primaryActionLabel = toNullableAnnotatedString(
            primaryActionLabelString,
            primaryActionLabelRes,
            primaryActionLabelAnnotatedString,
            primaryActionLabelResData,
        ),
        onClickPrimaryAction = primaryAction,
        secondaryActionLabel = toNullableAnnotatedString(
            secondaryActionLabelString,
            secondaryActionLabelRes,
            secondaryActionLabelAnnotatedString,
            secondaryActionLabelResData,
        ),
        onClickSecondaryAction = secondaryAction,
        modifier = modifier,
    )
}

@Composable
private fun EmptyStateView(
    title: AnnotatedString,
    desc: AnnotatedString?,
    imageRef: Int?,
    primaryActionLabel: AnnotatedString?,
    onClickPrimaryAction: (() -> Unit)?,
    secondaryActionLabel: AnnotatedString?,
    onClickSecondaryAction: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
        ) {
            if (this@BoxWithConstraints.minHeight > 350.dp) {
                imageRef?.let {
                    Image(painter = painterResource(id = it), contentDescription = "")
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp),
            )
            desc?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
            primaryActionLabel?.let { label ->
                onClickPrimaryAction?.let {
                    ItmFilledButton(
                        labelAnnotatedString = label,
                        onClick = onClickPrimaryAction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(48.dp)
                            .padding(top = 24.dp),
                    )
                }
            }
            secondaryActionLabel?.let {
                ItmTextButton(
                    labelAnnotatedString = it,
                    onClick = onClickSecondaryAction ?: {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp),
                )
            }
        }
    }
}

@Composable
fun ErrorState(
    titleRef: Int = R.string.error_unexpected,
    descRef: Int? = null,
    imageRef: Int? = R.drawable.img_warning_connect,
    primaryActionLabelRef: Int = R.string.retry,
    onClickPrimaryAction: (() -> Unit),
    throwable: Throwable? = null,
    modifier: Modifier = Modifier,
) {
    EmptyStateFromModel(
        EmptyStateModel(
            titleRes = titleRef,
            descRes = descRef,
            primaryActionLabelRes = primaryActionLabelRef,
            imageRef = imageRef,
            primaryAction = onClickPrimaryAction,
            errorThrowable = throwable,
        ),
        modifier,
    )
}

@Composable
fun HorizontalLoadingBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp),
    ) {
        LinearProgressIndicator(
            color = ItmColors.primary,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

data class EmptyStateModel(
    val titleString: String? = null,
    @StringRes val titleRes: Int? = null,
    val titleAnnotatedString: AnnotatedString? = null,
    val titleResData: LabelHolder? = null,
    val descString: String? = null,
    @StringRes val descRes: Int? = null,
    val descAnnotatedString: AnnotatedString? = null,
    val descResData: LabelHolder? = null,
    val imageRef: Int? = R.drawable.img_no_product,
    val primaryActionLabelString: String? = null,
    @StringRes val primaryActionLabelRes: Int? = null,
    val primaryActionLabelAnnotatedString: AnnotatedString? = null,
    val primaryActionLabelResData: LabelHolder? = null,
    val primaryAction: (() -> Unit)? = null,
    val secondaryActionLabelString: String? = null,
    @StringRes val secondaryActionLabelRes: Int? = null,
    val secondaryActionLabelAnnotatedString: AnnotatedString? = null,
    val secondaryActionLabelResData: LabelHolder? = null,
    val secondaryAction: (() -> Unit)? = null,
    val errorThrowable: Throwable? = null,
)

@Preview
@Composable
private fun display() {
    MonInterTheme {
        Column {
            ToggleSection(label = "ToggleSection", expanded = false, onExpand = {}, content = {})
            Spacer(Modifier.height(16.dp))
            HorizontalLoadingBar()
            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.height(150.dp)) {
                ItmLoaderLarge()
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Preview
@Composable
private fun displayError() {
    MonInterTheme {
        Column {
            ErrorState(
                descRef = null,
                onClickPrimaryAction = {},
                throwable = NetworkUnavailableException(""),
            )
        }
    }
}

@Preview
@Composable
private fun displaySmallError() {
    MonInterTheme {
        Column(modifier = Modifier.height(340.dp)) {
            ErrorState(
                onClickPrimaryAction = {},
                throwable = NetworkUnavailableException(""),
            )
        }
    }
}

@Preview
@Composable
fun PresentEmptyStates() {
    MonInterTheme {
        Column {
            EmptyState(titleRes = R.string.error_unexpected, imageRef = R.drawable.img_no_product)
            ErrorState(
                descRef = null,
                onClickPrimaryAction = {},
                throwable = NetworkUnavailableException(""),
            )
        }
    }
}
