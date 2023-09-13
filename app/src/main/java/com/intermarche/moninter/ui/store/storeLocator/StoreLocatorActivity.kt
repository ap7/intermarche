package com.intermarche.moninter.ui.store.storeLocator

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.annotation.Keep
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.store.PrivateStoreException
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegate
import com.intermarche.moninter.ui.account.signout.SocialAccountSignoutDelegateImpl
import com.intermarche.moninter.ui.account.signup.legacy.SignUpTypeActivity
import com.intermarche.moninter.ui.loadingDialog
import com.intermarche.moninter.ui.shared.entities.serializable
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.store.SaveStoreITMCartNotEmptyException
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant
import com.intermarche.moninter.ui.store.data.StoreLocatorNavConstant.EXTRA_STORE_TYPE
import com.intermarche.moninter.ui.store.data.StoreType
import com.intermarche.moninter.ui.store.restricted.PrivateStorePasswordDialogFragment
import com.intermarche.moninter.ui.store.storeLocator.storesList.SaveStoreState
import com.intermarche.moninter.ui.utils.error.toCommonErrorString
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

class StoreLocatorActivity :
    BaseActivity(layoutId = R.layout.store_locator_flow_activity),
    PrivateStorePasswordDialogFragment.Callbacks,
    SocialAccountSignoutDelegate by SocialAccountSignoutDelegateImpl() {
    lateinit var storeType: StoreType

    @Inject
    lateinit var searchDelegateFactory: StoreSearchDelegateFactoryProvider
    private val searchDelegate: SearchStoreDelegate by viewModels<SearchStoreDelegateImpl> {
        searchDelegateFactory.create(
            intent.serializable(
                StoreLocatorNavConstant.EXTRA_STORE_LOC_FLOW_TYPE,
            ),
        )
    }

    private val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            handleSocialAccountSignOutPopup(this@StoreLocatorActivity, true)
        }
    }

    private val navHostFragment: NavHostFragment by lazy {
        supportFragmentManager.findFragmentById(R.id.store_locator_fragment_container)
            as NavHostFragment
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        storeType = intent.serializable<StoreType>(EXTRA_STORE_TYPE) as StoreType
        navHostFragment.navController
            .setGraph(R.navigation.store_locator_nav_graph, intent.extras)
        if (searchDelegate.isSocialAccountCompletionFlow()) {
            onBackPressedDispatcher.addCallback(this, backPressedCallback)
        }
    }

    fun saveChosenStore(store: Store, force: Boolean) {
        lifecycleScope.launch {
            val loader = loadingDialog()
            searchDelegate.saveStore(store, storeType, force)
                .collect { state ->
                    when (state) {
                        is SaveStoreState.Error -> {
                            loader.dismiss()
                            manageSaveStoreError(state.store, state.throwable)
                        }
                        SaveStoreState.Loading -> {
                            loader.show()
                        }
                        SaveStoreState.Success -> {
                            loader.dismiss()
                            onStoreSavedSuccess(store)
                        }
                    }
                }
        }
    }

    private fun manageSaveStoreError(store: Store, throwable: Throwable) {
        when (throwable) {
            is SaveStoreITMCartNotEmptyException -> {
                tagManager.tagChangeLocalStoreScreen()
                showAlertDialog {
                    setTitle(getString(R.string.change_store_dialog_title))
                    setMessage(getString(R.string.change_store_dialog_mesage))
                    setNegativeButton(getString(R.string.change_store_dialog_stay)) { _, i ->
                    }
                    setPositiveButton(getString(R.string.change_store_dialog_change)) { _, _ ->
                        tagManager.tagInteractionStoreLocatorPdvSelection()
                        saveChosenStore(
                            store,
                            true,
                        )
                    }
                }
            }
            is PrivateStoreException -> {
                tagManager.tagPrivateStoreCodeScreen()
                PrivateStorePasswordDialogFragment.newInstance(store)
                    .show(supportFragmentManager, "TAG_REQUEST_PASSWORD")
            }

            else -> {
                Timber.e("Store failed to update: $throwable")
                showAlertDialog {
                    setTitle(getString(R.string.error_ws))
                    setMessage(
                        throwable.toCommonErrorString(
                            resources = resources,
                            isWriteOperation = true,
                        ),
                    )
                    setPositiveButton(getString(R.string.ok)) { dialogInterface, _ ->
                        dialogInterface.dismiss()
                    }
                }
            }
        }
    }

    override fun onStoreSaved(store: Store) {
        onStoreSavedSuccess(store)
    }

    private fun onStoreSavedSuccess(store: Store) {
        if (searchDelegate.isSocialAccountCompletionFlow()) {
            goTo(
                SignUpTypeActivity.createIntent(
                    this,
                    isAccountIncompleteFlow = true,
                    isFromStoreLoc = true,
                ),
            )
        } else {
            setResult(
                Activity.RESULT_OK,
                Intent().apply { putExtra(StoreLocatorNavConstant.EXTRA_STORE, store) },
            )
            finish()
        }
    }
}

@Keep
enum class StoreLocFlowType {
    SOCIAL_ACCOUNT_INCOMPLETE, ACCOUNT_CREATION, USUAL_FLOW
}
