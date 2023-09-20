package com.intermarche.moninter.ui.account.signup.optins

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Divider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.SignUpBaseScreenCompose
import com.intermarche.moninter.ui.account.signup.SignUpStepCompose
import com.intermarche.moninter.ui.account.signup.StepUiState
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmCheckBox
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import proguard.annotation.Keep

private const val ROTATION_90 = 90F

@Composable
fun SignUpOptinsCompose(
    stepState: StepUiState,
    state: SignUpOptinsState,
    onUserAction: (OptinsSignUpSingleEvent) -> Unit,
) {
    SignUpBaseScreenCompose(
        ctaShowLoading = state.loading,
        stepState = stepState,
        content = {
            Column(verticalArrangement = Arrangement.Absolute.spacedBy(16.dp)) {
                TextContentMR(labelRes = R.string.signup_optins_itm)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ItmCheckBox(
                        checked = state.itmMail,
                        labelRes = R.string.signup_optins_mail,
                        onCheckedChange = {
                            onUserAction.invoke(
                                OptinsSignUpSingleEvent.UpdateOptinCheckbox(
                                    OptinsCheckboxType.ITM_MAIL,
                                ),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                    ItmCheckBox(
                        checked = state.itmSms,
                        labelRes = R.string.signup_optins_sms,
                        onCheckedChange = {
                            onUserAction.invoke(
                                OptinsSignUpSingleEvent.UpdateOptinCheckbox(
                                    OptinsCheckboxType.ITM_SMS,
                                ),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                TextContentMR(labelRes = R.string.signup_optins_partner)
                Row(
                    verticalAlignment = Alignment.CenterVertically,

                    modifier = Modifier.fillMaxWidth(),
                ) {
                    ItmCheckBox(
                        checked = state.partnerMail,
                        labelRes = R.string.signup_optins_mail,
                        onCheckedChange = {
                            onUserAction.invoke(
                                OptinsSignUpSingleEvent.UpdateOptinCheckbox(
                                    OptinsCheckboxType.PARNTER_MAIL,
                                ),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                    ItmCheckBox(
                        checked = state.partnerSms,
                        labelRes = R.string.signup_optins_sms,
                        onCheckedChange = {
                            onUserAction.invoke(
                                OptinsSignUpSingleEvent.UpdateOptinCheckbox(
                                    OptinsCheckboxType.PARTNER_SMS,
                                ),
                            )
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                state.phoneNumber?.let {
                    ItmOutlinedTextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = state.phoneNumber,
                        onValueChange = {
                            onUserAction.invoke(OptinsSignUpSingleEvent.UpdatePhoneNumber(it))
                        },
                        labelRes = R.string.signup_optins_phone_number,
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done,
                        singleLine = true,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Column {
                    TextContentMR(labelRes = R.string.signup_optins_unsub)
                    TextContentMB(
                        labelAnnotatedString = buildAnnotatedString {
                            pushStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                            append(stringResource(id = R.string.signup_optins_unsub_know_more))
                        },
                        modifier = Modifier.clickable {
                            onUserAction.invoke(OptinsSignUpSingleEvent.ReadMoreUnsub)
                        },
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                ItmCard(
                    modifier = Modifier.fillMaxWidth(),
                    withElevation = false,
                    containerColor = ItmColors.grey50,
                    onClick = {
                        onUserAction.invoke(OptinsSignUpSingleEvent.ExpandCustomComm)
                    },
                ) {
                    Column(
                        verticalArrangement = Arrangement.Absolute.spacedBy(16.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            val rotate = if (state.customCommunicationExpanded) {
                                -ROTATION_90
                            } else {
                                ROTATION_90
                            }
                            TextContentMR(labelRes = R.string.signup_optins_custom_comm)
                            Icon(
                                modifier = Modifier
                                    .size(24.dp)
                                    .rotate(rotate),
                                painter = painterResource(id = R.drawable.chevron_right),
                                contentDescription = null,
                            )
                        }
                        if (state.customCommunicationExpanded) {
                            Divider(
                                color = ItmColors.outline,
                                modifier = Modifier
                                    .height(1.dp)
                                    .fillMaxWidth(),
                            )
                            TextContentMR(labelRes = R.string.signup_optins_custom_comm_text)
                            ItmCheckBox(
                                checked = state.customCommOptout,
                                labelRes = R.string.signup_optins_custom_comm_text_optout,
                                onCheckedChange = {
                                    onUserAction.invoke(
                                        OptinsSignUpSingleEvent.UpdateOptinCheckbox(
                                            OptinsCheckboxType.CUSTOM_COMM_OPTOUT,
                                        ),
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                TextContentMR(
                    labelAnnotatedString = buildAnnotatedString {
                        append(stringResource(id = R.string.signup_optins_valid_regular))
                        append(" ")
                        pushStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline,
                            ),
                        )
                        append(stringResource(id = R.string.signup_optins_valid_bold))
                    },
                    modifier = Modifier.clickable {
                        onUserAction.invoke(OptinsSignUpSingleEvent.ReadTOS)
                    },
                )
            }
        },
        onBackPressed = {
            onUserAction(OptinsSignUpSingleEvent.Back)
        },
        onValidateStep = {
            onUserAction(OptinsSignUpSingleEvent.Validate)
        },
    )
}

@Preview
@Composable
private fun PreviewSignUpOptinsExpandOptout() {
    MonInterTheme {
        SignUpOptinsCompose(
            StepUiState(SignUpStepCompose.Optins),
            SignUpOptinsState(
                customCommOptout = true,
                customCommunicationExpanded = true,
            ),
        ) {
        }
    }
}

@Keep
data class SignUpOptinsState(
    val itmMail: Boolean = false,
    val itmSms: Boolean = false,
    val partnerMail: Boolean = false,
    val partnerSms: Boolean = false,
    val phoneNumber: String? = null,
    val customCommunicationExpanded: Boolean = false,
    val customCommOptout: Boolean = false,
    val loading: Boolean = false,
)
