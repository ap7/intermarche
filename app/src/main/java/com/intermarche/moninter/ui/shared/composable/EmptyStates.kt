package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.NetworkUnavailableException
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes

@Composable
fun EmptyState(
    titleRef: Int = R.string.product_scan_not_found,
    descRef: Int? = null,
    imageRef: Int = R.drawable.img_no_product,
    primaryActionLabelRef: Int? = null,
    onClickPrimaryAction: (() -> Unit)? = null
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
            text = stringResource(id = titleRef),
            style = MaterialTheme.typography.h4,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = DP_16)
        )
        descRef?.let {
            Text(
                text = stringResource(id = it),
                style = MaterialTheme.typography.body1,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = DP_16)
            )
        }
        primaryActionLabelRef?.let {
            PrimaryButton(
                label = stringResource(it),
                onClick = onClickPrimaryAction,
                modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .padding(top = 24.dp, start = 64.dp, end = 64.dp))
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
            throwable?.toCommonErrorStringRes() ?: titleRef,
            descRef,
            imageRef,
            primaryActionLabelRef,
            onClickPrimaryAction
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

@Composable
fun Loader(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(colorResource(R.color.white_eighty))
    ) {
        CircularProgressIndicator()
    }
}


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
            ErrorState(descRef = null, onClickPrimaryAction = {}, throwable = NetworkUnavailableException(""))
        }
    }
}
