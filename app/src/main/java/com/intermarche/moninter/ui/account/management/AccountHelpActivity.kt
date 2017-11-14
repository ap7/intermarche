package com.intermarche.moninter.ui.account.management

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.support.v4.app.ActivityCompat
import android.support.v4.content.ContextCompat
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.intentFor


class AccountHelpActivity : NavigableActivity(R.layout.account_help_activity, 4) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountHelpActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        findViewById<View>(R.id.account_help_call_img).setOnClickListener{ makeCall() }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        if (requestCode == CALL_PHONE_PERMISSION_REQUEST_CODE
                && grantResults.isNotEmpty()
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            makeCall()
        }
    }

    private fun makeCall() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                                              arrayOf(Manifest.permission.CALL_PHONE),
                                              CALL_PHONE_PERMISSION_REQUEST_CODE)
        } else {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + getString(R.string.account_help_call_phone_number)))
            startActivity(intent)
        }
    }
}

private const val CALL_PHONE_PERMISSION_REQUEST_CODE = 10
