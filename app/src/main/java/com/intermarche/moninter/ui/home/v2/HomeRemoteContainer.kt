package com.intermarche.moninter.ui.home.v2

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.net.Uri
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.ContextCompat
import androidx.databinding.*
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.SimpleTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.material.card.MaterialCardView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel
import com.intermarche.moninter.domain.remoteconfig.RemoteAssetsRepo
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.utils.toColor
import com.intermarche.moninter.utils.FontProvider
import com.intermarche.moninter.utils.convertPixelToDp
import com.intermarche.moninter.utils.dpToPx
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber


class HomeRemoteCardViewModel(val remoteRowModel: HomeRemoteRowModel, val remoteAssetsRepo: RemoteAssetsRepo, val onCtaClicked: (uri: Uri) -> Unit) {
    val compositeDisposable = CompositeDisposable()
    val titleVisible: ObservableBoolean = ObservableBoolean(!remoteRowModel.title.isNullOrBlank())
    val messageVisible: ObservableBoolean = ObservableBoolean(!remoteRowModel.message.isNullOrBlank())
    val buttonHorizontalBias: ObservableFloat = ObservableFloat(getHorizntalBiasByKey(remoteRowModel.buttonPosition
            ?: "end"))
    val buttonColorTint: ObservableField<Int?> = ObservableField(remoteRowModel.buttonColor?.toColor())

    val cardBackgroundColor: ObservableInt = ObservableInt(remoteRowModel.backgroundColor.toColor(Color.WHITE))
    val textColor: ObservableInt = ObservableInt(remoteRowModel.textColor.toColor(Color.BLACK))
    val hasStroke: ObservableBoolean = ObservableBoolean(false)
    val buttonTextColor: ObservableInt = ObservableInt(remoteRowModel.buttonTextColor.toColor(Color.WHITE))
    val strokeColor: ObservableInt = ObservableInt(remoteRowModel.strokeColor.toColor(-1))

    val imageBackgroundImage: ObservableString = ObservableString("").apply {
        remoteRowModel.backgroundImage?.let {
            loadRemoteImage(it, this)
        }
    }
    val imageMessage: ObservableString = ObservableString("").apply {
        remoteRowModel.image?.let {
            loadRemoteImage(it, this)
        }

    }
    val ctaVisible = ObservableBoolean(!remoteRowModel.cta.isNullOrBlank())
    init {
        strokeColor.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                hasStroke.set(strokeColor.get() != -1)
            }
        })
    }

    private fun loadRemoteImage(key: String, observableString: ObservableString) {
        compositeDisposable += remoteAssetsRepo.fetchRemoteAsset(key)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .map { it.toString() }
                .subscribe({
                    observableString.set(it)
                }, {
                    Timber.e(it.toString())

                })
    }

    fun onClick() {
        remoteRowModel.link?.let {
            onCtaClicked(Uri.parse(it))
        }
    }

}

@BindingAdapter("isMessageBold")
fun updateMessageStyle(textView: TextView,isBold:Boolean){
    textView.context?.let {
        textView.typeface= FontProvider.getFont(textView.context,FontProvider.FontType.INTER, if (isBold) Typeface.BOLD else Typeface.NORMAL)
    }
}



@BindingAdapter("alignTextButton")
fun setAlignTextButton(view: View, alignTextButton: Boolean) {
    val constraintLayout = (view.parent as? ConstraintLayout) ?: return
    with(ConstraintSet()) {
        clone(constraintLayout)
        clear(view.id, ConstraintSet.START)
        if (!alignTextButton) {
            connect(view.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
            view.setPadding(view.context.dpToPx(16F).toInt(), 0, view.context.dpToPx(16F).toInt(), 0)
        } else {
            connect(view.id, ConstraintSet.START, R.id.cta, ConstraintSet.START)
            view.setPadding(0, 0, view.context.dpToPx(16F).toInt(), 0)

        }
        applyTo(constraintLayout)
    }

}

@BindingAdapter("imageUrlStart")
fun setImageUrlStart(textView: TextView, imageUrl: String) {
    Glide.with(textView.getContext())
            .load(imageUrl)
            .into(object : SimpleTarget<Drawable>(100, 100) {
                override fun onResourceReady(resource: Drawable?, transition: Transition<in Drawable>?) {
                    textView.setCompoundDrawablesWithIntrinsicBounds(resource, null, null, null)

                }

            })
}

@BindingAdapter("hasStroke")
fun hasStroke(cardView: MaterialCardView, hasStroke: Boolean) {
    if (hasStroke) {
        cardView.strokeWidth = cardView.context.convertPixelToDp(1)
    } else {
        cardView.strokeWidth = 0
    }
}

@BindingAdapter("textAlignment")
fun setTextAlignment(textView: TextView, textAlignment: String?) {
    when (textAlignment) {
        "center" -> textView.textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        "start" -> textView.textAlignment = TextView.TEXT_ALIGNMENT_TEXT_START
        "end" -> textView.textAlignment = TextView.TEXT_ALIGNMENT_TEXT_END
    }
}

enum class HomeRemoteCardItemPosition(val key: String, val constraintBias: Float) {
    Center(key = "center", constraintBias = 0.5F),
    Top(key = "end", constraintBias = 1.0F),
    Start(key = "start", constraintBias = 0.0F)

}

fun getHorizntalBiasByKey(key: String): Float {
    return HomeRemoteCardItemPosition.values().firstOrNull { it.key == key }?.constraintBias
            ?: 1.0F
}


