package com.intermarche.moninter.ui.product.details

import android.os.Bundle
import androidx.activity.viewModels
import androidx.databinding.ObservableArrayList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.PreferencesNutritionLisitingActvityBinding
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.product.ProductInnitQualificationViewModel
import com.intermarche.moninter.ui.product.ScoreInnitViewModel
import com.intermarche.moninter.ui.product.ScoreInnitViewModel.Companion
import com.intermarche.moninter.utils.injector
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.schedulers.Schedulers
import timber.log.Timber
import javax.inject.Inject


class PreferencesNutritionInnitListingActivity() : BaseActivity(layoutId = R.layout.preferences_nutrition_lisiting_actvity){
    @Inject lateinit var factory :PreferencesNutritionInnitListingViewModelFactory
    val binding by  bind<PreferencesNutritionLisitingActvityBinding>(R.id.preferences_innit_listing)
    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        val viewModel by viewModels<PreferencesNutritionInnitListingViewModel> { factory }
        binding.model=viewModel
        viewModel.setPreferences()

    }

}

class PreferencesNutritionInnitListingViewModelFactory(private val scoreLevelsRepository: ScoreLevelsRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return PreferencesNutritionInnitListingViewModel(scoreLevelsRepository = scoreLevelsRepository ) as T
    }
}

class PreferencesNutritionInnitListingViewModel(private val scoreLevelsRepository: ScoreLevelsRepository):ViewModel(){
    private val disposable = CompositeDisposable()
    val preferencesInnit = ObservableArrayList<ProductInnitQualificationViewModel>()
    fun setPreferences(){
        disposable+= scoreLevelsRepository.getQualificationsInnit()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .flatMapObservable {
                    Observable.fromIterable(it)
                }
                .map {
                    ProductInnitQualificationViewModel(first = false,pictoUrl = "${ BuildConfig.CDN_URL}${it.picto}.png",label = it.display).apply {
                        isVisible.set(true)
                    }
                }
                .subscribe({
                               preferencesInnit.add(it)
                           },{
                    Timber.e(it.toString())
                },{
                    Timber.e("size : ${preferencesInnit.size}")
                })
    }

    override fun onCleared() {
        disposable.clear()
        super.onCleared()
    }
}