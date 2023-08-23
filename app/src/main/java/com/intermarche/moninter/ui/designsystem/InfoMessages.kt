package com.intermarche.moninter.ui.designsystem

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString

// defaut icon : = R.drawable.ic_warning_closed_rayon
@Composable
fun InfoCard(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    modifier: Modifier = Modifier,
    iconRes: Int,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = ItmColors.orange50,
        border = BorderStroke(1.dp, ItmColors.warningColor),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(vertical = 8.dp, horizontal = 16.dp),
        ) {
            Icon(
                painterResource(iconRes),
                contentDescription = null,
                tint = ItmColors.warningColor,
                modifier = Modifier.padding(end = 16.dp),
            )
            TextContentSR(
                labelString = labelString,
                labelRes = labelRes,
                labelAnnotatedString = labelAnnotatedString,
                labelResData = labelResData,
                color = ItmColors.defaultTextColor,
            )
        }
    }
}

@Composable
fun InfoHeader(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ItmColors.orange50)
            .padding(16.dp),
    ) {
        Icon(
            painterResource(id = R.drawable.ic_info),
            contentDescription = null,
            tint = ItmColors.defaultTextColor,
            modifier = Modifier
                .height(16.dp)
                .width(16.dp)
                .padding(end = 8.dp),
        )
        Text(
            toAnnotatedString(labelString, labelRes, labelAnnotatedString, labelResData),
            color = ItmColors.defaultTextColor,
            lineHeight = 18.sp,
            fontSize = 13.sp,
            fontFamily = opensansFont,
            fontWeight = FontWeight.Normal,
        )
    }
}
