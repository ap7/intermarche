package com.intermarche.moninter.ui.account.activation

import androidx.compose.ui.text.AnnotatedString
import proguard.annotation.Keep

@Keep
data class ConfirmationScreenUi(
    val template: UiTemplate? = null,
    val isLoading: Boolean = true,
)

@Keep
data class UiTemplate(
    val title: String,
    val descriptionSection: DescriptionSection? = null,
    val errorSection: ErrorSection? = null,
    val primaryButton: UiButton,
    val secondaryButton: UiButton? = null,
    val indicationMessage: String? = null,
)

@Keep
data class UiButton(
    val title: String,
    val interaction: UiConfirmationScreenInteraction,
)

@Keep
data class ErrorSection(
    val title: String,
    val message: String? = null,
    val annotatedMessage: AnnotatedString? = null,
    val interaction: UiConfirmationScreenInteraction? = null,
)

@Keep
data class DescriptionSection(
    val message: String? = null,
    val annotatedMessage: AnnotatedString? = null,
    val interaction: UiConfirmationScreenInteraction? = null,
)

@Keep
sealed class UiConfirmationScreenInteraction {
    @Keep
    object Login : UiConfirmationScreenInteraction()

    @Keep
    object Home : UiConfirmationScreenInteraction()

    @Keep
    object OpenEmailInbox : UiConfirmationScreenInteraction()

    @Keep
    object GoToSav : UiConfirmationScreenInteraction()

    @Keep
    object GoBack : UiConfirmationScreenInteraction()

    @Keep
    object RetryActivation : UiConfirmationScreenInteraction()

    @Keep
    object GoShop : UiConfirmationScreenInteraction()

    @Keep
    object GoFAQ : UiConfirmationScreenInteraction()
}
