package com.intermarche.moninter.ui.favourite.ocr

import android.graphics.Bitmap
import androidx.databinding.Observable
import androidx.databinding.ObservableArrayList
import androidx.databinding.ObservableField
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.favourite.memo.UserMemoCrudUseCase
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

class OCRViewModelFactory(
    private val userProfile: UserProfile,
    private val userMemoCrudUseCase: UserMemoCrudUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel?> create(modelClass: Class<T>): T {
        return OCRViewModel(userProfile, userMemoCrudUseCase) as T
    }
}

class OCRViewModel(userProfile: UserProfile, private val userMemoCrudUseCase: UserMemoCrudUseCase) :
    ViewModel() {
    val imageResult: ObservableField<Bitmap?> = ObservableField()

    init {
        imageResult.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                runTextRecognition()
            }
        })
    }

    val resultOcrListItem: ObservableArrayList<ResultOcrItemViewHolder> = ObservableArrayList()

    private val _onImageCapturedClicked: MutableLiveData<Unit> = MutableLiveData()
    val onImageCapturedClicked: LiveData<Unit> = _onImageCapturedClicked
    fun onImageCaptureClick() {
        _onImageCapturedClicked.value = Unit
    }

    private val _onRetakeImageClicked: MutableLiveData<Unit> = MutableLiveData()
    val onRetakeImageClicked: LiveData<Unit> = _onRetakeImageClicked
    fun onRetakeImageClicked() {
        _onRetakeImageClicked.value = Unit
    }

    private val _onRecognitionCompleted: MutableLiveData<List<String>> = MutableLiveData()
    val onRecognitionCompleted: LiveData<List<String>> = _onRecognitionCompleted

    fun onImageUsedCaptureClick() {
        runTextRecognition()
    }

    private fun runTextRecognition() {
        imageResult.get()?.let { it ->
            val image = InputImage.fromBitmap(it, 0)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            recognizer.process(image)
                .addOnSuccessListener { texts ->
                    resultOcrListItem.clear()
                    val result = texts.recognitionProcess()
                    result.map {
                        resultOcrListItem.add(ResultOcrItemViewHolder(text = it))
                    }
                    _onRecognitionCompleted.value = result
                }
                .addOnFailureListener { e -> // Task failed with an exception
                    e.printStackTrace()
                }
        }

    }

    private val _onAddMemoItemClicked: MutableLiveData<Unit> = MutableLiveData()
    val onAddMemoItemClicked: LiveData<Unit> = _onAddMemoItemClicked
    fun onAddMemoItemClick() {
        _onAddMemoItemClicked.value = Unit
    }

    private var accountId = userProfile.getAuthProfile()?.accountId
    val compositeDisposable = CompositeDisposable()

    fun addItemMemo() {
        if (resultOcrListItem.size != 0) {
            for (i in resultOcrListItem.indices) {
                if (resultOcrListItem[i].checked.get()) {
                    val textItemMemoValue = resultOcrListItem[i].text
                    Timber.d("Memo => $textItemMemoValue")
                    accountId?.let {
                        compositeDisposable += userMemoCrudUseCase.insertUserMemo(
                            it,
                            textItemMemoValue
                        ).observeOn(
                            AndroidSchedulers.mainThread()
                        ).subscribe()
                    }
                }
            }
        }
    }

    override fun onCleared() {
        compositeDisposable.clear()
        super.onCleared()
    }
}
