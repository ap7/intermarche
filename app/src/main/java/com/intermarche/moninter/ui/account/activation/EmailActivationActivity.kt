package com.intermarche.moninter.ui.account.activation

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.activity_activation_email.*
import timber.log.Timber
import javax.inject.Inject

class EmailActivationActivity : AppCompatActivity() {
    @Inject
    lateinit var viewModel: EmailActivationViewModel
    val compositeDisposable = CompositeDisposable()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_activation_email)
        injector.appComponent().inject(this)
        intent?.data?.lastPathSegment?.let {
            compositeDisposable.add(
                    viewModel.activateEmail(it)
                            .subscribe(
                                    {
                                        progress.go(true)
                                    }, {
                                        progress.go(true)
                                        Timber.e(it.toString())
                                    }))
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        compositeDisposable.dispose()
    }

}
