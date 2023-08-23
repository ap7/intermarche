package com.intermarche.moninter.ui.product.gondola

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering.END_CAPS_SUMMARY
import com.intermarche.moninter.ui.product.productcell.ProductItemViewCompose
import com.intermarche.moninter.ui.shared.viewmodel.ProductItemViewModel

@Composable
fun ProductEndCapComposeBloc(productModel: ProductItemViewModel, onClick: () -> Unit = {}) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(ItmColors.purple50)
            .padding(horizontal = 8.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SubtitleB(labelRes = R.string.product_list_shelves_endcap_bloc_title)
        ItmCard(modifier = Modifier.fillMaxWidth(), withElevation = true, onClick = onClick) {
            Column(Modifier.background(color = ItmColors.white)) {
                ProductItemViewCompose(
                    productItemViewModel = productModel,
                    cellProductCartRendering = END_CAPS_SUMMARY,
                )
                Spacer(modifier = Modifier.size(16.dp))
                Icon(
                    modifier = Modifier
                        .size(24.dp)
                        .background(color = ItmColors.purple500, shape = CircleShape)
                        .align(Alignment.CenterHorizontally),
                    painter = painterResource(id = R.drawable.ic_arrow_down),
                    contentDescription = null,
                    tint = ItmColors.white,
                )
                Spacer(modifier = Modifier.size(8.dp))
            }
        }
    }
}
