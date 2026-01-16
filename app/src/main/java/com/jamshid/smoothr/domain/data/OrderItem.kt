package com.jamshid.smoothr.domain.data

import kotlinx.serialization.Serializable

@Serializable
data class OrderItem(
    val items: List<CartItem>,
    val totalSum: Double
)