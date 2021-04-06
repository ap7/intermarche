package com.intermarche.moninter.ui


import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber


class SignOutActivity : BaseActivity() {
    companion object {
        const val RESET_DATA_KEY = "reset_data_key"
        fun createIntent(source: Context, isResetData: Boolean = false): Intent {
            return source.intentFor<SignOutActivity>().apply {
                putExtra(RESET_DATA_KEY, isResetData)
            }
        }
    }


    val disposable = CompositeDisposable()
    var isResetData: Boolean = false
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        signOutViewModel = getViewModel {
            signOutViewModelFactory.supply(null)
        }
        isResetData = intent.getBooleanExtra(RESET_DATA_KEY, false)
        signOutViewModel.signOutObsevable()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    showCustomTabSignOut()
                }, {
                    Timber.e(it.toString())
                })
    }

    override fun onResume() {
        super.onResume()
    }

    @SuppressLint("CheckResult")
    override fun onSignOut() {
        if (isResetData) {
            disposable += resetUserData()
        } else {
            goTo(HomeActivity.createIntent(this, true))
            finish()
        }

    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }
}
