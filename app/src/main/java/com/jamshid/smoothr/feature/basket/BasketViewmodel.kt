package com.jamshid.smoothr.feature.basket

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jamshid.smoothr.domain.data.CartItem
import com.jamshid.smoothr.domain.data.OrderItem
import com.jamshid.smoothr.domain.network.NetworkClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BasketViewmodel: ViewModel() {
    private val _items = mutableStateListOf<CartItem>() //have not used StateFlow, used mutableState to not overengineer and faster completion task
    val items: List<CartItem> get() = _items

    val totalSum: Double
        get() = _items.sumOf { it.getPrice() }

    fun addItem(item: CartItem) {
        _items.add(item)
    }

    fun clear() {
        _items.clear()
    }

    fun sendBasketData() {
        val payload = OrderItem(
            items = items.toList(),
            totalSum = totalSum
        )
        viewModelScope.launch(Dispatchers.IO) {
            NetworkClient.sendOrder(payload)
        }
    }
}