package com.intermarche.moninter.ui.home.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.intermarche.moninter.R
import com.intermarche.moninter.R.color
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.NewFeatureCompose
import com.intermarche.moninter.ui.shared.composable.boldIntermarche


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RedoOrderCompose(isNewFeatureSectionVisible: Boolean = true, onRedoOrderClick: () -> Unit) {
    MonInterTheme {
        Box(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Card(elevation = 2.dp,
                 backgroundColor = colorResource(id = color.bluegrey),
                 modifier = Modifier
                         .fillMaxWidth()
                         .clickable { onRedoOrderClick.invoke() },
                 shape = RoundedCornerShape(4.dp)) {
                ConstraintLayout {
                    val (image, newFeature) = createRefs()

                    Image(painterResource(R.drawable.ic_redo_order),
                          modifier = Modifier.constrainAs(image) {
                              top.linkTo(parent.top)
                              bottom.linkTo(parent.bottom)
                              start.linkTo(parent.start)
                          },
                          contentDescription = null)

                    Column(verticalArrangement = Arrangement.SpaceAround,
                           modifier = Modifier.constrainAs(createRef()) {
                               top.linkTo(parent.top, margin = 8.dp)
                               bottom.linkTo(parent.bottom, margin = 8.dp)
                               start.linkTo(image.end, margin = 8.dp)
                               end.linkTo(newFeature.start)
                               width = Dimension.fillToConstraints
                           }) {
                        Text(text = stringResource(id = string.home_redo_order_title),
                             fontFamily = boldIntermarche,
                             fontSize = 14.sp
                        )
                        Text(text = stringResource(id = string.home_redo_order_action),
                             color = colorResource(id = R.color.red_itm),
                             fontFamily = boldIntermarche,
                             fontSize = 14.sp)
                    }
                    if (isNewFeatureSectionVisible) {
                        NewFeatureCompose(modifier = Modifier.constrainAs(newFeature) {
                            top.linkTo(parent.top, margin = 8.dp)
                            end.linkTo(parent.end, margin = 16.dp)
                        })
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewRedoOrderCompose() {
    RedoOrderCompose {}
}