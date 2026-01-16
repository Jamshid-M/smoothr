package com.jamshid.smoothr.feature.productselect

import androidx.compose.ui.geometry.Offset

data class AnimatingPriceData(
    val id: Long,
    val startOffset: Offset,
    val text: String
)