package com.intermarche.moninter.ui.account.management.smartconso.questions

import android.app.Activity
import android.content.Context
import android.util.DisplayMetrics
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.product.universes.view.ProductUniversesActivity
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.goTo

class SmartConsoPreferencesEndQuestionsViewHolder(screenSize: DisplayMetrics,
                                                  var horizontalScroll: Boolean,
                                                  private val endCardButtonListener: ((QuestionnaireEndCardButtonAction) -> Unit)? = null,
                                                  override val layout: Int = R.layout.smart_conso_end_questions,
                                                  override val variable: Int = BR.model) : AutobindedViewModel {

    val screenWidth = screenSize.widthPixels
    val screenHeight = screenSize.heightPixels

    fun onGoBack() {
        endCardButtonListener?.invoke(GoBackAction)
    }

    fun onGoShopping() {
        endCardButtonListener?.invoke(GoShoppingAction)
    }

}

sealed class QuestionnaireEndCardButtonAction {
    abstract fun action(context: Activity)
}

object GoBackAction : QuestionnaireEndCardButtonAction() {
    override fun action(context: Activity) {
        context.finish()
    }
}
object GoShoppingAction : QuestionnaireEndCardButtonAction() {
    override fun action(context: Activity) {
        context.goTo(ProductUniversesActivity.createIntent(context))
        context.finish()
    }
}
