package com.intermarche.moninter.startup

import android.os.Build
import androidx.lifecycle.testing.TestLifecycleOwner
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class RemoteConfigSyncerStartWorkerTest {
    @Mock
    lateinit var remoteConfigContract: RemoteConfigContract

    @Mock
    lateinit var remoteConfigSyncer: RemoteConfigSyncer

    @Mock
    lateinit var exceptionReporter: ExceptionReporter

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    private val testLifecycleOwner = TestLifecycleOwner()

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
    }

    private val _onFetchFinished: MutableStateFlow<Result<Boolean>> =
        MutableStateFlow(Result.success(false))
    private val onFetchFinished: StateFlow<Result<Boolean>> = _onFetchFinished

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `does sync started  when fetch succeed`() {
        runTest {
            given(remoteConfigContract.onFetchFinished).willReturn(onFetchFinished)
            val worker = RemoteConfigSyncerStartWorker(
                remoteConfigContract,
                remoteConfigSyncer,
                exceptionReporter,
            )
            worker.setup(testLifecycleOwner.lifecycle)
            _onFetchFinished.value = Result.success(true)
            verify(remoteConfigSyncer).doSync()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `does sync not started  when fetch not happen`() {
        runTest {
            given(remoteConfigContract.onFetchFinished).willReturn(onFetchFinished)
            val worker = RemoteConfigSyncerStartWorker(
                remoteConfigContract,
                remoteConfigSyncer,
                exceptionReporter,
            )
            worker.setup(testLifecycleOwner.lifecycle)
            verifyNoInteractions(remoteConfigSyncer)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `does sync not started  when fetch error`() {
        runTest {
            given(remoteConfigContract.onFetchFinished).willReturn(onFetchFinished)
            val worker = RemoteConfigSyncerStartWorker(
                remoteConfigContract,
                remoteConfigSyncer,
                exceptionReporter,
            )
            worker.setup(testLifecycleOwner.lifecycle)
            _onFetchFinished.value = Result.failure(Throwable("Fetch failed"))
            verifyNoInteractions(remoteConfigSyncer)
        }
    }
}
