package com.jamshid.smoothr.feature.productselect

import ConfigGroup
import ConfigOption
import SelectionType
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.jamshid.smoothr.core.navigation.CustomNavController
import com.jamshid.smoothr.core.navigation.Screen
import com.jamshid.smoothr.domain.data.Product
import com.jamshid.smoothr.domain.data.SingleItem
import com.jamshid.smoothr.domain.repository.BasketRepository

@Composable
fun ProductSelectScreen(
    navController: CustomNavController
) {
    val products = remember {
        listOf(
            Product("1", "Water", 1.5, emptyList()), // No config

            Product(
                "2", "Pizza Margherita", 8.0,
                configGroups = listOf(
                    ConfigGroup(
                        "size", "Size", SelectionType.SINGLE, listOf(
                            ConfigOption("s_s", "Small (20cm)", 0.0),
                            ConfigOption("s_m", "Medium (28cm)", 2.0),
                            ConfigOption("s_l", "Large (32cm)", 4.0)
                        )
                    ),
                    ConfigGroup(
                        "toppings", "Extra Toppings", SelectionType.MULTIPLE, listOf(
                            ConfigOption("t_ch", "Extra Cheese", 1.5),
                            ConfigOption("t_mu", "Mushrooms", 1.0),
                            ConfigOption("t_ba", "Bacon", 2.0)
                        )
                    )
                )
            ),

            Product(
                "3", "Burger Menu", 10.0,
                configGroups = listOf(
                    ConfigGroup(
                        "side", "Choose Side", SelectionType.SINGLE, listOf(
                            ConfigOption("side_f", "Fries", 0.0), // Free
                            ConfigOption("side_s", "Salad", 1.0)  // +1.0
                        )
                    ),
                    ConfigGroup(
                        "drink", "Choose Drink", SelectionType.SINGLE, listOf(
                            ConfigOption("dr_c", "Cola", 0.0),
                            ConfigOption("dr_w", "Water", 0.0)
                        )
                    ),
                    ConfigGroup(
                        "sauce", "Sauces", SelectionType.MULTIPLE, listOf(
                            ConfigOption("sc_k", "Ketchup", 0.5),
                            ConfigOption("sc_m", "Mayo", 0.5)
                        )
                    )
                )
            )
        )
    }

    var fabPosition by remember { mutableStateOf(Offset.Zero) }

    val animatingPrices = remember { mutableStateListOf<AnimatingPriceData>() }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    fabPosition = coordinates.positionInRoot()
                },
                onClick = { navController.navigate(Screen.Basket) }
            ) { Text("Go to Basket (${BasketRepository.items.size})") }
        }
    ) { p ->
        LazyColumn(contentPadding = p) {
            items(products) { product ->
                var pricePositionInRoot by remember { mutableStateOf(Offset.Zero) }
                Row(modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable {
                        if (product.hasConfigs) {
                            navController.navigate(Screen.ProductConfiguration(product))
                        } else {
                            BasketRepository.addItem(SingleItem(product))
                            animatingPrices.add(
                                AnimatingPriceData(
                                    id = System.nanoTime(),
                                    startOffset = pricePositionInRoot,
                                    text = "$${product.basePrice}"
                                )
                            )
                        }
                    }) {
                    Text(modifier = Modifier.weight(1f), text = product.name)
                    Text(modifier = Modifier.onGloballyPositioned { coordinates ->
                        pricePositionInRoot = coordinates.positionInRoot()
                    }, text = "$${product.basePrice}")
                }
            }
        }
    }
    animatingPrices.forEach { item ->
        FlyingPrice(
            data = item,
            targetPosition = fabPosition,
            onAnimationFinished = {
                animatingPrices.remove(item)
            }
        )
    }
}

/**
 * animation only added for case when no config is set
 * to cover both case we can move fab to parent or just pass fab position to parent then get callback for item pressed and animate
 */
@Composable
fun FlyingPrice(
    data: AnimatingPriceData,
    targetPosition: Offset,
    onAnimationFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(data.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
        )
        onAnimationFinished()
    }

    val p = progress.value

    val startX = data.startOffset.x
    val startY = data.startOffset.y
    val endX = targetPosition.x + 150 //approximate center horizontally (for exact we need fab size, just ignored that)
    val endY = targetPosition.y + 40 //approximate center horizontally (for exact we need fab size, just ignored that)

    val currentX = startX + (endX - startX) * p
    val currentY = startY + (endY - startY) * p

    val currentAlpha = if (p > 0.8f) (1f - p) * 5 else 1f

    Text(
        text = data.text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .offset { IntOffset(currentX.toInt(), currentY.toInt()) }
            .graphicsLayer {
                alpha = currentAlpha
            }

    )
}