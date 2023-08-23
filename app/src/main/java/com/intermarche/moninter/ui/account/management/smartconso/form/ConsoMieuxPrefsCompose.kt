package com.intermarche.moninter.ui.account.management.smartconso.form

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.BottomSheetScaffold
import androidx.compose.material.BottomSheetState
import androidx.compose.material.BottomSheetValue
import androidx.compose.material.Divider
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.material.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.ConsoMieuxFormStep
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestion
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionAnswer
import com.intermarche.moninter.domain.score.SmartConsoPreferencesQuestionStyleType
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmCheckBox
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmOutlineCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmRadioButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.outline
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.smartconsoDesignSystem.InnitColors
import com.intermarche.moninter.ui.smartconsoDesignSystem.SmartConsoInfoCard
import com.intermarche.moninter.ui.smartconsoDesignSystem.SmartConsoTheme

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun SmartConsoQuestionnaireActivity(
    viewModel: ConsoMieuxPrefsViewModel,
    listener: (action: QuestionnaireActions) -> Unit,
) {
    val uiState = viewModel.formUiState.collectAsStateWithLifecycle()

    uiState.value.questionnaire?.let { form ->
        if (uiState.value.showEnd) {
            SmartConsoQuestionnaireEnd(listener)
        } else {
            uiState.value.bottomsheetData?.let { wording ->
                val bottomSheetScaffoldState = rememberBottomSheetScaffoldState(
                    bottomSheetState = BottomSheetState(BottomSheetValue.Expanded),
                )
                BottomSheetScaffold(
                    scaffoldState = bottomSheetScaffoldState,
                    sheetShape = RoundedCornerShape(16.dp),
                    sheetContent = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Absolute.spacedBy(16.dp),
                            modifier = Modifier.padding(24.dp),
                        ) {
                            Divider(
                                color = outline,
                                thickness = 4.dp,
                                modifier = Modifier.width(80.dp),
                            )
                            Text(
                                wording.first,
                                style = ItmTextStyles.title2,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            TextContentLR(wording.second, modifier = Modifier.fillMaxWidth())
                        }
                    },
                    sheetPeekHeight = 0.dp,
                ) {
                    SmartConsoQuestionnaireStep(
                        uiState.value,
                        form.steps[uiState.value.currentPosition],
                        uiState.value.answers,
                        listener,
                    )
                }
            }
        } ?: run {
            SmartConsoQuestionnaireStep(
                uiState.value,
                form.steps[uiState.value.currentPosition],
                uiState.value.answers,
                listener,
            )
        }
    }
}

@Composable
fun SmartConsoQuestionnaireEnd(
    listener: (action: QuestionnaireActions) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey),
    ) {
        ItmCard(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            withElevation = false,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Absolute.spacedBy(16.dp),
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    stringResource(R.string.score_finish_title),
                    style = ItmTextStyles.title1,
                )
                TextContentLR(labelRes = R.string.score_finish_desc_1)
                Image(
                    painter = painterResource(id = R.drawable.img_innit_score_explanations),
                    contentDescription = null,
                )
                TextContentLR(labelRes = R.string.score_finish_desc_2)
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 16.dp, horizontal = 24.dp)
                .align(Alignment.BottomCenter),
        ) {
            ItmFilledButton(
                labelRes = R.string.score_finish_cta,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    listener.invoke(QuestionnaireActions.ClickEnd)
                },
            )
        }
    }
}

@Composable
fun SmartConsoQuestionnaireStep(
    uiState: SmartConsoQuestionnaireUiState,
    step: ConsoMieuxFormStep,
    answers: List<Pair<Int, Any>>,
    listener: (action: QuestionnaireActions) -> Unit,
) {
    val scrollState = rememberLazyListState()
    LaunchedEffect(
        key1 = uiState.currentPosition,
    ) {
        scrollState.scrollToItem(0)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey),
    ) {
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .align(Alignment.TopCenter),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            stringResource(
                                id = R.string.score_form_step_title,
                                uiState.currentPosition + 1,
                                uiState.totalSteps,
                            ),
                            style = ItmTextStyles.title1,
                        )
                        ItmCard(Modifier, false) {
                            LinearProgressIndicator(
                                progress = uiState.stepProgression,
                                color = InnitColors.extInnit,
                                modifier = Modifier.height(8.dp),
                            )
                        }
                    }
                    TextContentLR(
                        step.category,
                        color = InnitColors.extInnit,
                    )
                }
                step.tooltip?.let {
                    SmartConsoInfoCard(modifier = Modifier.padding(16.dp), {
                        TextContentMR(it)
                    })
                }
                Text(
                    step.title,
                    style = ItmTextStyles.title2,
                    modifier = Modifier.padding(16.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    step.questions.forEach {
                        SmartConsoQuestionnaireQuestionBuilder(it, answers, listener)
                    }
                    Spacer(modifier = Modifier.height(64.dp))
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = 16.dp, horizontal = 24.dp)
                .align(Alignment.BottomCenter),
        ) {
            ItmCard(
                modifier = Modifier.padding(4.dp),
                withElevation = false,
                containerColor = white,
            ) {
                ItmFilledButton(
                    labelRes = R.string.common_continue,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.nextAllowed,
                    onClick = {
                        listener.invoke(QuestionnaireActions.ClickNext)
                    },
                )
            }
        }
    }
}

@Composable
fun SmartConsoQuestionnaireQuestionBuilder(
    question: SmartConsoPreferencesQuestion,
    answers: List<Pair<Int, Any>>,
    listener: (action: QuestionnaireActions) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.padding(vertical = 8.dp),
    ) {
        when (question.style) {
            SmartConsoPreferencesQuestionStyleType.DATEPICKER -> {
                TextContentLR(question.label)
                val answer = (
                    answers.asIterable().firstOrNull { it.first == question.questionId }
                        ?.second as? String
                    ).orEmpty()
                ItmOutlinedTextField(
                    value = answer,
                    onValueChange = {
                    },
                    readOnly = true,
                    labelRes = R.string.score_form_birth_date,
                    keyboardType = KeyboardType.Number,
                    onClick = {
                        listener.invoke(QuestionnaireActions.DateChanged(question))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            SmartConsoPreferencesQuestionStyleType.CHECKBOX,
            SmartConsoPreferencesQuestionStyleType.RADIO,
            -> {
                Text(question.label, style = ItmTextStyles.contentLR)
                question.answers?.forEach { answer ->
                    val selected = answers.contains(Pair(question.questionId, answer.answerId))
                    SmartConsoQuestionAnswerCard(answer, {
                        Spacer(modifier = Modifier.width(8.dp))
                        if (question.style == SmartConsoPreferencesQuestionStyleType.RADIO) {
                            ItmRadioButton(isSelected = selected, onSelected = {
                                listener.invoke(
                                    QuestionnaireActions.AnswerClicked(
                                        question,
                                        answer.answerId,
                                    ),
                                )
                            })
                            TextContentLR(answer.label)
                        } else {
                            ItmCheckBox(
                                checked = selected,
                                onCheckedChange = {
                                    listener.invoke(
                                        QuestionnaireActions.AnswerClicked(
                                            question,
                                            answer.answerId,
                                        ),
                                    )
                                },
                                modifier = Modifier.padding(vertical = 16.dp),
                            )
                            TextContentLR(answer.label, modifier = Modifier.padding(4.dp))
                        }
                    }, {
                        listener.invoke(
                            QuestionnaireActions.AnswerClicked(question, answer.answerId),
                        )
                    }, {
                        listener.invoke(QuestionnaireActions.InfosClicked(answer))
                    }, selected)
                }
            }
            else -> {
            }
        }
    }
}

@Composable
fun SmartConsoQuestionAnswerCard(
    answer: SmartConsoPreferencesQuestionAnswer,
    content: @Composable () -> Unit,
    listener: () -> Unit,
    listenerInfos: () -> Unit,
    selected: Boolean,
) {
    ItmOutlineCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { listener.invoke() },
        containerColor = white,
        outlineColor = if (!selected) outline else InnitColors.extInnit,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 16.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 16.dp),
            ) {
                content.invoke()
            }
            if (answer.explanationTitle != null) {
                Image(
                    painter = painterResource(id = R.drawable.ic_community_infos),
                    contentDescription = null,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.CenterEnd)
                        .clickable { listenerInfos.invoke() },
                )
            }
        }
    }
}

private val step = ConsoMieuxFormStep(
    "1",
    "Labels",
    "En fonction de vos réponses, nous pouvons marquer certains produits comme « à éviter ». ",
    "La dernière question, sur les produits que vous évitez de consommer, notamment en cas d’allergies.",
    arrayListOf(
        SmartConsoPreferencesQuestion(
            1,
            "Êtes vous :",
            "",
            1,
            1,
            arrayListOf(
                SmartConsoPreferencesQuestionAnswer(
                    1,
                    "Un homme",
                    null,
                ),
                SmartConsoPreferencesQuestionAnswer(
                    2,
                    "Une femme",
                    null,
                ),
            ),
            SmartConsoPreferencesQuestionStyleType.RADIO,
            false,
        ),
        SmartConsoPreferencesQuestion(
            2,
            "Quelle est votre année de naissance ?",
            "",
            2,
            2,
            emptyList(),
            SmartConsoPreferencesQuestionStyleType.DATEPICKER,
            false,
        ),
        SmartConsoPreferencesQuestion(
            3,
            "Avez-vous d’autres préférences ?",
            "",
            1,
            1,
            arrayListOf(
                SmartConsoPreferencesQuestionAnswer(
                    4,
                    "Les produits français",
                    null,
                ),
                SmartConsoPreferencesQuestionAnswer(
                    5,
                    "Les produits limitant l’impact sur l’environnement et la société",
                    null,
                ),
            ),
            SmartConsoPreferencesQuestionStyleType.CHECKBOX,
            false,
        ),
    ),
)

@Preview
@Composable
fun PreviewStepUnfilled() {
    SmartConsoTheme {
        SmartConsoQuestionnaireStep(
            SmartConsoQuestionnaireUiState(
                currentPosition = 0,
                totalSteps = 5,
                stepProgression = 0.0f,
            ),
            step,
            arrayListOf(),
        ) {
        }
    }
}

@Preview
@Composable
fun PreviewStepFilled() {
    SmartConsoTheme {
        SmartConsoQuestionnaireStep(
            SmartConsoQuestionnaireUiState(
                currentPosition = 0,
                totalSteps = 5,
                stepProgression = 0.0f,
            ),
            step,
            arrayListOf(
                Pair(1, 2),
                Pair(2, "1989"),
                Pair(3, 4),
                Pair(3, 5),
            ),
        ) {
        }
    }
}

@Preview
@Composable
fun PreviewStepFinished() {
    SmartConsoTheme {
        SmartConsoQuestionnaireEnd() {
        }
    }
}
