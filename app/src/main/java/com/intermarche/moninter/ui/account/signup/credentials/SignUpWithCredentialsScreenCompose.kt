package com.intermarche.moninter.ui.account.signup.credentials

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.account.signup.FormUiState
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.StepsProgressBar
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.molecules.ItmDialog
import com.intermarche.moninter.ui.designsystem.molecules.ItmOutlinedTextField
import com.intermarche.moninter.ui.designsystem.organisms.TopAppBarBack
import com.intermarche.moninter.ui.splash.view.LoginProvider
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpWithCredentialsScreenCompose(
    uiState: UiState,
    formUiState: FormUiState,
    onUserAction: (SignUpCredentialsInteraction) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBarBack(
                titleRes = R.string.signup_email_title,
                onBack = { onUserAction(SignUpCredentialsInteraction.OnBackPressed) },
            )
        },
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(
            modifier = Modifier
                .padding(it),
        ) {
            Column(
                modifier = Modifier
                    .weight(1F)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                StepsProgressBar(
                    modifier = Modifier.fillMaxWidth(),
                    numberOfSteps = uiState.numberOfSteps,
                    currentStep = 1,
                )
                TextTitle1(
                    modifier = Modifier.align(CenterHorizontally),
                    labelRes = R.string.signup_credentials_title,
                )
                if (uiState.isSocialLoginEnabled) {
                    WaysOfLoginCompose(
                        providers = listOf(
                            LoginProvider.Google(),
                            LoginProvider.Apple(),
                        ).filter { it.isActivated },
                        onLoginWithProviderClick = { provider ->
                            onUserAction(SignUpCredentialsInteraction.LoginWithProvider(provider))
                        },
                    )
                }
                formUiState.formList.forEach {
                    when (val item = it) {
                        is FormItem.EmailItem -> {
                            EmailFieldComposable(
                                modifier = Modifier.fillMaxWidth(),
                                fieldState = item,
                            ) {
                                onUserAction(SignUpCredentialsInteraction.OnEmailModification(it))
                            }
                        }

                        is FormItem.PasswordItem -> {
                            PasswordFieldCompose(
                                modifier = Modifier.fillMaxWidth(),
                                fieldState = item,
                                onUserInputChange = {
                                    onUserAction(
                                        SignUpCredentialsInteraction.OnPasswordModification(
                                            it,
                                        ),
                                    )
                                },
                            )
                        }
                    }
                }

                PdpSectionCompose(modifier = Modifier.padding(vertical = 24.dp))
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
            ) {
                ItmFilledButton(
                    modifier = Modifier
                        .align(CenterHorizontally)
                        .fillMaxWidth()
                        .padding(24.dp),
                    labelRes = R.string.next,
                    isLoading = uiState.isLoading,
                    onClick = { onUserAction(SignUpCredentialsInteraction.ValidateForm) },
                )
            }
        }
    }
    uiState.dialogUIState?.let {
        ItmDialog(error = it)
    }
}

@Composable
fun PdpSectionCompose(
    modifier: Modifier,
) {
    Column(modifier.fillMaxWidth()) {
        var isExpanded by remember { mutableStateOf(false) }
        ItmDivider()
        Spacer(modifier = Modifier.height(16.dp))
        TextContentSB(
            labelRes = R.string.signup_credentials_pdp_title,
            color = ItmColors.grey600,
        )
        val uriHandler = LocalUriHandler.current
        val googleLinkTag = "google_link"
        val pdpLinkTag = "pdp_link"
        val annotatedString = buildAnnotatedString {
            val text = stringResource(id = R.string.signup_credentials_pdp_text)
            val googleLink = stringResource(id = R.string.signup_credentials_pdp_google_link)
            val pdpLink = stringResource(id = R.string.signup_credentials_pdp_link)
            append(text)
            addStyle(
                style = SpanStyle(
                    fontFamily = opensansFont,
                    fontWeight = FontWeight.Bold,
                    textDecoration = TextDecoration.Underline,
                ),
                start = text.indexOf(googleLink),
                end = text.indexOf(googleLink) + googleLink.length,
            )
            addStringAnnotation(
                tag = googleLinkTag,
                annotation = stringResource(
                    id = R.string.signup_credentials_pdp_google_link_url,
                ),
                start = text.indexOf(googleLink),
                end = text.indexOf(googleLink) + googleLink.length,
            )

            addStyle(
                style = SpanStyle(
                    fontFamily = opensansFont,
                    textDecoration = TextDecoration.Underline,
                ),
                start = text.indexOf(pdpLink),
                end = text.indexOf(pdpLink) + pdpLink.length,
            )
            addStringAnnotation(
                tag = pdpLinkTag,
                annotation = stringResource(
                    id = R.string.signup_credentials_pdp_link_url,
                ),
                start = text.indexOf(pdpLink),
                end = text.indexOf(pdpLink) + pdpLink.length,
            )
        }
        ClickableText(
            text = annotatedString,
            style = ItmTextStyles.contentSR.copy(color = ItmColors.grey600),
            maxLines = if (isExpanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
            onClick = { offset ->
                annotatedString.getStringAnnotations(
                    tag = googleLinkTag,
                    start = offset,
                    end = offset,
                ).firstOrNull()?.let {
                    uriHandler.openUri(it.item)
                }
                annotatedString.getStringAnnotations(
                    tag = pdpLinkTag,
                    start = offset,
                    end = offset,
                ).firstOrNull()?.let {
                    uriHandler.openUri(it.item)
                }
            },
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextContentSB(
            modifier = Modifier
                .align(CenterHorizontally)
                .clickable {
                    isExpanded = !isExpanded
                },
            labelRes = if (isExpanded) {
                R.string.signup_credentials_see_less
            } else {
                R.string.signup_credentials_see_more
            },
            color = ItmColors.grey600,
        )
        Spacer(modifier = Modifier.height(16.dp))
        ItmDivider()
    }
}

@OptIn(ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
fun EmailFieldComposable(
    modifier: Modifier,
    fieldState: FormItem.EmailItem,
    onUserInputChange: (FormItem.EmailItem) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val autoScroller = remember { BringIntoViewRequester() }
    var isFirstComposition: Boolean by remember { mutableStateOf(true) }
    var email: String by remember { mutableStateOf(fieldState.value) }
    LaunchedEffect(key1 = email) {
        snapshotFlow { email }
            .debounce(FIELD_INPUT_DEBOUNCE_TIME)
            .collect {
                if (!isFirstComposition) {
                    onUserInputChange(fieldState.copy(value = email))
                }
                isFirstComposition = false
            }
    }
    ItmOutlinedTextField(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(autoScroller)
            .onFocusEvent {
                if (it.isFocused) {
                    scope.launch {
                        autoScroller.bringIntoView()
                    }
                }
            },
        value = email,
        onValueChange = {
            email = it
        },
        labelRes = R.string.signup_prompt_email,
        keyboardType = KeyboardType.Email,
        imeAction = ImeAction.Next,
        singleLine = true,
        isError = fieldState.errorRes != null,
        errorMessageRes = fieldState.errorRes,
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class, FlowPreview::class)
@Composable
fun PasswordFieldCompose(
    modifier: Modifier,
    fieldState: FormItem.PasswordItem,
    onUserInputChange: (FormItem.PasswordItem) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val autoScroller = remember { BringIntoViewRequester() }
    var passwordVisibility: Boolean by remember { mutableStateOf(false) }
    var isFirstComposition: Boolean by remember { mutableStateOf(true) }
    var password: String by remember { mutableStateOf(fieldState.value) }
    LaunchedEffect(key1 = password) {
        snapshotFlow { password }
            .debounce(FIELD_INPUT_DEBOUNCE_TIME)
            .collect {
                if (!isFirstComposition) {
                    onUserInputChange(fieldState.copy(value = it))
                }
                isFirstComposition = false
            }
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(autoScroller),
    ) {
        ItmOutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .onFocusEvent {
                    if (it.isFocused) {
                        scope.launch {
                            autoScroller.bringIntoView()
                        }
                    }
                },
            value = password,
            onValueChange = {
                password = it
            },
            visualTransformation = if (passwordVisibility) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = {
                    passwordVisibility = !passwordVisibility
                }) {
                    Icon(
                        painter = painterResource(
                            id = if (passwordVisibility) {
                                R.drawable.ic_eye_visibility_on
                            } else {
                                R.drawable.ic_eye_visibility_off
                            },
                        ),
                        contentDescription = null,
                    )
                }
            },
            labelRes = R.string.signup_prompt_password,
            keyboardType = KeyboardType.Password,
            singleLine = true,
            isError = fieldState.errorRes != null,
            errorMessageRes = if (password.isBlank()) fieldState.errorRes else null,
        )
        Spacer(modifier = Modifier.height(16.dp))
        TextContentSR(
            labelRes = R.string.signup_credentials_password_conditions_title,
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            maxItemsInEachRow = 2,
        ) {
            fieldState.conditions.forEach { condition ->
                Row(modifier = Modifier.weight(1F)) {
                    Icon(
                        painter = painterResource(
                            id = condition.conditionState.iconRes,
                        ),
                        tint = Color.Unspecified,
                        contentDescription = null,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    TextContentSR(
                        labelRes = condition.conditionType.text,
                    )
                }
            }
        }
    }
}

private const val FIELD_INPUT_DEBOUNCE_TIME = 200L
