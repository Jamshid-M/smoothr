package com.jamshid.smoothr.core.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import com.jamshid.smoothr.domain.data.Product

sealed class Screen {
    data object Main: Screen()
    data class ProductConfiguration(val product: Product): Screen()
    data object Basket: Screen()
}

class CustomNavController(initial: Screen) {
    var backStack = mutableStateListOf(initial)
        private set

    val canGoBack: Boolean
        get() = backStack.size > 1

    val currentScreen: Screen
        get() = backStack.last()

    fun navigate(screen: Screen) {
        backStack.add(screen)
    }

    fun pop() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }
}

@Composable
fun CustomNavHost(
    navController: CustomNavController,
    content: @Composable (Screen) -> Unit
) {
    BackHandler(enabled = navController.canGoBack) {
        navController.pop()
    }

    AnimatedContent(targetState = navController.currentScreen) { screen ->
        content(screen)
    }
}