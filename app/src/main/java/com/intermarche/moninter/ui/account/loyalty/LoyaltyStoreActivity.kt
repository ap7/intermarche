package com.intermarche.moninter.ui.account.loyalty

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.TextView
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.fullStoreName
import com.intermarche.moninter.domain.store.user.StoreStatusException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping.isNomadismEnabled
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.CREATION
import com.intermarche.moninter.ui.account.loyalty.LoyaltyFlowViewModel.FlowType.LS_CARD_FLOW
import com.intermarche.moninter.ui.account.signup.SignUpCredentialsActivity
import com.intermarche.moninter.ui.shared.views.StoreInfoViewManager
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity.Companion.EXTRA_STORE
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.tint
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class LoyaltyStoreActivity : LoyaltyFlowActivity(R.layout.loyalty_store_activity) {

    companion object {
        private const val STORE_REQUEST_CODE = 1092
        const val FLOW_ACCOUNT_CREATION_ARG = "flowAccountCreation"
        fun createIntent(source: Activity, flowAccountCreation: Boolean? = null, credentialsBundle: Bundle? = null) = source.intentFor<LoyaltyStoreActivity>().apply {
            flowAccountCreation?.let {
                putExtra(FLOW_ACCOUNT_CREATION_ARG, flowAccountCreation)
            }
            credentialsBundle?.let {
                putExtra(SignUpCredentialsActivity.EMAIL_ARG, it.getString(SignUpCredentialsActivity.EMAIL_ARG, ""))
                putExtra(SignUpCredentialsActivity.PASSWORD_ARG, it.getString(SignUpCredentialsActivity.PASSWORD_ARG, ""))

            }
        }
    }

    private var lsStore: Store? = null
    @Inject override lateinit var viewModel: LoyaltyFlowViewModel

    private lateinit var storeInfoViewManager: StoreInfoViewManager
    private val storeChange by bindView<TextView>(R.id.loyalty_store_selectedstore_change)
    private val nextButton by bindView<Button>(R.id.loyalty_store_next_button)
    private val changeStoreMsg by bindView<TextView>(R.id.change_store_msg)
    private var disposable = CompositeDisposable()
    var dialog: AlertDialog? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        injector.signUpComponent().inject(this)
        val emailExtra = intent.extras?.getString(SignUpCredentialsActivity.EMAIL_ARG, "")
        emailExtra?.let {
            Timber.e("newEmail", emailExtra)

            if (it.isNotEmpty()) viewModel.newEmail = it
        }
        val passwordExtra = intent.extras?.getString(SignUpCredentialsActivity.PASSWORD_ARG, "")
        passwordExtra?.let {
            Timber.e("newPassword", passwordExtra)
            if (it.isNotEmpty()) viewModel.newPassword = it
        }

        viewModel.shouldResetLoyaltyFlow = false
        val flowAccountCreationExtra = intent?.extras?.getBoolean(FLOW_ACCOUNT_CREATION_ARG)
        flowAccountCreationExtra?.let { accountCreationFlow ->
            viewModel.flowType = viewModel.lsCardPdvId?.let { LS_CARD_FLOW(accountCreationFlow) }
                    ?: CREATION(accountCreationFlow)
        }

        super.onCreate(savedInstanceState)

        storeChange.apply {
            compoundDrawables[1].tint(getColorCompat(R.color.accent))
            tagManager.tagEvent(this@LoyaltyStoreActivity, getString(R.string.interaction_loyalty_update_pdv), getString(if (viewModel.flowType is LS_CARD_FLOW) R.string.ls_card else R.string.op_card))
            setOnClickListener { goTo(StoreLocatorActivity.createIntent(this@LoyaltyStoreActivity, StoreType.LOYALTY), STORE_REQUEST_CODE) }
        }

        storeInfoViewManager = StoreInfoViewManager(rootView)
        nextButton.setOnClickListener {
            if (viewModel.flowType is CREATION) {
                goTo(LoyaltyFormActivity.createIntent(this))
            } else {
                viewModel.observeStore()
                        .subscribeOn(ItmSchedulers.io())
                        .observeOn(ItmSchedulers.mainThread())
                        .subscribe({ localStore ->
                                       lsStore?.id?.let { lsStoreId ->
                                           if (localStore.id != lsStoreId) {
                                               showKeepOrChangeLoyaltyPdvDialog()
                                           } else {
                                               nextStep()
                                           }
                                       } ?: nextStep()
                                   }, {
                                       Timber.e(it)
                                       if (it is StoreStatusException) {
                                           handleStoreStatus(it.storeStatus)
                                       } else {
                                           nextStep()
                                       }
                                   })
            }
        }
        manageLoyaltyStore()
        changeStoreMsg.text = getString(if (isNomadismEnabled()) R.string.loyalty_store_text_nomadism else R.string.loyalty_store_text)
    }

    private fun showKeepOrChangeLoyaltyPdvDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setView(R.layout.ls_card_loyalty_store_change_dialog_layout)
        tagManager.tagEvent(this,getString(R.string.interaction_loyalty_pdv_popup),eventLabel = null)
        dialog = builder.show()
        dialog?.apply {
            findViewById<TextView>(R.id.ls_dialog_body).wording = getString(if (isNomadismEnabled()) {
                R.string.loyalty_store_change_dialog_body_nomadism
            } else {
                R.string.loyalty_store_change_dialog_body
            }, lsStore?.fullStoreName).toHtmlSpanned()
            findViewById<Button>(R.id.keep_ls_loyalty_pdv_Button).setOnClickListener {
                this.dismiss()
                nextStep()
            }
            findViewById<Button>(R.id.change_ls_loyalty_pdv_Button).setOnClickListener {
                this.dismiss()
                goTo(StoreLocatorActivity.createIntent(this@LoyaltyStoreActivity, StoreType.LOYALTY), STORE_REQUEST_CODE)
            }
        }
    }

    private fun nextStep(needFinish: Boolean = false) {
        if (viewModel.flowType.withAccountCreation) {
            goTo(LoyaltyFormActivity.createIntent(this))
        } else {
            goTo(LoyaltyTosActivity.createIntent(this))
        }
        if (needFinish) {
            finish()
        }
    }

    private fun showStore(store: Store) {
        viewModel.form.loyaltyStoreId = store.id
        storeInfoViewManager.bindStore(store)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK) {
            val chosenStore = data?.getParcelableExtra<Store>(EXTRA_STORE)
            chosenStore?.let {
                if (viewModel.flowType is LS_CARD_FLOW) {
                    lsStore = it
                    viewModel.lsCardPdvId = it.id
                }
                showStore(it)
            }
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        if (!LocalFeatureFlipping.isFeatureLsCardEnabled() || viewModel.flowType !is LS_CARD_FLOW) injector.releaseSignUpComponent()
    }

    private fun manageLoyaltyStore() {
        disposable += viewModel.observeLoyaltyStore()
                .flatMap { localStore ->
                    if (viewModel.flowType is LS_CARD_FLOW) {
                        viewModel.lsCardPdvId?.let { lsCardId ->
                            if (localStore.id != lsCardId) {
                                return@flatMap viewModel.getStoreInfos(storeId = lsCardId)
                                        .onErrorResumeNext {
                                            Single.error<Store>(ShouldPassToTosActivityException())
                                        }
                            } else Single.just(localStore)
                        } ?: Single.just(localStore)
                    } else Single.just(localStore)
                }
                .map {
                    if (viewModel.flowType is LS_CARD_FLOW) {
                        lsStore = it
                    }
                    it
                }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(this::showStore, this::handleStoreError)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) if (LocalFeatureFlipping.isFeatureLsCardEnabled()) {
            onBackPressed()
            return true
        } else injector.releaseSignUpComponent()
        return super.onOptionsItemSelected(item)
    }

    private fun handleStoreError(throwable: Throwable) {
        if (throwable is ShouldPassToTosActivityException) {
            nextStep(true)
        }
        displaySnackbar(throwable.toCommonErrorString(resources), Snackbar.LENGTH_LONG)
    }

    override fun onPause() {
        super.onPause()
        disposable.clear()
        dialog?.dismiss()
    }

    class ShouldPassToTosActivityException : Exception()
}
