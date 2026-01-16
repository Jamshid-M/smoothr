package com.jamshid.smoothr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jamshid.smoothr.core.navigation.CustomNavController
import com.jamshid.smoothr.core.navigation.CustomNavHost
import com.jamshid.smoothr.core.navigation.Screen
import com.jamshid.smoothr.domain.repository.BasketRepository
import com.jamshid.smoothr.feature.basket.BasketScreen
import com.jamshid.smoothr.feature.basket.BasketViewmodel
import com.jamshid.smoothr.feature.productconfig.ProductConfigScreen
import com.jamshid.smoothr.feature.productselect.ProductSelectScreen
import com.jamshid.smoothr.ui.theme.SmoothrTheme

/**
 * Disclaimer: have not used viewmodel and other state manager in order to faster to finish task
 * since I thought adding viewmodel will be overengineering and only show-off skills
 * wanted just to show my compose knowledge and custom nav implementation
 * Used AI for generating basic things (models and UI struct only) for handling states and other stuff was made by me
 */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmoothrTheme {
                val navController = remember { CustomNavController(Screen.Main) }
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    println(innerPadding)
                    CustomNavHost(navController) { screen ->
                        when (screen) {
                            is Screen.Main -> {
                                ProductSelectScreen(
                                    navController = navController,
                                )
                            }
                            is Screen.ProductConfiguration -> {
                                ProductConfigScreen(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                    navController = navController,
                                    product = screen.product,
                                    onItemAdded = { item ->
                                        BasketRepository.addItem(item)
                                    }
                                )
                            }
                            is Screen.Basket -> {
                                BasketScreen(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding), navController
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}