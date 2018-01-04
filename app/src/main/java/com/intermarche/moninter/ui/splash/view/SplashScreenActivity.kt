package com.intermarche.moninter.ui.splash.view

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.intermarche.moninter.domain.versioning.isUpdateAvailable
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.splash.SplashViewModel
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject

class SplashScreenActivity : AppCompatActivity() {

    @Inject lateinit var viewModel: SplashViewModel

    private val disposables = CompositeDisposable()


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        checkApplicationUpdate()
    }

    override fun onDestroy() {
        disposables.clear()
        super.onDestroy()
    }


    /* ***************** */
    /*      Private      */
    /* ***************** */

    private fun checkApplicationUpdate() {
        disposables += viewModel.observeAppVersionInfos()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { appVersionInfos ->
                            if (!appVersionInfos.isUpdateAvailable) {
                                openApplication()
                            }
                        },
                        { error ->
                            Timber.w(error)
                            openApplication()
                        }
                )
    }

    private fun openApplication() {
        if (viewModel.isFreshVisitor) {
            goTo(WelcomeActivity.createIntent(this))
        } else {
            goTo(HomeActivity.createIntent(this))
        }
        finish()
    }
}

