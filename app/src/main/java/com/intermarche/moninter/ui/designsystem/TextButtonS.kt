package com.intermarche.moninter.ui.designsystem

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import com.intermarche.moninter.ui.designsystem.atoms.buttonShape
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString

@Suppress("MagicNumber")
@Composable
fun TextButtonS(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    modifier: Modifier = Modifier,
    textColor: Color = ItmColors.defaultTextColor,
    onClick: () -> Unit,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    enabled: Boolean = true,
) {
    TextButton(
        modifier = modifier.then(Modifier.alpha(if (enabled) 1F else 0.5F)),
        onClick = onClick,
        contentPadding = contentPadding,
        enabled = enabled,
        shape = buttonShape,
        colors = ButtonDefaults.textButtonColors(
            contentColor = Color.Transparent,
        ),

    ) {
        Text(
            style = ItmTextStyles.buttonS,
            text = toAnnotatedString(labelString, labelRes, labelAnnotatedString, labelResData),
            color = textColor,
        )
    }
}
