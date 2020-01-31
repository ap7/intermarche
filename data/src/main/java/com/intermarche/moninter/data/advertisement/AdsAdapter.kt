package com.intermarche.moninter.data.advertisement

import android.os.Bundle
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable

abstract class AdsAdapter {

    abstract fun loadBanner(params: Bundle) : Single<Banner>

    abstract fun clear()

}
