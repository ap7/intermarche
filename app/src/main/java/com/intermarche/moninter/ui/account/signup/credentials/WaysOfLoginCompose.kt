package com.intermarche.moninter.ui.account.signup.credentials

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonBlack
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.splash.view.LoginProvider

@Composable
fun WaysOfLoginCompose(
    modifier: Modifier = Modifier,
    providers: List<LoginProvider>,
    onLoginWithProviderClick: (LoginProvider) -> Unit,
) {
    MonInterTheme {
        Column(
            modifier.fillMaxWidth()
                .wrapContentHeight(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            providers.forEach {
                if (it is LoginProvider.Google) {
                    LoginWithGoogleButton {
                        onLoginWithProviderClick.invoke(it)
                    }
                } else if (it is LoginProvider.Apple) {
                    LoginWithAppleButton {
                        onLoginWithProviderClick.invoke(it)
                    }
                }
            }
            DividerWithWordingCompose(
                R.string.or,
            )
        }
    }
}

@Composable
fun LoginWithGoogleButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    SecondaryOutlinedButtonBlack(
        label = stringResource(id = R.string.signup_account_creation_with_google),
        iconRes = R.drawable.ic_google_logo,
        ignoreDrawableTint = true,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun LoginWithAppleButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    SecondaryOutlinedButtonBlack(
        label = stringResource(id = R.string.signup_account_creation_with_apple),
        iconRes = R.drawable.ic_apple_logo,
        ignoreDrawableTint = true,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun DividerWithWordingCompose(
    labelRes: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(color = ItmColors.outline),
        )
        SubtitleB(
            labelRes = labelRes,
            modifier = Modifier.padding(horizontal = 16.dp),
            textAlign = TextAlign.Center,
        )
        Box(
            Modifier
                .weight(1f)
                .height(1.dp)
                .background(color = ItmColors.outline),
        )
    }
}

@Preview
@Composable
private fun DividerWithWordingPreview() {
    MonInterTheme {
        Column(Modifier.fillMaxWidth()) {
            WaysOfLoginCompose(
                Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 0.dp),
                listOf(
                    LoginProvider.Google(isActivated = true),
                    LoginProvider.Apple(isActivated = true),
                ),
                {},
            )
        }
    }
}
