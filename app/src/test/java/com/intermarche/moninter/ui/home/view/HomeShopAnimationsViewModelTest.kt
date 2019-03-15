package com.intermarche.moninter.ui.home.view

import android.widget.LinearLayout
import com.google.common.truth.Truth
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationAction
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.SHOP
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImage
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.BACKGROUND
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType.FOREGROUND
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.withPredicates
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class HomeShopAnimationsViewModelTest {
    val listener: HomeShopAnimationsListener = mock()
    private fun model(animations: List<ShopAnimation>) = HomeShopAnimationsViewModel(animations, listener)


    @Test
    fun should_bind_horizontal_layout_when_1_animation() {
        //Given
        val animation1 = shopAnimation(text = "My fullText animation")
        val animations = listOf(animation1)
        val layoutId = R.layout.home_shop_animations_item_horizontal
        //When
        val model = model(animations)

        //Then
        Truth.assertThat(model.animations).hasSize(1)
        Truth.assertThat(model.animations).withPredicates().contains { viewModel ->
            viewModel is HomeShopAnimationsItemViewModel
                    && viewModel.animation == animation1
                    && viewModel.layout == layoutId
        }
        Truth.assertThat(model.orientation).isEqualTo(LinearLayout.VERTICAL)

    }

    @Test
    fun should_bind_vertical_layout_when_2_animations() {
        //Given
        val animation1 = shopAnimation(text = "My fullText animation")
        val animation2 = shopAnimation(text = "My fullText animation 2 ")
        val animations = listOf(animation1, animation2)
        val layoutId = R.layout.home_shop_animations_item_vertical
        //When
        val model = model(animations)

        //Then
        Truth.assertThat(model.animations).hasSize(2)
        Truth.assertThat(model.animations).withPredicates().contains { viewModel ->
            viewModel is HomeShopAnimationsItemViewModel
                    && viewModel.animation == animation1
                    && viewModel.layout == layoutId
        }
        Truth.assertThat(model.animations).withPredicates().contains { viewModel ->
            viewModel is HomeShopAnimationsItemViewModel
                    && viewModel.animation == animation2
                    && viewModel.layout == layoutId
        }
        Truth.assertThat(model.orientation).isEqualTo(LinearLayout.HORIZONTAL)
    }

    @Test
    fun should_bind_vertical_layout_when_more_than_2_animations() {
        //Given
        val animation1 = shopAnimation(text = "My fullText animation")
        val animation2 = shopAnimation(text = "My fullText animation 2 ")
        val animation3 = shopAnimation(text = "My fullText animation 2 ")
        val animations = listOf(animation1, animation2, animation3)
        val layoutId = R.layout.home_shop_animations_item_vertical
        //When
        val model = model(animations)

        //Then
        Truth.assertThat(model.animations).hasSize(3)
        Truth.assertThat(model.animations).withPredicates().contains { viewModel ->
            viewModel is HomeShopAnimationsItemViewModel
                    && viewModel.animation == animation1
                    && viewModel.layout == layoutId
        }
        Truth.assertThat(model.animations).withPredicates().contains { viewModel ->
            viewModel is HomeShopAnimationsItemViewModel
                    && viewModel.animation == animation2
                    && viewModel.layout == layoutId
        }
        Truth.assertThat(model.orientation).isEqualTo(LinearLayout.HORIZONTAL)
    }

    @Test
    fun should_have_empty_view_when_animation_is_empty() {
        //When
        val model = model(emptyList())

        //Then
        Truth.assertThat(model.animations).hasSize(0)

    }

    /* *****************************************************
     * Test homeShopAnimationsItem
     * *****************************************************/
    @Test
    fun should_have_web_cta_when_has_animation_URL() {
        //Given
        val urlBackground = "http://monimage.com"
        val urlForeground = "http://monimage.com"
        val urlCTA = "http://www.google.com"
        val text = "fullText animation"
        val actionType = URL

        val shopAnimation = ShopAnimation(
                title = "title",
                text = text,
                footerText = "footer",
                order = 1,
                images = listOf(ShopAnimationImage(url = urlBackground, type = BACKGROUND),
                                ShopAnimationImage(url = urlForeground, type = FOREGROUND)),
                actions = listOf(ShopAnimationAction(type = actionType, text = "fullText du lien", value = urlCTA)))
        val animations = listOf(shopAnimation)

        //When
        val model = model(animations)

        //Then
        Truth.assertThat(model.animations).hasSize(1)
        Truth.assertThat(model.animations).withPredicates().contains { viewModel ->
            viewModel is HomeShopAnimationsItemViewModel
                    && viewModel.animation == shopAnimation
                    && viewModel.backgroundUrl == urlBackground
                    && viewModel.foregroundUrl == urlForeground
                    && viewModel.text == text
                    && viewModel.currentAction != null
                    && viewModel.currentAction?.value == urlCTA
                    && viewModel.currentAction?.type == actionType
        }

        val itemViewModel: HomeShopAnimationsItemViewModel = model.animations[0] as HomeShopAnimationsItemViewModel
        itemViewModel.onLaunchAction()

    }


    @Test
    fun should_have_shop_cta_when_has_animation_SHOP() {
        //Given
        val urlBackground = "http://monimage.com"
        val urlForeground = "http://monimage.com"
        val valueCTA = "1130"
        val text = "fullText animation"
        val actionType = SHOP

        val shopAnimation = ShopAnimation(
                title = "title",
                text = text,
                footerText = "footer",
                order = 1,
                images = listOf(ShopAnimationImage(url = urlBackground, type = BACKGROUND),
                                ShopAnimationImage(url = urlForeground, type = FOREGROUND)),
                actions = listOf(ShopAnimationAction(type = actionType, text = "fullText du lien", value = valueCTA)))
        val animations = listOf(shopAnimation)

        //When
        val model = model(animations)

        //Then
        Truth.assertThat(model.animations).hasSize(1)
        Truth.assertThat(model.animations).withPredicates().contains { viewModel ->
            viewModel is HomeShopAnimationsItemViewModel
                    && viewModel.animation == shopAnimation
                    && viewModel.backgroundUrl == urlBackground
                    && viewModel.foregroundUrl == urlForeground
                    && viewModel.text == text
                    && viewModel.currentAction != null
                    && viewModel.currentAction?.value == valueCTA
                    && viewModel.currentAction?.type == actionType
        }

        val itemViewModel: HomeShopAnimationsItemViewModel = model.animations[0] as HomeShopAnimationsItemViewModel
        itemViewModel.onLaunchAction()

    }


    private fun shopAnimation(title: String = "Title", text: String = "Text", position: Int = 1) = ShopAnimation(
            title = title,
            text = text,
            footerText = "footer",
            order = position,
            images = listOf(ShopAnimationImage(url = "http://monimage.com", type = BACKGROUND)),
            actions = listOf(ShopAnimationAction(type = SHOP, text = "fullText du lien", value = "54"))
    )


}