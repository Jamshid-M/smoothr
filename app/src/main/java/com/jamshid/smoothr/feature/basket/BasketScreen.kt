package com.jamshid.smoothr.feature.basket

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jamshid.smoothr.core.navigation.CustomNavController
import com.jamshid.smoothr.domain.repository.BasketRepository
import kotlinx.coroutines.launch

@Composable
fun BasketScreen(
    modifier: Modifier,
    navController: CustomNavController
) {
    val items = BasketRepository.items
    val total = BasketRepository.totalSum

    val scope = rememberCoroutineScope()

    var isSending by remember { mutableStateOf(false) }

    Column(modifier.padding(16.dp)) {
        Text("Your Basket", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = items.isNotEmpty() && !isSending,
            onClick = {
                scope.launch {
                    try {
                        isSending = true
                        BasketRepository.sendOrderAndClear()
                    } catch (e: Exception) {
                        //make sure that in exception clear basket, which means even failed request as success since we don't have direct API
                        e.printStackTrace()
                    } finally {
                        isSending = false
                        BasketRepository.clear()
                        navController.pop()
                    }
                }
            }
        ) {
            if (isSending) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Order Now ($${String.format("%.2f", total)})")
            }
        }
    }
}