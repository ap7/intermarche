package com.intermarche.moninter.ui.account.management.offline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.credentials.LoginWithAppleButton
import com.intermarche.moninter.ui.account.signup.credentials.LoginWithGoogleButton
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonBlack
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.splash.view.LoginProvider

@Composable
fun OfflineScreenCompose(
    providers: List<LoginProvider>,
    onUserAction: (OfflineScreenActions) -> Unit,
) {
    MonInterTheme {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .height(IntrinsicSize.Max),
        ) {
            WaysOfLoginSectionCompose(
                modifier = Modifier
                    .weight(1f)
                    .padding(24.dp),
                providers = providers,
            ) {
                onUserAction(it)
            }
            CreateAccountSectionCompose {
                onUserAction(it)
            }
        }
    }
}

@Composable
fun WaysOfLoginSectionCompose(
    providers: List<LoginProvider>,
    modifier: Modifier = Modifier,
    onClick: (OfflineScreenActions) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        TextTitle2(
            labelRes = R.string.offline_screen_connect_with_social_account_title,
        )
        Spacer(modifier = Modifier.height(48.dp))
        providers.forEach {
            when (it) {
                is LoginProvider.Google -> {
                    LoginWithGoogleButton(
                        onClick = { onClick(OfflineScreenActions.ConnectWithGoogle) },
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                is LoginProvider.Apple -> {
                    LoginWithAppleButton(
                        onClick = { onClick(OfflineScreenActions.ConnectWithApple) },
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                is LoginProvider.ITM -> {
                    LoginWithEmailButton(onClick = {
                        onClick(OfflineScreenActions.ConnectWithEmail)
                    })
                }
            }
        }
    }
}

@Composable
fun LoginWithEmailButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    SecondaryOutlinedButtonBlack(
        label = stringResource(id = R.string.offline_screen_connect_with_email),
        iconRes = R.drawable.ic_mail,
        ignoreDrawableTint = true,
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun CreateAccountSectionCompose(
    modifier: Modifier = Modifier,
    onClick: (OfflineScreenActions) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .background(ItmColors.grey900)
            .padding(horizontal = 24.dp, vertical = 40.dp),
    ) {
        SubtitleB(
            labelRes = R.string.offline_screen_signup_title,
            color = ItmColors.white,
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextContentMR(
            labelRes = R.string.offline_screen_signup_description,
            color = ItmColors.white,
            modifier = Modifier.align(CenterHorizontally),
        )
        Spacer(modifier = Modifier.height(32.dp))
        SecondaryOutlinedButtonBlack(
            label = stringResource(id = R.string.offline_screen_signup_button),
            isLarge = true,
            isTransparentContainer = false,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onClick(OfflineScreenActions.CreateAccount)
            },
        )
    }
}

sealed class OfflineScreenActions {
    object ConnectWithApple : OfflineScreenActions()
    object ConnectWithGoogle : OfflineScreenActions()
    object ConnectWithEmail : OfflineScreenActions()
    object CreateAccount : OfflineScreenActions()
}

@Composable
@Preview
private fun OfflineScreenComposePreview() {
    OfflineScreenCompose(
        providers = listOf(
            LoginProvider.Google(isActivated = true),
            LoginProvider.Apple(isActivated = true),
            LoginProvider.ITM(),
        ),
        {},
    )
}
