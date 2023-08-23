package com.intermarche.moninter.ui.account.activation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.SecondaryOutlinedButtonBlack
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextDisplay
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont

@Composable
fun EmailActivationScreenCompose(
    confirmationScreenUi: State<ConfirmationScreenUi>,
    event: (UiConfirmationScreenInteraction) -> Unit,
) {
    val state = confirmationScreenUi.value
    if (state.isLoading) {
        ItmLoaderLarge()
    }
    state.template?.let {
        ConfirmationTemplateCompose(
            it,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            event = event,
        )
    }
}

@Composable
fun ConfirmationTemplateCompose(
    template: UiTemplate,
    event: (UiConfirmationScreenInteraction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(88.dp))
            TextDisplay(
                labelString = template.title,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(24.dp))
            template.descriptionSection?.message?.let {
                TextContentMR(
                    labelString = it,
                    modifier = Modifier.clickable(
                        enabled = template.descriptionSection.interaction != null,
                        onClick = {
                            template.descriptionSection.interaction?.let {
                                event(it)
                            }
                        },
                    ),
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
            template.descriptionSection?.annotatedMessage?.let {
                TextContentMR(
                    labelAnnotatedString = it,
                    modifier = Modifier.clickable(
                        enabled = template.descriptionSection.interaction != null,
                        onClick = {
                            template.descriptionSection.interaction?.let {
                                event(it)
                            }
                        },
                    ),
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
            template.errorSection?.let {
                ErrorSectionCompose(it, event = event)
                Spacer(modifier = Modifier.height(24.dp))
            }
            ItmFilledButton(
                labelString = template.primaryButton.title,
                isLarge = true,
                onClick = {
                    event(template.primaryButton.interaction)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            )
            template.secondaryButton?.let {
                Spacer(modifier = Modifier.height(8.dp))
                SecondaryOutlinedButtonBlack(
                    label = it.title,
                    isLarge = true,
                    onClick = {
                        event(it.interaction)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                )
            }
        }
        if (!template.indicationMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(24.dp))
            TextContentSR(
                labelString = template.indicationMessage,
                color = ItmColors.grey600,
            )
        }
    }
}

@Composable
fun ErrorSectionCompose(
    errorSection: ErrorSection,
    event: (UiConfirmationScreenInteraction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ItmColors.orange50)
            .padding(16.dp),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_warning_icon),
            tint = Color.Unspecified,
            contentDescription = null,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            TextContentMB(labelString = errorSection.title)
            Spacer(modifier = Modifier.height(8.dp))
            TextContentMR(
                labelString = errorSection.message,
                labelAnnotatedString = errorSection.annotatedMessage,
                modifier = Modifier.clickable(
                    enabled = errorSection.interaction != null,
                    onClick = {
                        errorSection.interaction?.let {
                            event(it)
                        }
                    },
                ),
            )
        }
    }
}

@Preview
@Composable
private fun ErrorSectionComposePreview() {
    MonInterTheme {
        ErrorSectionCompose(
            errorSection = ErrorSection(
                title = "Nous n’avons pas pu associer votre carte de fidélité à votre compte.",
                annotatedMessage = buildAnnotatedString {
                    append(
                        "Le numéro de carte est invalide. Merci de réessayer plus tard " +
                            "depuis votre compte. En cas de difficultés," +
                            " contactez le service client.",
                    )
                    addStyle(
                        SpanStyle(
                            color = ItmColors.primary,
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Bold,
                        ),
                        start = 106,
                        end = 133,
                    )
                },
            ),
            event = {},
            Modifier.padding(16.dp),
        )
    }
}
