package com.intermarche.moninter.ui.cart

import android.content.SharedPreferences
import android.os.Build
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.app.TestApplication
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationAction
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.SHOP
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImage
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.BACKGROUND
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.FOREGROUND
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.mock
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ShoppingCartAnimationViewModelTest {

    @Mock  var mockPreferences: SharedPreferences = mock()

    @Test
    fun should_have_shop_cta_when_animation_has_an_action_with_type_SHOP() {
        // Given
        LocalFeatureFlipping.init(mockPreferences)
        val listener: ShoppingCartAnimationsListener = mock()

        val animation = ShopAnimation(title = "Title",
                                      text = "text",
                                      footerText = "???",
                                      order = 0,
                                      actions = listOf(ShopAnimationAction(
                                              text = "Do something",
                                              value = "shopId",
                                              type = SHOP
                                      )),
                                      images = listOf(
                                              ShopAnimationImage("linkToBackgroundImage", BACKGROUND),
                                              ShopAnimationImage("linkToForegroundImage", FOREGROUND)
                                      ), id = 1)

        // When
        val viewModel = ShoppingCartAnimationViewModel(animation = animation, listener = listener)

        // Then
        assertThat(viewModel.imageUrl).isEqualTo("linkToForegroundImage")
        assertThat(viewModel.backgroundUrl).isEqualTo("linkToBackgroundImage")
        assertThat(viewModel.text.toString()).isEqualTo("text")
        assertThat(viewModel.hasCta).isTrue()
        assertThat(viewModel.getCtaText(RuntimeEnvironment.application)).isEqualTo("Do something")

        viewModel.onCta()
        verify(listener).onGotoShop(eq("shopId"))
        verifyNoMoreInteractions(listener)
    }

    @Test
    fun should_have_web_cta_when_animation_has_an_action_with_type_URL() {
        // Given
        LocalFeatureFlipping.init(mockPreferences)
        val listener: ShoppingCartAnimationsListener = mock()

        val animation = ShopAnimation(title = "Title",
                                      text = "text",
                                      footerText = "???",
                                      order = 1,
                                      actions = listOf(ShopAnimationAction(
                                              text = "Do something",
                                              value = "http://my.itm.url",
                                              type = URL
                                      )),
                                      images = emptyList()
                                      , id = 2)

        // When
        val viewModel = ShoppingCartAnimationViewModel(animation = animation, listener = listener)

        // Then
        assertThat(viewModel.imageUrl).isNull()
        assertThat(viewModel.backgroundUrl).isNull()
        assertThat(viewModel.text.toString()).isEqualTo("text")
        assertThat(viewModel.hasCta).isTrue()
        assertThat(viewModel.getCtaText(RuntimeEnvironment.application)).isEqualTo("Do something")

        viewModel.onCta()
        verify(listener).onGotoUrl(eq("http://my.itm.url"))
        verifyNoMoreInteractions(listener)
    }
}