package com.intermarche.moninter.ui.account.management.consent

import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDialogFragment
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Lifecycle.Event.ON_START
import androidx.lifecycle.Lifecycle.Event.ON_STOP
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.never
import io.didomi.sdk.Didomi
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import org.mockito.Mockito.any
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.mock
import org.mockito.Mockito.spy
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions


@RunWith(JUnit4::class)
class ConsentManagementCenterTest {

    @get:Rule
    var instantTaskExecutorRule = InstantTaskExecutorRule()
    private val didomi by lazy { spy(Didomi.getInstance()) }
    private lateinit var testActivity: AppCompatActivity
    private lateinit var lifecycleOwner: LifecycleOwner
    private lateinit var lifecycle: LifecycleRegistry
    private lateinit var consentManagementCenter: ConsentManagementCenter

    @Before
    fun setUp() {
        lifecycleOwner = mock(LifecycleOwner::class.java)
        lifecycle = LifecycleRegistry(lifecycleOwner)
        lifecycle.currentState = Lifecycle.State.CREATED
        given(lifecycleOwner.lifecycle).willReturn(lifecycle)

        testActivity = spy(AppCompatActivity())
        given(testActivity.lifecycle).willReturn(lifecycle)
        consentManagementCenter = ConsentManagementCenter(testActivity, didomi)


        given(didomi.isReady).willReturn(true)
        given(didomi.addEventListener(any())).willCallRealMethod()
        given(didomi.removeEventListener(any())).willCallRealMethod()
        doReturn(AppCompatDialogFragment()).`when`(didomi).showPreferences(any())
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(didomi)
    }

    @Test
    fun consentManagementCenterShouldUnregisterListener() {

        lifecycle.handleLifecycleEvent(ON_START)
        verify(didomi).addEventListener(any())

        lifecycle.handleLifecycleEvent(ON_STOP)
        verify(didomi).removeEventListener(any())
    }

    @Test
    fun showConsentManagementCenterShouldCallSdkWhenDidomiReady() {

        consentManagementCenter.showConsentManagementCenter()

        verify(didomi).isReady
        verify(didomi).showPreferences(testActivity)
    }

    @Test
    fun showConsentManagementCenterShouldNoCallSdkWhenDidomiNotReady() {
        given(didomi.isReady).willReturn(false)

        consentManagementCenter.showConsentManagementCenter()

        verify(didomi).isReady
        verify(didomi, never()).showPreferences(any())
    }
}