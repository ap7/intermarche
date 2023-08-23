package com.intermarche.moninter.ui.designsystem.molecules

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.intermarche.moninter.design_system.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString

@Composable
fun ItmDialog(error: DialogUIState) {
    ItmDialog(
        onDismissRequest = error.onDismissRequest,
        titleString = error.titleString,
        titleRes = error.titleRes,
        titleAnnotatedString = error.titleAnnotatedString,
        titleResData = error.titleResData,
        messageString = error.messageString,
        messageRes = error.messageRes,
        messageAnnotatedString = error.messageAnnotatedString,
        messageResData = error.messageResData,
        supportErrorCode = error.formatSupportErrorCode(),
        primaryActionLabelString = error.primaryActionLabelString,
        primaryActionLabelRes = error.primaryActionLabelRes,
        primaryActionLabelAnnotatedString = error.primaryActionLabelAnnotatedString,
        primaryActionLabelResData = error.primaryActionLabelResData,
        primaryAction = error.primaryAction,
        secondaryActionLabelString = error.secondaryActionLabelString,
        secondaryActionLabelRes = error.secondaryActionLabelRes,
        secondaryActionLabelAnnotatedString = error.secondaryActionLabelAnnotatedString,
        secondaryActionLabelResData = error.secondaryActionLabelResData,
        secondaryAction = error.secondaryAction,
    )
}

@Composable
fun ItmDialog(
    onDismissRequest: () -> Unit,
    titleString: String? = null,
    @StringRes titleRes: Int? = null,
    titleAnnotatedString: AnnotatedString? = null,
    titleResData: LabelHolder? = null,
    messageString: String? = null,
    @StringRes messageRes: Int? = null,
    messageAnnotatedString: AnnotatedString? = null,
    messageResData: LabelHolder? = null,
    @DrawableRes iconRes: Int? = null,
    supportErrorCode: String? = null,
    primaryActionLabelString: String? = null,
    @StringRes primaryActionLabelRes: Int? = null,
    primaryActionLabelAnnotatedString: AnnotatedString? = null,
    primaryActionLabelResData: LabelHolder? = null,
    primaryAction: (() -> Unit) = onDismissRequest,
    secondaryActionLabelString: String? = null,
    @StringRes secondaryActionLabelRes: Int? = null,
    secondaryActionLabelAnnotatedString: AnnotatedString? = null,
    secondaryActionLabelResData: LabelHolder? = null,
    secondaryAction: (() -> Unit)? = null,
) {
    ItmDialogCustomContent(
        onDismissRequest = onDismissRequest,
        titleString = titleString,
        titleRes = titleRes,
        titleAnnotatedString = titleAnnotatedString,
        titleResData = titleResData,
        iconRes = iconRes,
        primaryActionLabelString = primaryActionLabelString,
        primaryActionLabelRes = primaryActionLabelRes,
        primaryActionLabelAnnotatedString = primaryActionLabelAnnotatedString,
        primaryActionLabelResData = primaryActionLabelResData,
        primaryAction = primaryAction,
        secondaryActionLabelString = secondaryActionLabelString,
        secondaryActionLabelRes = secondaryActionLabelRes,
        secondaryActionLabelAnnotatedString = secondaryActionLabelAnnotatedString,
        secondaryActionLabelResData = secondaryActionLabelResData,
        secondaryAction = secondaryAction,
    ) {
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            TextContentMR(
                labelString = messageString,
                labelRes = messageRes,
                labelAnnotatedString = messageAnnotatedString,
                labelResData = messageResData,
                modifier = Modifier
                    .padding(bottom = 16.dp),
            )

            supportErrorCode?.let {
                Text(
                    stringResource(R.string.dialog_error_support_code, it),
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.sp,
                    color = ItmColors.grey400,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ItmDialogCustomContent(
    onDismissRequest: () -> Unit,
    titleString: String? = null,
    @StringRes titleRes: Int? = null,
    titleAnnotatedString: AnnotatedString? = null,
    titleResData: LabelHolder? = null,
    @DrawableRes iconRes: Int? = null,
    primaryActionLabelString: String? = null,
    @StringRes primaryActionLabelRes: Int? = null,
    primaryActionLabelAnnotatedString: AnnotatedString? = null,
    primaryActionLabelResData: LabelHolder? = null,
    primaryAction: (() -> Unit)? = onDismissRequest,
    secondaryActionLabelString: String? = null,
    @StringRes secondaryActionLabelRes: Int? = null,
    secondaryActionLabelAnnotatedString: AnnotatedString? = null,
    secondaryActionLabelResData: LabelHolder? = null,
    secondaryAction: (() -> Unit)? = null,
    horizontalPadding: Dp = 24.dp,
    content: @Composable () -> Unit,
) {
    // AlertDialog doesn't work with the Icon above title, so create a custom Dialog.
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            securePolicy = SecureFlagPolicy.Inherit,
            // Default settings is buggy and may crop height of the content,
            // so deactivate it and fix width to 300dp.
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(
                modifier = Modifier
                    .width(300.dp)
                    .padding(top = 24.dp, bottom = 8.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                iconRes?.let {
                    Image(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(horizontal = horizontalPadding)
                            .padding(bottom = 16.dp),
                    )
                }
                val title = toNullableAnnotatedString(
                    titleString,
                    titleRes,
                    titleAnnotatedString,
                    titleResData,
                )
                title?.let {
                    TextTitle2(
                        labelAnnotatedString = title,
                        modifier = Modifier
                            .padding(horizontal = horizontalPadding)
                            .padding(bottom = 16.dp),
                    )
                }

                content()

                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding),
                ) {
                    val secondaryActionLabel = toNullableAnnotatedString(
                        secondaryActionLabelString,
                        secondaryActionLabelRes,
                        secondaryActionLabelAnnotatedString,
                        secondaryActionLabelResData,
                    )
                    if (secondaryActionLabel != null && secondaryAction != null) {
                        ItmTextButton(
                            labelAnnotatedString = secondaryActionLabel,
                            onClick = secondaryAction,
                        )
                    }

                    val primaryActionLabel = toNullableAnnotatedString(
                        primaryActionLabelString,
                        primaryActionLabelRes,
                        primaryActionLabelAnnotatedString,
                        primaryActionLabelResData,
                    )

                    if (primaryActionLabel != null && primaryAction != null) {
                        ItmTextButton(
                            labelAnnotatedString = primaryActionLabel,
                            onClick = primaryAction,
                        )
                    }
                }
            }
        }
    }
}
