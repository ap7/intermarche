package com.intermarche.moninter.ui.checkout.payment

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.composable.BodyText
import com.intermarche.moninter.ui.shared.composable.DP_16
import com.intermarche.moninter.ui.shared.composable.H4
import com.intermarche.moninter.ui.shared.composable.ItmColors
import com.intermarche.moninter.ui.shared.composable.PrimaryButton
import com.intermarche.moninter.ui.shared.composable.SecondaryButton

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PaymentFallbackDialog(
    dialogState: MutableState<Boolean>,
    primaryAction: () -> Unit,
    secondaryAction: () -> Unit
) {

    val dismiss = { dialogState.value = false }

    if (dialogState.value) {
        Dialog(
            onDismissRequest = dismiss,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
                securePolicy = SecureFlagPolicy.Inherit,
                usePlatformDefaultWidth = true
            )
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = ItmColors.white, shape = RoundedCornerShape(4.dp))
                    .padding(vertical = 24.dp, horizontal = 24.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_warning_connect),
                    contentDescription = ""
                )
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
            }
        }
    }
}
