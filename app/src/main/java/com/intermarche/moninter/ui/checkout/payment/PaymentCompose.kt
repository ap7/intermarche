package com.intermarche.moninter.ui.checkout.payment

import android.view.View
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.cart.view.CheckoutFooter
import com.intermarche.moninter.ui.cart.view.StockChangedDialog
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialogCustomContent
import com.intermarche.moninter.ui.designsystem.utils.DialogUIState
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString

@Composable
fun PaymentScreen(
    state: PaymentViewModel.PaymentUIState,
    bottomSheetBehaviour: BottomSheetBehavior<View>,
    dismissErrorStockChanged: () -> Unit,
) {
    CheckoutFooter(
        state = state.footerUiState,
        bottomSheetBehaviour = bottomSheetBehaviour,
    )
    state.apply {
        errorPaymentFallback?.let {
            PaymentFallbackDialog(error = it)
        } ?: error?.let {
            ItmDialog(it)
        } ?: errorStockChangedItems?.let {
            StockChangedDialog(it, dismissErrorStockChanged)
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun PaymentFallbackDialog(
    error: DialogUIState,
) {
    error.apply {
        ItmDialogCustomContent(
            onDismissRequest = onDismissRequest,
            iconRes = R.drawable.img_warning_connect,
            primaryAction = null,
            content = {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                ) {
                    TextTitle2(
                        labelRes = R.string.payment_online_error_fallback_title,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                    TextContentMR(
                        labelString = error.messageString,
                        labelRes = error.messageRes,
                        labelAnnotatedString = error.messageAnnotatedString,
                        labelResData = error.messageResData,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                    ItmFilledButton(
                        labelString = primaryActionLabelString,
                        labelRes = primaryActionLabelRes,
                        labelAnnotatedString = primaryActionLabelAnnotatedString,
                        labelResData = primaryActionLabelResData,
                        onClick = primaryAction,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                    )
                    val secondaryLabel = toNullableAnnotatedString(
                        secondaryActionLabelString,
                        secondaryActionLabelRes,
                        secondaryActionLabelAnnotatedString,
                        secondaryActionLabelResData,
                    )
                    if (secondaryLabel != null && secondaryAction != null) {
                        ItmTextButton(
                            labelAnnotatedString = secondaryLabel,
                            onClick = secondaryAction!!,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                        )
                    }
                    formatSupportErrorCode()?.let {
                        Text(
                            stringResource(id = R.string.dialog_error_support_code, it),
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 10.sp,
                            color = ItmColors.grey400,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            },
        )
    }
}

@Composable
fun PaymentMeansIllustration(modifier: Modifier = Modifier, @DrawableRes icons: List<Int>) {
    LazyRow(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = spacedBy(4.dp),
    ) {
        items(icons) {
            Image(painter = painterResource(id = it), contentDescription = "Payment Icon")
        }
    }
}
