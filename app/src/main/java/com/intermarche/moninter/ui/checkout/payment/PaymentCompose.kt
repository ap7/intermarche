package com.intermarche.moninter.ui.checkout.payment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.PrimaryButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryButton
import com.intermarche.moninter.ui.designsystem.foundations.BodyText
import com.intermarche.moninter.ui.designsystem.foundations.H4
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialogCustomContent
import com.intermarche.moninter.ui.designsystem.utils.DP_16

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PaymentFallbackDialog(
    primaryAction: () -> Unit,
    secondaryAction: () -> Unit,
    dismiss: () -> Unit,
    supportErrorCode: String? = null
) {
    ItmDialogCustomContent(
        onDismissRequest = dismiss,
        iconRes = R.drawable.img_warning_connect,
        primaryActionLabel = null,
        primaryAction = null,
        content = {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                H4(
                    R.string.payment_online_error_fallback_title,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = DP_16)
                )
                BodyText(
                    R.string.payment_online_error_fallback_msg,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = DP_16)
                )
                PrimaryButton(
                    label = R.string.payment_online_error_fallback_cta,
                    onClick = {
                        dismiss()
                        primaryAction()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                )
                SecondaryButton(
                    label = R.string.payment_online_error_fallback_retry_cta,
                    onClick = {
                        dismiss()
                        secondaryAction()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                )
                supportErrorCode?.let {
                    Text(
                        stringResource(id = R.string.dialog_error_support_code, it),
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp,
                        color = ItmColors.grey400,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    )
}
