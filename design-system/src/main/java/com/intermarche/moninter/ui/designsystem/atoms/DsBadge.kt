package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize.Min
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.design_system.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder.StringData
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString

// This is the base DS atom Badge(used only on the TG text.)
@Composable
fun ItmBadge(
    modifier: Modifier = Modifier,
    labelResData: LabelHolder? = null,
    textStyle: TextStyle = ItmTextStyles.dsBadgeTextStyle,
) {
    Box(
        modifier = Modifier.height(Min),
        contentAlignment = Alignment.Center,
    ) {
        val texSize = with(LocalDensity.current) {
            textStyle.fontSize.toDp()
        }
        Text(
            text = toAnnotatedString(labelResData = labelResData),
            style = textStyle,
            modifier = modifier
                .padding(horizontal = texSize / 2)
                .background(ItmColors.purple500)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            textAlign = TextAlign.Center,

        )
        Image(
            painter = painterResource(id = R.drawable.badge_background_left_flag),
            contentDescription = null,
            modifier = Modifier
                .fillMaxHeight()
                .align(Alignment.CenterStart),
            contentScale = ContentScale.FillHeight,
        )

        Image(
            painter = painterResource(id = R.drawable.badge_background_right_flag),
            contentDescription = null,
            modifier = Modifier
                .fillMaxHeight()
                .align(Alignment.CenterEnd),
            contentScale = ContentScale.FillHeight,
        )
    }
}

@Preview
@Composable
fun BadgePreview() {
    MonInterTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            ItmBadge(labelResData = StringData("Test Label"))
            Spacer(modifier = Modifier.size(16.dp))
            ItmBadge(labelResData = StringData("Large Test Label"))
            Spacer(modifier = Modifier.size(16.dp))
            ItmBadge(
                labelResData = StringData("Test Label"),
                textStyle = ItmTextStyles.contentMB,
            )
            Spacer(modifier = Modifier.size(16.dp))
            ItmBadge(
                labelResData = StringData("Large Test Label"),
                textStyle = ItmTextStyles.contentSB,
            )
        }
    }
}
