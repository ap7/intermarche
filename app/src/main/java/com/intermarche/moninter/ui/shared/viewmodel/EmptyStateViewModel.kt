package com.intermarche.moninter.ui.shared.viewmodel

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

/**
 * Autobinded empty state View Model. Displays an empty state (image, title, explanations).
 * @param titleRes the title of the empty state
 * @param imageRes the image resource of the empty state
 * @param infoRes an optional information text that explains why the state is empty
 * @param actions an optional list of actions to be suggested at the bottom of the state (as buttons)
 */
class EmptyStateViewModel(val titleRes: Int,
                          val imageRes: Int? = drawable.img_warning_connect,
                          val infoRes: Int? = null,
                          val actions: List<ActionViewModel> = emptyList(),
                          val isScrollable : Boolean = false,
                          override val layout: Int = R.layout.commons_empty_state,
                          override val variable: Int = BR.model,
                          val infoArgs: Array<Any?>? = null) : AutobindedViewModel

/**
 * An action to be added to the errorState view
 * @param actionRes the title of the button res
 * @param actionString the title of the button in string
 * @param onClick the action to be done when the button is clicked
 * @param isPrimary set to `true` if the button is a primary button, `false` if it is a secondary button.
 */
class ActionViewModel(val actionRes: Int? = null, val onClick: () -> Unit, isPrimary: Boolean = true, val actionDescriptionRes: Int? = null, val overrideLayout: Int? = null) : AutobindedViewModel {

    override val layout: Int = overrideLayout ?: if (isPrimary) R.layout.commons_empty_state_primary_action else R.layout.commons_empty_state_secondary_action
    override val variable: Int = BR.model
}
