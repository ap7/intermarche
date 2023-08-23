package com.intermarche.moninter.ui.checkout.drive24.cumbersome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmTextButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.product.productcell.CellProductReadOnly

@Composable
fun CumbersomeView(
    cumbersomeProducts: List<ShoppingCart.Item>,
    totalProductCount: Int,
    onClickDeleteAll: () -> Unit,
) {
    // Use a column instead of a LazyColumn to have appbar_scrolling_view_behavior
    // and we don't expect a lot of product here.
    Column {
        CumbersomeHeader(
            cumbersomeProductsCount = cumbersomeProducts.size,
            totalProductCount = totalProductCount,
            onClickDeleteAll = onClickDeleteAll,
        )

        cumbersomeProducts.forEach { cartItem ->
            CellProductReadOnly(item = cartItem)
            ItmDivider()
        }
    }
}

@Composable
private fun CumbersomeHeader(
    cumbersomeProductsCount: Int,
    totalProductCount: Int,
    onClickDeleteAll: () -> Unit,
) {
    Column {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .padding(top = 24.dp, bottom = 8.dp),
        ) {
            Image(painter = painterResource(R.drawable.img_cumbersome), null)
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.delivery_drive24_cumbersome_recap_description),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            ItmTextButton(
                labelRes = R.string.delivery_drive24_cumbersome_recap_delete_button,
                onClick = onClickDeleteAll,
            )
        }
        ItmDivider()
        Box(
            modifier = Modifier
                .background(color = ItmColors.grey50)
                .padding(16.dp)
                .fillMaxWidth(),
        ) {
            TextContentSB(
                labelRes = R.string.delivery_drive24_cumbersome_list_header,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            TextContentSR(
                stringResource(
                    id = R.string.delivery_drive24_cumbersome_list_header_count,
                    cumbersomeProductsCount,
                    totalProductCount,
                ),
                color = ItmColors.grey400,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
        ItmDivider()
    }
}
