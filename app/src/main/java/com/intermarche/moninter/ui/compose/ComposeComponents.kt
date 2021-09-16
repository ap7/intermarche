package com.intermarche.moninter.ui.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.DP_12
import com.intermarche.moninter.utils.DP_16
import com.intermarche.moninter.utils.DP_2
import com.intermarche.moninter.utils.RegularOpen

@Composable
fun HorizontalLoadingBar() {
    Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .height(DP_2)
    ) {
        LinearProgressIndicator(
                color = colorResource(id = R.color.accent),
                modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun EmptyState(wordingRef: Int = R.string.product_scan_not_found, imageRef: Int = R.drawable.img_no_product) {
    Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .background(colorResource(id = R.color.background_grey))
                    .padding(vertical = DP_12, horizontal = DP_12)
    ) {
        Image(
                painter = painterResource(id = imageRef),
                contentDescription = ""
        )
        Spacer(modifier = Modifier.height(DP_16))
        Text(
                text = stringResource(id = wordingRef),
                fontFamily = RegularOpen,
                fontSize = 13.sp

        )
        Spacer(modifier = Modifier.height(DP_16))
    }
}
