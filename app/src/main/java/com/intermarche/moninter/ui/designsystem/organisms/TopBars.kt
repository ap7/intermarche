package com.intermarche.moninter.ui.designsystem.organisms

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont

@Composable
fun TopAppBarBack(
    onBack: () -> Unit,
    title: String
) {
    TopAppBarBack(
        onBack = onBack,
    ) { Text(title, overflow = TextOverflow.Ellipsis) }
}

@Composable
fun TopAppBarBack(
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    TopAppBar(
        title = content,
        navigationIcon = {
            Icon(
                painterResource(R.drawable.ic_arrow_back), null,
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(16.dp)
            )
        },
        backgroundColor = ItmColors.white
    )
}

@Composable
fun TopAppBarSearch(
    onBack: () -> Unit,
    value: String,
    onValueChange: (String) -> Unit,
    hint: Any? = null,
    focusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    TopAppBarBack(onBack = onBack) {
        Box {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = ItmColors.grey900,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = opensansFont,
                    lineHeight = 24.sp
                ),
                maxLines = 1,
                cursorBrush = SolidColor(ItmColors.red500),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                modifier = focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier
            )
            if (value.isEmpty() && hint != null) {
                TextContentLR(hint, color = ItmColors.grey600)
            }
        }
    }
}
