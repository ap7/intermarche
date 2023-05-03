package com.intermarche.moninter.ui.product.families.endcaps

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetDefaults
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.ModalBottomSheetValue.Expanded
import androidx.compose.material.ModalBottomSheetValue.Hidden
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductCartRendering
import com.intermarche.moninter.ui.product.productcell.previewCell1
import com.intermarche.moninter.ui.product.productcell.previewCell2
import com.intermarche.moninter.ui.shared.views.product.CellProductModel
import com.intermarche.moninter.ui.store.shop.defaultList.DefaultProductListScreen
import com.intermarche.moninter.ui.store.shop.defaultList.ProductListData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun RoundModalBottomSheetCompose(
    sheetOpeningState: Flow<Boolean>,
    onContentVisible: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val modalSheetState = rememberModalBottomSheetState(
        initialValue = Hidden,
        confirmStateChange = { it != ModalBottomSheetValue.HalfExpanded },
        skipHalfExpanded = true
    )
    BackHandler(enabled = modalSheetState.isVisible) {
        coroutineScope.launch {
            modalSheetState.hide()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scrim(
            color = ModalBottomSheetDefaults.scrimColor,
            onDismiss = {
                if (modalSheetState.isVisible && !modalSheetState.isAnimationRunning) {
                    coroutineScope.launch { modalSheetState.hide() }
                }
            },
            visible = modalSheetState.targetValue != Hidden
        )

        ModalBottomSheetLayout(
            modifier = Modifier.padding(top = 64.dp),
            sheetState = modalSheetState,
            sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            sheetBackgroundColor = ItmColors.blueGrey,
            // can not use default scrim because we need a padding on top of the BottomSheet.
            scrimColor = Color.Unspecified,
            sheetContent = content,
            content = {}
        )
    }
    LaunchedEffect(key1 = Unit) {
        coroutineScope.launch {
            sheetOpeningState.collectLatest {
                if (it && !modalSheetState.isVisible)
                    modalSheetState.show()
                else {
                    modalSheetState.hide()
                }
            }
        }
    }
    LaunchedEffect(key1 = modalSheetState.targetValue) {
        if (modalSheetState.targetValue == Expanded) {
            onContentVisible.invoke()
        }
    }
}

@Composable
fun EndCapBottomSheetContent(
    data: ProductListData,
    listener: (CellProductActions, CellProductModel) -> Unit = { _, _ -> }
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
    ) {
        Box(
            Modifier
                .padding(vertical = 16.dp)
                .align(Alignment.CenterHorizontally)
                .requiredSize(width = 32.dp, height = 4.dp)
                .background(color = ItmColors.outline, shape = CircleShape)
        )

        SubtitleB(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            labelRes = string.product_list_shelves_endcap_bloc_title
        )
        ItmDivider()
        DefaultProductListScreen(
            modifier = Modifier
                .background(ItmColors.white),
            list = data.list,
            shoppingListAllowed = data.isUserSignIn,
            listener = listener,
            cellRenderingMode = CellProductCartRendering.END_CAPS_LIST
        )
    }
}

@Composable
private fun Scrim(
    color: Color,
    onDismiss: () -> Unit,
    visible: Boolean
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = TweenSpec()
    )
    val dismissModifier = if (visible) {
        Modifier.pointerInput(Unit) { detectTapGestures { onDismiss() } }
    } else {
        Modifier
    }
    Canvas(
        Modifier
            .fillMaxSize()
            .then(dismissModifier)
    ) {
        drawRect(color = color, alpha = alpha)
    }
}

@Composable
@Preview
fun BottomSheetPreview() {
    MonInterTheme {
        val productListFixture = ProductListData(
            list = listOf(previewCell1, previewCell2),
            isUserSignIn = true
        )
        EndCapBottomSheetContent(productListFixture)
    }
}

@Preview
@Composable
fun PreviewScreen() {
    MonInterTheme {
        val state = MutableStateFlow(false)
        RoundModalBottomSheetCompose(state) {
            val productListFixture = ProductListData(
                list = listOf(previewCell1, previewCell2),
                isUserSignIn = true
            )
            EndCapBottomSheetContent(productListFixture)
        }

        LaunchedEffect(key1 = Unit, block = {
            delay(2000)
            state.emit(true)
        })
    }
}
