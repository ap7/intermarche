package com.intermarche.moninter.ui.account.management.smartconso.form.recap

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Divider
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmSwitch
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.outline
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.smartconsoDesignSystem.InnitColors
import com.intermarche.moninter.ui.smartconsoDesignSystem.SmartConsoTheme

@Composable
fun ConsoMieuxRecapActivity(
    viewModel: ConsoMieuxRecapViewModel,
    listener: (action: RecapPrefsActions) -> Unit,
) {
    val uiState = viewModel.recapUiState.collectAsStateWithLifecycle()

    ConsoMieuxRecapScreen(uiState.value, listener)
}

@Composable
fun ConsoMieuxRecapScreen(
    uiState: ConsoMieuxRecapUiState,
    listener: (action: RecapPrefsActions) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey),
    ) {
        Column(
            verticalArrangement = Arrangement.Absolute.spacedBy(16.dp),
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxSize(),
        ) {
            Box(modifier = Modifier.height(140.dp)) {
                Image(
                    painterResource(R.drawable.img_consomieux_prefs),
                    null,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxSize(),
                )
                if (uiState.currentStep == ConsoMieuxRecapStep.IN_PROGRESS) {
                    ItmCard(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp),
                        false,
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                TextTitle1(
                                    stringResource(
                                        id = R.string.score_form_step_title,
                                        uiState.questionsAnswered.toString(),
                                        uiState.questionsMax.toString(),
                                    ),
                                    modifier = Modifier.weight(1f),
                                )
                                ItmCard(Modifier.weight(1f), false) {
                                    LinearProgressIndicator(
                                        progress = uiState.stepProgression,
                                        color = InnitColors.extInnit,
                                        modifier = Modifier
                                            .height(8.dp)
                                            .fillMaxWidth(),
                                    )
                                }
                            }
                            TextContentLR(
                                stringResource(R.string.questionnaire_fill_incentive),
                                color = InnitColors.extInnit,
                            )
                        }
                    }
                } else {
                    val wording = if (uiState.currentStep == ConsoMieuxRecapStep.ZERO) {
                        stringResource(R.string.questionnaire_start_title)
                    } else {
                        stringResource(R.string.questionnaire_end_title)
                    }
                    Text(
                        wording,
                        style = ItmTextStyles.title1,
                        color = white,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 64.dp)
                            .align(Alignment.Center),
                    )
                }
            }
            ItmCard(modifier = Modifier.padding(24.dp), withElevation = false) {
                Text(
                    stringResource(id = R.string.consomieux_recap_title),
                    style = ItmTextStyles.title2,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                )
                Column(
                    verticalArrangement = Arrangement.Absolute.spacedBy(16.dp),
                ) {
                    RecapBulletPointExplanation.values().forEachIndexed { index, recap ->
                        ConsoMieuxRecapExplanationText(
                            (index + 1).toString(),
                            stringResource(recap.boldText),
                            stringResource(recap.regularText),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
            ConsoMieuxRecapLinkText(
                stringResource(R.string.consomieux_recap_faq),
                RecapPrefsActions.ClickFAQ,
                listener,
            )
            ConsoMieuxRecapLinkText(
                stringResource(R.string.consomieux_recap_cgu),
                RecapPrefsActions.ClickCGU,
                listener,
            )
            ConsoMieuxRecapLinkText(
                stringResource(R.string.consomieux_recap_cookies),
                RecapPrefsActions.ClickCookies,
                listener,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            ) {
                TextContentSR(
                    stringResource(id = R.string.consomieux_recap_optin),
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(end = 64.dp),
                )
                ItmSwitch(
                    checked = uiState.optin ?: false,
                    onCheckedChange = {
                        listener.invoke(RecapPrefsActions.ClickedDataProcessing(it))
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd),
                )
            }
            Spacer(modifier = Modifier.height(64.dp))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 8.dp, horizontal = 16.dp)
                .align(Alignment.BottomCenter),
        ) {
            ItmCard(
                modifier = Modifier.padding(4.dp),
                withElevation = false,
                containerColor = white,
            ) {
                val wording = when (uiState.currentStep) {
                    ConsoMieuxRecapStep.ZERO -> R.string.smart_conso_start_questionnaire
                    ConsoMieuxRecapStep.IN_PROGRESS -> R.string.smart_conso_continu_questionnaire
                    ConsoMieuxRecapStep.FINISHED -> R.string.smart_conso_modify_questionnaire
                }
                ItmFilledButton(
                    labelRes = wording,
                    enabled = uiState.optin ?: false,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        listener.invoke(RecapPrefsActions.ClickForm)
                    },
                )
            }
        }
    }
}

@Composable
fun ConsoMieuxRecapExplanationText(
    nb: String,
    boldPart: String,
    regularPart: String,
) {
    Row(
        horizontalArrangement = Arrangement.Absolute.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 24.dp),
    ) {
        TextContentLB(
            nb,
            textAlign = TextAlign.Center,
            color = white,
            modifier = Modifier
                .clip(CircleShape)
                .size(24.dp)
                .background(InnitColors.extInnit),
        )
        val annotatedText = buildAnnotatedString {
            withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                append(boldPart)
            }
            append(" $regularPart")
        }
        TextContentMR(labelAnnotatedString = annotatedText)
    }
}

@Composable
fun ConsoMieuxRecapLinkText(
    wording: String,
    action: RecapPrefsActions,
    listener: (action: RecapPrefsActions) -> Unit,
) {
    Column(verticalArrangement = Arrangement.Absolute.spacedBy(8.dp)) {
        SubtitleB(
            wording,
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .clickable { listener.invoke(action) },
        )
        Divider(
            color = outline,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        )
    }
}

@Preview
@Composable
fun PreviewRecapBase() {
    SmartConsoTheme {
        ConsoMieuxRecapScreen(
            ConsoMieuxRecapUiState(),
        ) {
        }
    }
}

@Preview
@Composable
fun PreviewRecapOngoing() {
    SmartConsoTheme {
        ConsoMieuxRecapScreen(
            ConsoMieuxRecapUiState(
                questionsAnswered = 4,
                questionsMax = 8,
                currentStep = ConsoMieuxRecapStep.IN_PROGRESS,
            ),
        ) {
        }
    }
}

@Preview
@Composable
fun PreviewRecapFinished() {
    SmartConsoTheme {
        ConsoMieuxRecapScreen(
            ConsoMieuxRecapUiState(
                currentStep = ConsoMieuxRecapStep.FINISHED,
            ),
        ) {
        }
    }
}
