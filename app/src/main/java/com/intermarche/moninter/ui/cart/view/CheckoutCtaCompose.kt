package com.intermarche.moninter.ui.cart.view

import android.view.View
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.spacedBy
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.checkout.delivery.CheckoutFooterUiState
import com.intermarche.moninter.ui.designsystem.DashedDivider
import com.intermarche.moninter.ui.designsystem.PricingDetailRow
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState.Companion.buildOfferableAmount
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState.Companion.computeAmountColor
import com.intermarche.moninter.ui.designsystem.PricingDetailRowUiState.Companion.computeOfferableAmountColor
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.utils.behavior.toggleExpand
import com.intermarche.moninter.utils.PriceFormatter

fun buildBottomSheetExpandedState(bottomSheetBehaviour: BottomSheetBehavior<*>): MutableState<Boolean> {
    val isExpanded = mutableStateOf(false)
    bottomSheetBehaviour.addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
        override fun onStateChanged(bottomSheet: View, newState: Int) {
            isExpanded.value = when (newState) {
                BottomSheetBehavior.STATE_EXPANDED,
                BottomSheetBehavior.STATE_HALF_EXPANDED,
                -> true
                else -> false
            }
        }

        override fun onSlide(bottomSheet: View, slideOffset: Float) = Unit
    })

    return isExpanded
}

@Composable
fun CheckoutFooter(
    state: CheckoutFooterUiState,
    bottomSheetBehaviour: BottomSheetBehavior<*>,
    modifier: Modifier = Modifier,
) {
    val isExpanded = remember { buildBottomSheetExpandedState(bottomSheetBehaviour) }
    Column(modifier = Modifier.background(ItmColors.grey50)) {
        CheckoutFooter(
            state = state,
            isExpanded = isExpanded.value,
            onToggleExpand = bottomSheetBehaviour::toggleExpand,
            columnScope = this,
        )
    }
}

@Suppress("NestedBlockDepth")
@Composable
fun CheckoutFooter(
    state: CheckoutFooterUiState,
    isExpanded: Boolean,
    onToggleExpand: (Boolean) -> Unit,
    columnScope: ColumnScope,
) {
    state.apply {
        columnScope.apply {
            CartFooterHead(
                price = balance,
                isPaymentStep = isPaymentStep,
                actionLabel = actionLabelRes,
                isLoading = isLoading,
                enabled = enabled,
                onClick = onClick,
                isExpanded = isExpanded,
                onToggleExpand = onToggleExpand,
            )
            TotalCostRow(itemsCount = itemsCount, amount = total)
            preparationCost?.let { OfferableCostRow(R.string.checkout_footer_preparationcost, it) }
            shippingCost?.let { OfferableCostRow(R.string.checkout_footer_shippingcost, it) }
            housingCost?.let { CartFooterRow(R.string.checkout_footer_hoosingcost, it) }
            volumeCost?.let { CartFooterRow(R.string.checkout_footer_volumecost, it) }
            if (isPaymentStep) {
                vouchers?.let { CartFooterRow(R.string.checkout_footer_voucher, it) }
                discount?.let { CartFooterRow(R.string.checkout_footer_discount, it) }
                cashback?.let { CartFooterRow(R.string.checkout_footer_cashback, it) }
            }
            savings?.let { CartFooterRow(R.string.checkout_footer_savings, it) }

            Row(
                horizontalArrangement = spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 16.dp)
                    .padding(horizontal = 16.dp),
            ) {
                TextContentLB(labelRes = R.string.checkout_footer_total_expanded)
                TextContentSR(
                    labelRes = R.string.checkout_footer_include_tva,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
                DashedDivider(
                    Modifier
                        .weight(1f)
                        .padding(bottom = 5.dp),
                )
                TextContentLB(PriceFormatter.itmPriceFormat(price = balance))
            }
        }
    }
}

@Composable
internal fun CartFooterHead(
    price: Double,
    isPaymentStep: Boolean,
    actionLabel: Int,
    isLoading: Boolean,
    isExpanded: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    onToggleExpand: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(72.dp)
            .padding(top = 8.dp, bottom = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = spacedBy(8.dp),
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp, end = 8.dp),

        ) {
            IconButton(
                onClick = { onToggleExpand(!isExpanded) },
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    painterResource(
                        if (isExpanded) {
                            com.intermarche.moninter.design_system.R.drawable.ic_chevron_up
                        } else {
                            com.intermarche.moninter.design_system.R.drawable.ic_chevron_down
                        },
                    ),
                    null,
                    modifier = Modifier.size(32.dp),
                )
            }
            Column {
                TextContentSB(
                    labelRes = if (isPaymentStep) {
                        R.string.checkout_footer_total_to_pay
                    } else {
                        R.string.checkout_footer_subtotal
                    },
                )
                Text(
                    PriceFormatter.itmPriceFormat(price = price),
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 27.sp,
                )
            }
        }
        ItmFilledButton(
            labelRes = actionLabel,
            onClick = onClick,
            modifier = Modifier
                .height(48.dp)
                .weight(1f)
                .padding(end = 16.dp),
            enabled = enabled,
            isLoading = isLoading,
            isLarge = true,
            withAutoSize = true,
        )
    }
}

@Composable
internal fun TotalCostRow(
    itemsCount: Int,
    amount: Double,
) {
    PricingDetailRow(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp),
        state = PricingDetailRowUiState(
            label = stringRes(R.string.checkout_footer_items_count, itemsCount),
            amount = LabelHolder.StringData(PriceFormatter.itmPriceFormat(price = amount)),
            amountColor = ItmColors.defaultTextColor,
        ),
    )
}

@Composable
internal fun OfferableCostRow(
    @StringRes labelRes: Int,
    amount: Double,
) {
    PricingDetailRow(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp),
        state = PricingDetailRowUiState(
            label = stringRes(labelRes),
            amount = buildOfferableAmount(amount),
            amountColor = computeOfferableAmountColor(amount),
        ),
    )
}

@Composable
internal fun CartFooterRow(
    @StringRes labelRes: Int,
    amount: Double,
    modifier: Modifier = Modifier,
) {
    PricingDetailRow(
        modifier = modifier
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp),
        state = PricingDetailRowUiState(
            label = stringRes(labelRes),
            amount = LabelHolder.StringData(PriceFormatter.itmPriceFormat(price = amount)),
            amountColor = computeAmountColor(amount),
        ),
    )
}
