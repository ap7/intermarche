package com.intermarche.moninter.ui.substitution

import android.app.Activity
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.SubstitutionActivityBinding
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.substitution.SubstitutionViewModel.GaEventListener
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class SubstitutionActivity : BaseActivity(R.layout.substitution_activity), GaEventListener {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<SubstitutionActivity>()
    }

    @Inject
    lateinit var vmFactory: SubstitutionViewModelFactory

    lateinit var viewModel: SubstitutionViewModel
    private val bindings by bind<SubstitutionActivityBinding>(R.id.substitution_activity)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        injector.appComponent().inject(this)

        viewModel = getViewModel { vmFactory.supply() }
        viewModel.observeShoppingCart()
        bindings.model = viewModel
        viewModel.onSustitutionSyncEnd.observe(this, {
            finish()
        })
        showTitle(false)
    }

    override fun onResume() {
        super.onResume()
        viewModel.gaEventListener = this
    }

    override fun onPause() {
        super.onPause()
        viewModel.gaEventListener = null
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.substitution_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.substitution_menu_cancel -> finish().let { true }
            R.id.substitution_menu_save -> saveSubstitutionStatus().let {
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun sendGaEvent() {
        tagManager.tagEvent(
            context = this,
            appellant = getString(R.string.interaction_cart_replace_products_deselect_all),
            eventLabel = tagContext.cartId
                ?: ""
        )
    }

    private fun saveSubstitutionStatus() = viewModel.saveSubstitutionStatus {
        tagManager.tagEvent(
            context = this,
            appellant = getString(R.string.interaction_cart_unavailable_replace),
            eventLabel = "${it.first}::${it.second}"
        )
    }
}
