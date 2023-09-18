package com.intermarche.moninter.ui.home.v3.homepromotion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.store.shop.defaultList.ConsumerPromotionProductListScreen
import com.intermarche.moninter.ui.store.shop.defaultList.ProductListData

@Composable
fun ConsumerPromotionProductBottomSheetContent(
    subTitle: LabelHolder,
    data: ProductListData,
    listener: (CellProductActions, CellProductModel) -> Unit = { _, _ -> },
    onClickUsualProduct: () -> Unit = {},
    onClickPromotionShop: () -> Unit = {},
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .padding(vertical = 16.dp)
                .align(Alignment.CenterHorizontally)
                .requiredSize(width = 32.dp, height = 4.dp)
                .background(color = ItmColors.outline, shape = CircleShape),
        )

        SubtitleB(
            labelResData = subTitle,
        )

        TextContentSR(
            modifier = Modifier.padding(bottom = 16.dp),
            labelString = stringResource(id = R.string.home_secondary_message_connected_user),
        )

        ItmDivider()
        ConsumerPromotionProductListScreen(
            modifier = Modifier
                .background(ItmColors.white),
            list = data.list,
            shoppingListAllowed = data.isUserSignIn,
            isAlcoholPresent = data.isPresentAlcoholProduct,
            listener = listener,
            onClickUsualProduct = onClickUsualProduct,
            onClickPromotionShop = onClickPromotionShop,
        )
    }
}
