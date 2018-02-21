package com.intermarche.moninter.ui.account.signup

import android.os.Bundle
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView

abstract class SignUpSuccessBaseActivity(private val signUpMessageRes: Int, private val actionLabel: Int) : BaseActivity(R.layout.signup_success_activity) {

    abstract val onAction: () -> Unit

    protected val button by bindView<LoadingButton>(R.id.signup_success_button)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        findViewById<TextView>(R.id.signup_success_body).apply {
            text = getString(R.string.signup_success_body, intent.getStringExtra("email"))
        }

        findViewById<TextView>(R.id.sign_up_success_message).setText(signUpMessageRes)

        button.apply {
            setText(actionLabel)
            setOnClickListener { onAction() }
        }
    }
}