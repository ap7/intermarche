package com.intermarche.moninter.ui.compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont

@Preview
@Composable
fun PreviewEcoscoreExplanation() {
    CreateEcoScoreExplanation(listener = {})
}

@Composable
fun CreateEcoScoreExplanation(
    listener: (EcoScoreExplanationClickedAction) -> Unit,
) {
    MonInterTheme {
        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .background(color = ItmColors.white)
                .padding(16.dp),
        ) {
            val (actions) = createRefs()
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .constrainAs(createRef()) {
                        bottom.linkTo(actions.top, margin = 8.dp)
                        start.linkTo(parent.start)
                        top.linkTo(parent.top)
                        end.linkTo(parent.end)
                        height = Dimension.fillToConstraints
                    },
            ) {
                Text(
                    text = stringResource(id = R.string.eco_score_dialog_title),
                    fontSize = 18.sp,
                    color = ItmColors.defaultTextColor,
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp),
                )
                Text(
                    text = stringResource(id = R.string.eco_score_dialog_text_1),
                    fontSize = 13.sp,
                    color = ItmColors.defaultTextColor,
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Normal,
                )
                Text(
                    text = buildAnnotatedString {
                        val wording = stringResource(id = R.string.eco_score_dialog_text_2)
                        val redWording = stringResource(id = R.string.eco_score_dialog_text_2_red)
                        append(wording)
                        addStyle(
                            SpanStyle(color = ItmColors.primary),
                            start = wording.indexOf(redWording),
                            end = wording.indexOf(redWording) + redWording.length,
                        )
                    },
                    fontSize = 20.sp,
                    color = ItmColors.defaultTextColor,
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = buildAnnotatedString {
                        val wording = stringResource(id = R.string.eco_score_dialog_text_3)
                        val redWording = stringResource(id = R.string.eco_score_dialog_text_3_red)
                        append(wording)
                        addStyle(
                            SpanStyle(color = ItmColors.primary),
                            start = wording.indexOf(redWording),
                            end = wording.indexOf(redWording) + redWording.length,
                        )
                    },
                    fontSize = 16.sp,
                    color = ItmColors.defaultTextColor,
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Normal,
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_eco_recycling),
                    contentDescription = "",
                )
                Text(
                    text = buildAnnotatedString {
                        val wording = stringResource(id = R.string.eco_score_dialog_text_4)
                        val redWording = stringResource(id = R.string.eco_score_dialog_text_4_red)
                        append(wording)
                        addStyle(
                            SpanStyle(color = ItmColors.primary),
                            start = wording.indexOf(redWording),
                            end = wording.indexOf(redWording) + redWording.length,
                        )
                    },
                    fontSize = 16.sp,
                    color = ItmColors.defaultTextColor,
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Normal,
                )
                Image(
                    painter = painterResource(id = R.drawable.ic_eco_crits),
                    contentDescription = "",
                )
                Text(
                    text = stringResource(id = R.string.eco_score_dialog_text_5),
                    fontSize = 13.sp,
                    color = ItmColors.defaultTextColor,
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Normal,
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .constrainAs(actions) {
                        bottom.linkTo(parent.bottom)
                        end.linkTo(parent.end)
                    },
            ) {
                Text(
                    text = stringResource(id = R.string.eco_score_dialog_know_more),
                    fontSize = 15.sp,
                    color = ItmColors.primary,
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable {
                            listener.invoke(EcoScoreExplanationClickedAction.KNOW_MORE)
                        },
                )
                Text(
                    text = stringResource(id = R.string.close_dialog),
                    fontSize = 15.sp,
                    color = ItmColors.primary,
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable {
                            listener.invoke(EcoScoreExplanationClickedAction.DISMISS)
                        },
                )
            }
        }
    }
}

enum class EcoScoreExplanationClickedAction {
    KNOW_MORE,
    DISMISS,
}
