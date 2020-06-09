package com.intermarche.moninter.ui.home.v2

import android.annotation.SuppressLint
import android.graphics.Color
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.home_remote_config_layout.view.*

@SuppressLint("ViewConstructor")
class HomeRemoteContainer(val homeActivity: HomeActivity, val remoteRowModel: HomeRemoteRowModel) : RelativeLayout(homeActivity) {

    init {
        inflate(homeActivity, R.layout.home_remote_config_layout, this)
        val textColor = remoteRowModel.textColor?.let { Color.parseColor("#$it") }
                ?: ContextCompat.getColor(homeActivity, R.color.black)
        setText(rc_config_title, remoteRowModel.title, textColor)
        setText(rc_config_message, remoteRowModel.message, textColor)


        findViewById<TextView>(R.id.rc_config_button).apply {
            wording = remoteRowModel.cta
            setOnClickListener { remoteRowModel.link?.let { homeActivity.openCustomTab(it) } }
        }

        remoteRowModel.image?.let {
            loadRemoteConfigImage(it, rc_config_image)
        }

        remoteRowModel.backgroundImage?.let {
            loadRemoteConfigImage(it, rc_config_background)
        }

        remoteRowModel.backgroundColor?.let {
            if (it.isNotEmpty()) {
                setBackgroundColor(Color.parseColor("#$it"))
            }
        }

    }


    fun setText(view: TextView, chars: String?, color: Int) {
        chars?.let { view.wording = it } ?: kotlin.run { view.wording = "" }
        view.setTextColor(color)

        remoteRowModel.textColor?.let { view.setTextColor(Color.parseColor("#$it")) }
                ?: view.setTextColor(ContextCompat.getColor(homeActivity, R.color.black))
    }


    fun loadRemoteConfigImage(path: String, imageView: ImageView) {
        if (path.isNotEmpty()) {
            homeActivity.disposables += homeActivity.viewModel.loadRemoteAsset(path)
                    .subscribeOn(ItmSchedulers.io()).observeOn(ItmSchedulers.mainThread())
                    .subscribe({
                                   imageView.show()
                                   Glide.with(homeActivity).load(it).into(imageView)
                               }, {
                                   imageView.go()
                               })
        } else {
            imageView.go()
        }
    }

}
