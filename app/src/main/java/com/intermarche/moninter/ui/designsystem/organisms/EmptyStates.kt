package com.intermarche.moninter.ui.designsystem.organisms

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.ui.designsystem.atoms.PrimaryButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryButton
import com.intermarche.moninter.ui.designsystem.atoms.ToggleSection
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes

@Composable
fun EmptyStateFromModel(
    emptyStateModel: EmptyStateModel = EmptyStateModel(),
    modifier: Modifier = Modifier
) {
    val title = when {
        emptyStateModel.errorThrowable != null -> AnnotatedString(stringResource(emptyStateModel.errorThrowable.toCommonErrorStringRes()))
        emptyStateModel.title != null -> toAnnotatedString(label = emptyStateModel.title)
        else -> AnnotatedString(stringResource(R.string.error_unexpected))
    }

    EmptyState(
        title = title,
        desc = emptyStateModel.desc,
        imageRef = emptyStateModel.imageRef,
        primaryActionLabel = emptyStateModel.primaryActionLabel,
        primaryAction = emptyStateModel.primaryAction,
        secondaryActionLabel = emptyStateModel.secondaryActionLabel,
        secondaryAction = emptyStateModel.secondaryAction,
        modifier = modifier
    )
}

@Composable
fun EmptyState(
    title: Any = R.string.error_unexpected,
    desc: Any? = null,
    imageRef: Int = R.drawable.img_no_product,
    primaryActionLabel: Any? = null,
    primaryAction: (() -> Unit)? = null,
    secondaryActionLabel: Any? = null,
    secondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {

    EmptyStateView(
        title = toAnnotatedString(label = title),
        desc = toNullableAnnotatedString(label = desc),
        imageRef = imageRef,
        primaryActionLabel = toNullableAnnotatedString(label = primaryActionLabel),
        onClickPrimaryAction = primaryAction,
        secondaryActionLabel = toNullableAnnotatedString(label = secondaryActionLabel),
        onClickSecondaryAction = secondaryAction,
        modifier = modifier
    )
}

@Composable
private fun EmptyStateView(
    title: AnnotatedString,
    desc: AnnotatedString? = null,
    imageRef: Int,
    primaryActionLabel: AnnotatedString?,
    onClickPrimaryAction: (() -> Unit)?,
    secondaryActionLabel: AnnotatedString?,
    onClickSecondaryAction: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Image(
            painter = painterResource(id = imageRef),
            contentDescription = ""
        )
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.h3,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )
        desc?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.body1,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        primaryActionLabel?.let {
            PrimaryButton(
                label = it,
                onClick = onClickPrimaryAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(48.dp)
                    .padding(top = 24.dp)
            )
        }
        secondaryActionLabel?.let {
            SecondaryButton(
                label = it,
                onClick = onClickSecondaryAction ?: {},
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
            )
        }
    }
}

@Composable
fun ErrorState(
    titleRef: Int = R.string.title_inactivity_tunel_popup,
    descRef: Int? = null,
    imageRef: Int = R.drawable.img_warning_connect,
    primaryActionLabelRef: Int = R.string.retry,
    onClickPrimaryAction: (() -> Unit),
    throwable: Throwable? = null,
) {
    EmptyStateFromModel(
        EmptyStateModel(
            title = titleRef,
            desc = descRef,
            primaryActionLabel = primaryActionLabelRef,
            imageRef = imageRef,
            primaryAction = onClickPrimaryAction,
            errorThrowable = throwable
        )
    )
}

@Composable
fun HorizontalLoadingBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        LinearProgressIndicator(
            color = ItmColors.red500,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
fun Loader(
    modifier: Modifier = Modifier,
    colorBackground: Color = ItmColors.shadeWhite75
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(colorBackground)
    ) {
        CircularProgressIndicator()
    }
}

data class EmptyStateModel(
    val title: Any? = null,
    val desc: Any? = null,
    val imageRef: Int = R.drawable.img_no_product,
    val primaryActionLabel: Any? = null,
    val primaryAction: (() -> Unit)? = null,
    val secondaryActionLabel: Any? = null,
    val secondaryAction: (() -> Unit)? = null,
    val errorThrowable: Throwable? = null
)

@Preview
@Composable
private fun display() {
    MonInterTheme {
        Column {
            ToggleSection(label = "ToggleSection", expanded = false, onExpand = {}, content = {})
            EmptyState()
            Spacer(Modifier.height(16.dp))
            HorizontalLoadingBar()
            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.height(150.dp)) {
                Loader()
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
                throwable = NetworkUnavailableException("")
            )
        }
    }
}

@Preview
@Composable
fun PresentEmptyStates() {
    MonInterTheme {
        Column {
            EmptyState()
            ErrorState(
                descRef = null,
                onClickPrimaryAction = {},
                throwable = NetworkUnavailableException("")
            )
        }
    }
}
