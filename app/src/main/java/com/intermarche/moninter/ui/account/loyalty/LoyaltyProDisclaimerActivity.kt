package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.databinding.DataBindingUtil
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.CommonsScrollableEmptyStateBinding
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class LoyaltyProDisclaimerActivity : NavigableActivity(R.layout.loyalty_pro_activity, Type.LOYALTY, true) {

    companion object {
        fun createIntent(context: Context) = context.intentFor<LoyaltyProDisclaimerActivity>()
    }


    @Inject
    override lateinit var tagManager: TagManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        DataBindingUtil.bind<CommonsScrollableEmptyStateBinding>(findViewById(R.id.loyalty_empty_state)).apply {
            model = EmptyStateViewModel(
                    titleRes = R.string.loyalty_pro_not_available,
                    infoRes = R.string.loyalty_pro_not_available_explanation,
                    imageRes = R.drawable.img_pro_account_no_loyalty
            )
        }
    }

}
