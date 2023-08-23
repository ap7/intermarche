package com.intermarche.moninter.ui.designsystem.organisms

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.design_system.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.toNullableString

@Composable
fun TopAppBarBack(
    onBack: () -> Unit,
    titleString: String? = null,
    @StringRes titleRes: Int? = null,
    titleAnnotatedString: AnnotatedString? = null,
    titleResData: LabelHolder? = null,
    actionIcon: Int? = null,
    actionContentDescription: Int? = null,
    onClickAction: (() -> Unit)? = null,
) {
    ItmTopAppBar(
        onBack = onBack,
        actions = if (actionIcon != null && onClickAction != null) {
            { ->
                Icon(
                    painter = painterResource(actionIcon),
                    contentDescription = toNullableString(labelRes = actionContentDescription),
                    modifier = Modifier
                        .clickable(onClick = onClickAction)
                        .fillMaxHeight()
                        .padding(horizontal = 12.dp),
                )
            }
        } else {
            { -> }
        },
        content = {
            Text(
                toAnnotatedString(titleString, titleRes, titleAnnotatedString, titleResData),
                style = ItmTextStyles.title1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@Composable
fun TopAppBarSearch(
    onBack: () -> Unit,
    value: String,
    onValueChange: (String) -> Unit,
    hint: Int? = null,
    focusRequester: FocusRequester? = null,
    isLoading: Boolean = false,
) {
    ItmTopAppBar(
        onBack = onBack,
        actions = {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .size(20.dp),
                    color = ItmColors.primary,
                    strokeWidth = 2.dp,
                )
            } else if (value.isNotEmpty()) {
                Icon(
                    painterResource(R.drawable.ic_croix_menu),
                    null,
                    modifier = Modifier
                        .clickable(onClick = { onValueChange("") })
                        .fillMaxHeight()
                        .padding(horizontal = 12.dp),
                )
            }
        },
    ) {
        Box {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = ItmColors.defaultTextColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = opensansFont,
                    lineHeight = 24.sp,
                ),
                singleLine = true,
                cursorBrush = SolidColor(ItmColors.primary),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                modifier = focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier,
            )
            if (value.isEmpty() && hint != null) {
                TextContentLR(labelRes = hint, color = ItmColors.grey600)
            }
        }
    }
}

@Composable
fun TopAppBarWithoutAction(
    titleString: String? = null,
    @StringRes titleRes: Int? = null,
    titleAnnotatedString: AnnotatedString? = null,
    titleResData: LabelHolder? = null,
) {
    ItmTopAppBar(
        content = {
            Text(
                toAnnotatedString(titleString, titleRes, titleAnnotatedString, titleResData),
                style = ItmTextStyles.title1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ItmTopAppBar(
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable () -> Unit,
) {
    TopAppBar(
        title = content,
        navigationIcon = {
            onBack?.let {
                Icon(
                    painterResource(R.drawable.ic_arrow_back),
                    null,
                    modifier = Modifier
                        .clickable(onClick = onBack)
                        .fillMaxHeight()
                        .padding(horizontal = 12.dp),
                )
            }
        },
        actions = actions,
    )
}
