package com.intermarche.moninter.ui.home.v2

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.net.Uri
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.databinding.BindingAdapter
import androidx.databinding.Observable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableFloat
import androidx.databinding.ObservableInt
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.SimpleTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.material.card.MaterialCardView
import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel
import com.intermarche.moninter.domain.remoteconfig.RemoteAssetsRepo
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor
import com.intermarche.moninter.utils.convertPixelToDp
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber

abstract class HomeRemoteContainer(open val remoteRowModel: HomeRemoteRowModel) :
    AutobindedViewModel

class HomeRemoteBannerViewModel(
    override val remoteRowModel: HomeRemoteRowModel,
    val onCtaClicked: (uri: Uri) -> Unit,
    override val layout: Int = R.layout.home_remote_config_banner_layout,
    override val variable: Int = BR.model,
) : HomeRemoteContainer(remoteRowModel = remoteRowModel) {
    val compositeDisposable = CompositeDisposable()
    val imageBackgroundImage: ObservableString =
        ObservableString("${BuildConfig.CDN_URL}${remoteRowModel.backgroundImage}")

    fun onClick() {
        remoteRowModel.link?.let {
            onCtaClicked(Uri.parse(it))
        }
    }
}

class HomeRemoteCardViewModel(
    override val remoteRowModel: HomeRemoteRowModel,
    val remoteAssetsRepo: RemoteAssetsRepo,
    val onCtaClicked: (uri: Uri) -> Unit,
    override val layout: Int = R.layout.home_remote_config_card_layout,
    override val variable: Int = BR.model,
) : HomeRemoteContainer(remoteRowModel = remoteRowModel) {
    val compositeDisposable = CompositeDisposable()
    val titleVisible: ObservableBoolean = ObservableBoolean(!remoteRowModel.title.isNullOrBlank())
    val messageVisible: ObservableBoolean =
        ObservableBoolean(!remoteRowModel.message.isNullOrBlank())
    val guidelinePercent: ObservableFloat = ObservableFloat(remoteRowModel.textGuideLine)
    val buttonHorizontalBias: ObservableFloat = ObservableFloat(
        getHorizntalBiasByKey(
            remoteRowModel.buttonPosition
                ?: "end",
        ),
    )
    val buttonColorTint: ObservableField<Int?> =
        ObservableField(remoteRowModel.buttonColor?.toColor())

    val cardBackgroundColor: ObservableInt =
        ObservableInt(remoteRowModel.backgroundColor.toColor(Color.WHITE))
    val textColor: ObservableInt = ObservableInt(remoteRowModel.textColor.toColor(Color.BLACK))
    val hasStroke: ObservableBoolean = ObservableBoolean(false)
    val buttonTextColor: ObservableInt =
        ObservableInt(remoteRowModel.buttonTextColor.toColor(Color.WHITE))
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
    val ctaVisible =
        ObservableBoolean(
            (
                !remoteRowModel.cta.isNullOrBlank() &&
                    !remoteRowModel.link.isNullOrBlank()
                ) &&
                remoteRowModel.textGuideLine < 1.0,
        )

    val isClickable = ObservableBoolean(
        !remoteRowModel.link.isNullOrBlank(),
    )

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

@BindingAdapter("alignTextButton")
fun setAlignTextButton(view: View, alignTextButton: Boolean) {
    val constraintLayout = (view.parent as? ConstraintLayout) ?: return
    with(ConstraintSet()) {
        clone(constraintLayout)
        clear(view.id, ConstraintSet.START)
        if (!alignTextButton) {
            connect(view.id, ConstraintSet.START, ConstraintSet.PARENT_ID, ConstraintSet.START)
        } else {
            connect(view.id, ConstraintSet.START, R.id.message, ConstraintSet.START)
        }
        applyTo(constraintLayout)
    }
}

@BindingAdapter("imageUrlStart")
fun setImageUrlStart(textView: TextView, imageUrl: String) {
    Glide.with(textView.getContext())
        .load(imageUrl)
        .into(object : SimpleTarget<Drawable>(100, 100) {
            override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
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

enum class HomeRemoteCardItemPosition(val key: String, val constraintBias: Float) {
    Center(key = "center", constraintBias = 0.5F),
    Top(key = "end", constraintBias = 1.0F),
    Start(key = "start", constraintBias = 0.0F),
}

fun getHorizntalBiasByKey(key: String): Float {
    return HomeRemoteCardItemPosition.values().firstOrNull { it.key == key }?.constraintBias
        ?: 1.0F
}
