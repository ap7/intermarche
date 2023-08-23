package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors

@Composable
internal fun Loader(
    loaderType: LoaderType,
    color: Color,
    modifier: Modifier,
    withContainer: Boolean = true,
) {
    if (withContainer) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .fillMaxSize()
                .then(modifier),
        ) {
            CircularProgressIndicator(
                color = color,
                strokeWidth = loaderStorkeWidth,
                modifier = Modifier.size(
                    loaderType.size,
                ),
            )
        }
    } else {
        CircularProgressIndicator(
            color = color,
            strokeWidth = loaderStorkeWidth,
            modifier = modifier.size(
                loaderType.size,

            ),
        )
    }
}

@Composable
fun ItmLoaderLarge(
    modifier: Modifier = Modifier,
    withContaner: Boolean = true,
) {
    Loader(LoaderType.LARGE, ItmColors.primary, modifier, withContaner)
}

@Composable
fun ItmLoaderSmall(
    modifier: Modifier = Modifier,
    withContaner: Boolean = true,
) {
    Loader(LoaderType.SMALL, ItmColors.primary, modifier, withContaner)
}

@Composable
fun ItmLoaderWhiteLarge(
    modifier: Modifier = Modifier,
    withContaner: Boolean = true,
) {
    Loader(LoaderType.LARGE, ItmColors.white, modifier, withContaner)
}

@Composable
fun ItmLoaderWhiteSmall(
    modifier: Modifier = Modifier,
    withContaner: Boolean = true,
) {
    Loader(LoaderType.SMALL, ItmColors.white, modifier, withContaner)
}

@Composable
fun ItmLoaderBlackLarge(
    modifier: Modifier = Modifier,
    withContaner: Boolean = true,
) {
    Loader(LoaderType.LARGE, ItmColors.defaultTextColor, modifier, withContaner)
}

@Composable
fun ItmLoaderBlackSmall(
    modifier: Modifier = Modifier,
    withContaner: Boolean = true,
) {
    Loader(LoaderType.SMALL, ItmColors.defaultTextColor, modifier, withContaner)
}

internal enum class LoaderType(val size: Dp) {
    SMALL(24.dp), LARGE(64.dp)
}

internal val loaderStorkeWidth = 2.dp
