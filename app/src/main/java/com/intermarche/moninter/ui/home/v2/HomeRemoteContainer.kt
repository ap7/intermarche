package com.intermarche.moninter.ui.home.v2

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.google.firebase.storage.FirebaseStorage
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.remoteconfig.HomeRemoteRowModel
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.rootView
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.home_remote_config_layout.view.*

class HomeRemoteContainer: RelativeLayout {
    constructor(context: Context) : this(context, null)
    constructor(context: Context, attrs: AttributeSet?) : this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {}
}

internal fun HomeRemoteRowModel.toView(homeActivity: HomeActivity): View {

    val remoteLayoutTemplate = homeActivity.layoutInflater.inflate(R.layout.home_remote_config_layout, homeActivity.rootView, false)

    fun setText(view: TextView, chars: String?) {
        chars?.let { view.text = it } ?: kotlin.run { view.text = "" }

        textColor?.let { view.setTextColor(Color.parseColor("#$it")) }
                ?: view.setTextColor(ContextCompat.getColor(homeActivity, R.color.black))
    }

    setText(remoteLayoutTemplate.rc_config_title, title)
    setText(remoteLayoutTemplate.rc_config_message, message)

    remoteLayoutTemplate.findViewById<TextView>(R.id.rc_config_button).apply {
        text = cta
        setOnClickListener { link?.let { homeActivity.openCustomTab(it) } }
    }

    fun loadRemoteConfigImage(ref: String, imageView: ImageView) {
        if (ref.isNotEmpty()) {
            FirebaseStorage.getInstance().reference.child(ref).downloadUrl.addOnSuccessListener {
                if (!homeActivity.isFinishing && !homeActivity.isDestroyed) {
                    imageView.show()
                    Glide.with(homeActivity).load(it).into(imageView)
                }
            }.addOnFailureListener {
                if (!homeActivity.isFinishing && !homeActivity.isDestroyed) {
                    imageView.go()
                }
            }
        } else {
            imageView.go()
        }
    }

    image?.let {
        loadRemoteConfigImage(it, remoteLayoutTemplate.rc_config_image)
    }

    backgroundImage?.let {
        loadRemoteConfigImage(it, remoteLayoutTemplate.rc_config_background)
    }

    backgroundColor?.let {
        if (it.isNotEmpty()) {
            remoteLayoutTemplate.setBackgroundColor(Color.parseColor("#$it"))
        }
    }

    return remoteLayoutTemplate

}