package com.intermarche.moninter.ui.mobileLanding

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItemStyle
import com.intermarche.moninter.domain.mobileLanding.SubText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class MobileLandingItemViewHolderTest {

    private fun buildTextItemWithFontWeight(fontWeight: MobileLandingItemStyle.FontWeight) =
        MobileLandingItem(
            value = "test",
            type = MobileLandingItem.Type.PARAGRAPH,

            style = MobileLandingItemStyle(fontWegiht = fontWeight)

        )

    @ExperimentalCoroutinesApi
    @Before
    fun setup() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_set_bold_font_to_text() {
        runTest {
            val mobileLandingItemViewHolder = MobileLandingItemViewHolder(
                item = buildTextItemWithFontWeight(MobileLandingItemStyle.FontWeight.BOLD),
                backgroundDispatcher = StandardTestDispatcher()
            )
            delay(100)
            Truth.assertThat(mobileLandingItemViewHolder.text.get()).isEqualTo("<b>test</b>")
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_set_italic_font_to_text() {
        runTest {
            val mobileLandingItemViewHolder = MobileLandingItemViewHolder(
                item = buildTextItemWithFontWeight(MobileLandingItemStyle.FontWeight.ITALIC),
                backgroundDispatcher = StandardTestDispatcher()
            )
            delay(100)
            Truth.assertThat(mobileLandingItemViewHolder.text.get()).isEqualTo("<i>test</i>")
        }
    }

    @ExperimentalCoroutinesApi
    @Test
    fun should_set_underline_font_to_text() {
        runTest {
            val mobileLandingItemViewHolder = MobileLandingItemViewHolder(
                item = buildTextItemWithFontWeight(MobileLandingItemStyle.FontWeight.UnderLine),
                backgroundDispatcher = StandardTestDispatcher()
            )
            delay(100)
            Truth.assertThat(mobileLandingItemViewHolder.text.get()).isEqualTo("<u>test</u>")
        }
    }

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
                            style = MobileLandingItemStyle(fontWegiht = MobileLandingItemStyle.FontWeight.BOLD)
                        )
                    )
                ),
                backgroundDispatcher = StandardTestDispatcher()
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
                                color = "#0ED01Z"
                            )
                        )
                    )
                ),
                backgroundDispatcher = StandardTestDispatcher()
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
                                color = "#0ED01Z"
                            )
                        )
                    )
                ),
                backgroundDispatcher = StandardTestDispatcher()
            )
            delay(100)
            Truth.assertThat(mobileLandingItemViewHolder.text.get())
                .isEqualTo("test <font color=\"#0ED01Z\">subtext</font>")
        }
    }
}
