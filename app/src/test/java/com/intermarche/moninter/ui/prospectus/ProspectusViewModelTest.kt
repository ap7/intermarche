package com.intermarche.moninter.ui.prospectus

import android.content.Context
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.ui.prospectus.Data.Domain
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.given
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class)
class ProspectusViewModelTest {

    @Mock private lateinit var onItemClick: ((ProspectusPage) -> Unit)
    @Mock private lateinit var onSinglePageChoosen: ((Int) -> Unit)

    private lateinit var context: Context
    private lateinit var viewModel: ProspectusViewModel
    private val domain = Domain()


    @Before
    fun before() {
        context = RuntimeEnvironment.application
        MockitoAnnotations.initMocks(this)
        viewModel = ProspectusViewModel(title = "Prospectus de ouf",
                                        prospectus = domain.prospectus,
                                        onItemClick = onItemClick,
                                        onSinglePageChoosen = onSinglePageChoosen)
    }

    @Test
    fun should_update_page_position() {
        viewModel.updatePagePosition(2, 4)

        Truth.assertThat(viewModel.pagePositionDisplay.get()).isEqualTo("3-5/5")
    }
}