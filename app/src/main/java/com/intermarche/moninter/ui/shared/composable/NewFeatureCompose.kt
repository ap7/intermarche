package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R.color
import com.intermarche.moninter.R.string

@Composable
fun NewFeatureCompose(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(
                colorResource(id = color.red_itm),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = stringResource(id = string.new_feature_section_title),
            fontSize = 13.sp,
            fontFamily = boldOpen,
            color = colorResource(id = color.white)
        )
    }
}

@Preview
@Composable
fun PreviewNewFeatureCompose() {
    MonInterTheme {
        NewFeatureCompose()
    }
}
