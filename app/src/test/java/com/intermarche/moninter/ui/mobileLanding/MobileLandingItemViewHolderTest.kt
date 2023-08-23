package com.intermarche.moninter.ui.mobileLanding

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItemStyle
import com.intermarche.moninter.domain.mobileLanding.SubText
import com.intermarche.moninter.utils.CoroutinesTestRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class MobileLandingItemViewHolderTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule()

    @ExperimentalCoroutinesApi
    @Test
    fun should_set_subText_font_to_text() {
        runTest {
            val mobileLandingItemViewHolder = MobileLandingItemViewHolder(
                item = MobileLandingItem(
                    value = "test subtext",
                    type = MobileLandingItem.Type.PARAGRAPH,
                    subTexts = listOf(
                        SubText(
                            text = "subtext",
                            style = MobileLandingItemStyle(fontWegiht = MobileLandingItemStyle.FontWeight.BOLD),
                        ),
                    ),
                ),
                backgroundDispatcher = UnconfinedTestDispatcher(),
            )
            delay(100)
            Truth.assertThat(mobileLandingItemViewHolder.text.get())
                .isEqualTo("test <b>subtext</b>")
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_set_subText_font_with_color_to_text() {
        runTest {
            val mobileLandingItemViewHolder = MobileLandingItemViewHolder(
                item = MobileLandingItem(
                    value = "test subtext",
                    type = MobileLandingItem.Type.PARAGRAPH,
                    subTexts = listOf(
                        SubText(
                            text = "subtext",
                            style = MobileLandingItemStyle(
                                fontWegiht = MobileLandingItemStyle.FontWeight.BOLD,
                                color = "#0ED01Z",
                            ),
                        ),
                    ),
                ),
                backgroundDispatcher = UnconfinedTestDispatcher(),
            )
            delay(100)
            Truth.assertThat(mobileLandingItemViewHolder.text.get())
                .isEqualTo("test <font color=\"#0ED01Z\"><b>subtext</b></font>")
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_set_with_color_to_text() {
        runTest {
            val mobileLandingItemViewHolder = MobileLandingItemViewHolder(
                item = MobileLandingItem(
                    value = "test subtext",
                    type = MobileLandingItem.Type.PARAGRAPH,
                    subTexts = listOf(
                        SubText(
                            text = "subtext",
                            style = MobileLandingItemStyle(
                                color = "#0ED01Z",
                            ),
                        ),
                    ),
                ),
                backgroundDispatcher = UnconfinedTestDispatcher(),
            )
            delay(100)
            Truth.assertThat(mobileLandingItemViewHolder.text.get())
                .isEqualTo("test <font color=\"#0ED01Z\">subtext</font>")
        }
    }
}
