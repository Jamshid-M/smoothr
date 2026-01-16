package com.jamshid.smoothr.domain.data

import ConfigOption
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class CartItem {
    abstract val product: Product
    abstract fun getPrice(): Double
}

@Serializable
@SerialName("single")
data class SingleItem(
    override val product: Product,
): CartItem() {
    override fun getPrice() = product.basePrice
}

@Serializable
@SerialName("menu")
data class ConfigItem(
    override val product: Product,
    val selectedOptions: List<ConfigOption>
): CartItem() {
    override fun getPrice() = product.basePrice + selectedOptions.sumOf { it.extraPrice }
}