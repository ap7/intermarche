package com.intermarche.moninter.ui.cart.advertising

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.product.productcell.CartCellProduct
import com.intermarche.moninter.ui.product.productcell.CellProductActions

private const val IMAGE_ASPECT_RATIO = 375f / 221f

@Composable
fun TensionCartBanner(
    viewModel: TensionCartViewModel,
    listener: (CellProductActions, ShoppingCart.Item) -> Unit,
    modifier: Modifier = Modifier
) {
    viewModel.state.collectAsState().value?.let {
        val backgroundColor = Color(it.backgroundColor)
        Column(
            modifier = modifier.background(color = backgroundColor),
        ) {
            LoadImage(
                imageUrl = it.backgroundUrl,
                contentScale = ContentScale.Fit,

                modifier = Modifier.fillMaxWidth()
                    .aspectRatio(IMAGE_ASPECT_RATIO),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .height(IntrinsicSize.Max)
                    .padding(horizontal = 8.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                it.items.forEach() {
                    // TODO use CellProduct from shelf.
                    CartCellProduct(
                        item = it,
                        listener = listener,
                        modifier = Modifier.width(300.dp)
                    )
                }
            }
        }
    }
}
