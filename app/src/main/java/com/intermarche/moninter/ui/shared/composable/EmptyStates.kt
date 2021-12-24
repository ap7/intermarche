package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes

@Composable
fun EmptyStateFromModel(emptyStateModel: EmptyStateModel = EmptyStateModel()) {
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
        primaryAction = emptyStateModel.primaryAction
    )
}

@Composable
fun EmptyState(
    title: Any = R.string.error_unexpected,
    desc: Any? = null,
    imageRef: Int = R.drawable.img_no_product,
    primaryActionLabel: Any? = null,
    primaryAction: (() -> Unit)? = null
) {

    EmptyStateView(
        title = toAnnotatedString(label = title),
        desc = toNullableAnnotatedString(label = desc),
        imageRef = imageRef,
        primaryActionLabel = toNullableAnnotatedString(label = primaryActionLabel),
        onClickPrimaryAction = primaryAction
    )
}

@Composable
private fun EmptyStateView(
    title: AnnotatedString,
    desc: AnnotatedString? = null,
    imageRef: Int,
    primaryActionLabel: AnnotatedString?,
    onClickPrimaryAction: (() -> Unit)?
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(vertical = 24.dp, horizontal = 24.dp)
    ) {
        Image(
            painter = painterResource(id = imageRef),
            contentDescription = ""
        )
        Text(
            text = title,
            style = MaterialTheme.typography.h4,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = DP_16)
        )
        desc?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.body1,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = DP_16)
            )
        }
        primaryActionLabel?.let {
            PrimaryButton(
                label = it,
                onClick = onClickPrimaryAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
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
    EmptyState(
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
            .height(DP_2)
    ) {
        LinearProgressIndicator(
            color = colorResource(id = R.color.accent),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview
@Composable
fun Loader(
    modifier: Modifier = Modifier,
    colorBackground: Color = colorResource(R.color.white_eighty)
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
