package com.intermarche.moninter.ui.account

import android.app.Activity
import android.os.Bundle
import android.widget.TextView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor

class SignInActivity : BaseActivity(R.layout.signin_activity) {

    companion object {
        const val EXTRA_TITLE_RESOURCE = "EXTRA_TITLE_RESOURCE"
        const val EXTRA_DESC_RESOURCE = "EXTRA_DESC_RESOURCE"

        fun start(source: Activity, titleId: Int, descId: Int) {
            val intent = source.intentFor<SignInActivity>().apply {
                putExtra(EXTRA_TITLE_RESOURCE, titleId)
                putExtra(EXTRA_DESC_RESOURCE, descId)
            }
            source.startActivity(intent)
        }
    }

    private val descriptionTextView by bindView<TextView>(R.id.signin_description)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.signin_toolbar))

        supportActionBar?.apply {
            setTitle(intent.getIntExtra(EXTRA_TITLE_RESOURCE, R.string.signin_default_title))
            setDisplayShowTitleEnabled(true)
            setDisplayHomeAsUpEnabled(true)
        }
        descriptionTextView.setText(intent.getIntExtra(EXTRA_DESC_RESOURCE, R.string.signin_default_desc))
    }
}