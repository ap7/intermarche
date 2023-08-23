package com.intermarche.moninter.ui.designsystem.organisms.topappbar

import androidx.annotation.DrawableRes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.ItmAppBarStyles.badgeStyle

object ItmAppBarStyles {
    val badgeStyle = TextStyle(
        fontFamily = intermarcheFont,
        fontWeight = FontWeight.Bold,
        fontSize = 8.sp,
        lineHeight = 10.sp,
    )
}

data class CartSummaryUiState(
    @DrawableRes val cartIcon: Int = R.drawable.ic_cart_summary_filled,
    val badgeText: String = "",
    val amount: String = "",
)

@Composable
fun CartComposeWithBadge(
    modifier: Modifier = Modifier,
    cartState: CartSummaryUiState,
    onCartClickListener: () -> Unit,
) {
    Column(
        modifier = modifier
            .clickable(
                indication = rememberRipple(bounded = false),
                interactionSource = remember { MutableInteractionSource() },
                onClick = onCartClickListener,
            )
            .padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CartIconWithBadgeBloc(badgeText = cartState.badgeText, iconRes = cartState.cartIcon)
        val (text, style) = if (cartState.amount.isNotBlank()) {
            cartState.amount to ItmTextStyles.contentSB
        } else {
            stringResource(id = R.string.shopping_cart_summary_empty) to ItmTextStyles.contentSR
        }
        Text(text = text, style = style, textAlign = TextAlign.Center)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartIconWithBadgeBloc(
    modifier: Modifier = Modifier,
    badgeText: String = "",
    @DrawableRes iconRes: Int = R.drawable.ic_cart_summary_filled,
) {
    Box(
        modifier = modifier.wrapContentSize(),
    ) {
        Icon(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = 8.dp)
                .size(24.dp),
            painter = painterResource(id = iconRes),
            tint = ItmColors.grey900,
            contentDescription = null,
        )
        if (badgeText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .wrapContentSize()
                    .align(Alignment.BottomEnd)
                    .padding(start = 18.dp, bottom = 8.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        color = Color.White,
                        shape = CircleShape,
                    ),
            ) {
                Badge(
                    modifier = Modifier.padding(2.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = ItmColors.white,
                ) {
                    Text(
                        text = badgeText,
                        style = badgeStyle,
                        modifier = Modifier
                            .align(Alignment.CenterVertically)
                            .padding(2.dp),
                    )
                }
            }
        }
    }
}
