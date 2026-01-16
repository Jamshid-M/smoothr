package com.jamshid.smoothr.domain.data

import ConfigGroup
import kotlinx.serialization.Serializable

@Serializable
data class Product(val id: String, val name: String, val basePrice: Double, val configGroups: List<ConfigGroup> = emptyList()) {
    val hasConfigs: Boolean
        get() = configGroups.isNotEmpty()
}