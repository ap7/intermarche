package com.intermarche.moninter.ui.account

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.v7.widget.Toolbar
import android.widget.Button
import android.widget.TextView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

class SignUpSuccessActivity : BaseActivity(R.layout.signup_success_activity) {

    companion object {
        fun start(source: Activity, email: String) {
            val intent = source.intentFor<SignUpSuccessActivity>().putExtra("email", email)
            source.startActivity(intent)
        }

        fun createIntent(source: Activity, email: String): Intent {
            return source.intentFor<SignUpSuccessActivity>().putExtra("email", email)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val toolbar = findViewById<Toolbar>(R.id.signup_success_toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)

        val body = findViewById<TextView>(R.id.signup_success_body)
        body.text = getString(R.string.signup_success_body, intent.getStringExtra("email"))

        val button = findViewById<Button>(R.id.signup_success_button)
        button.setOnClickListener { goTo(HomeActivity.createIntent(this)) }
    }
}