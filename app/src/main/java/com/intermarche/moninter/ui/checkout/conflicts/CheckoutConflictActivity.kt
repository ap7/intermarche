package com.intermarche.moninter.ui.checkout.conflicts

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.R.id
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.CheckoutConflictActivityBinding
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.shared.views.FooterCartView
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class CheckoutConflictActivity : BaseActivity(R.layout.checkout_conflict_activity) {


    companion object {
        private const val CHECKOUT_CONFLICT = "CHECKOUT_CONFLICT"
        fun createIntent(source: Activity, checkoutConflict: FilledSynchronizedItems): Intent {
            val intent = source.intentFor<CheckoutConflictActivity>()
            intent.putExtra(CHECKOUT_CONFLICT, checkoutConflict)
            return intent
        }
    }

    @Inject lateinit var vmFactory: CheckoutConflictViewModelFactory

    lateinit var viewModel: CheckoutConflictViewModel
    private val bindings by bind<CheckoutConflictActivityBinding>(R.id.checkout_conflict_activity)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val filledSynchronizedItems = (intent.extras[CHECKOUT_CONFLICT] as FilledSynchronizedItems)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        title = getString(R.string.checkout_conflict_activity)
        injector.appComponent().inject(this)
        viewModel = getViewModel {
            vmFactory.supply(filledSynchronizedItems = filledSynchronizedItems,
                             footerCartView = FooterCartView(findViewById(id.shopping_cart_footer),
                                                             actionNameResource = string.checkout_conflict_delete_action,
                                                             actionCart = ::onNextButtonClick),
                             finishActivity = ::finishActivity)
        }
        this.lifecycle.addObserver(viewModel)
        bindings.model = viewModel

    }

    private fun onNextButtonClick() {
        viewModel.deleteNoStock()
    }


    private fun finishActivity() {
        setResult(Activity.RESULT_OK, Intent())
        finish()
    }

}
