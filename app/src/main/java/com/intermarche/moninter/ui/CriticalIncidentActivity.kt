package com.intermarche.moninter.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.incidents.IncidentsUseCase
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.utils.injector
import javax.inject.Inject
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CriticalIncidentActivity : ComponentActivity() {
    @Inject
    lateinit var incidentsUseCase: IncidentsUseCase

    companion object {
        private const val title_arg_key = "title"
        private const val message_arg_key = "message"
        fun createIntent(source: Context, message: String, title: String?): Intent {
            return Intent(source, CriticalIncidentActivity::class.java)
                .run {
                    if (title != null) putExtra(title_arg_key, title)
                    putExtra(message_arg_key, message)
                }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        val title = intent?.getStringExtra(title_arg_key)
        val message = intent?.getStringExtra(message_arg_key)
        if (message == null) finish()
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                incidentsUseCase.globalIncident.collectLatest {
                    if (it == null) finish()
                }
            }
        }
        setContent {
            CriticalIncidentComposable(title = title, message = message!!)
        }
    }

    override fun onBackPressed() {
        finishAffinity()
    }
}

@Composable
fun CriticalIncidentComposable(title: String?, message: String) {
    MonInterTheme {
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(painter = painterResource(id = R.drawable.ic_alert), contentDescription = "")
            Spacer(modifier = Modifier.padding(16.dp))
            if (title != null) {
                Text(text = title, style = ItmTextStyles.subtitleB)
            }
            Spacer(modifier = Modifier.padding(8.dp))
            Text(text = message, Modifier.fillMaxWidth())
        }
    }
}
