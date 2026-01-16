package com.jamshid.smoothr.domain.repository

import androidx.compose.runtime.mutableStateListOf
import com.jamshid.smoothr.domain.data.CartItem
import com.jamshid.smoothr.domain.data.OrderItem
import com.jamshid.smoothr.domain.network.NetworkClient
import kotlinx.coroutines.delay

object BasketRepository {
    private val _items = mutableStateListOf<CartItem>()

    val items: List<CartItem> get() = _items

    val totalSum: Double
        get() = _items.sumOf { it.getPrice() }

    fun addItem(item: CartItem) {
        _items.add(item)
    }

    fun clear() {
        _items.clear()
    }

    suspend fun sendOrderAndClear() {
        //3 sec delay to see progress
        delay(3000)
        val payload = OrderItem(
            items = _items.toList(),
            totalSum = totalSum
        )

        NetworkClient.sendOrder(payload)

        clear()
    }
}