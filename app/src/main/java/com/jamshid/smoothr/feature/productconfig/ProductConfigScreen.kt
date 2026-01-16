package com.jamshid.smoothr.feature.productconfig

import ConfigGroup
import ConfigOption
import SelectionType
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jamshid.smoothr.core.navigation.CustomNavController
import com.jamshid.smoothr.domain.data.ConfigItem
import com.jamshid.smoothr.domain.data.Product

@Composable
fun ProductConfigScreen(
    modifier: Modifier,
    navController: CustomNavController,
    product: Product,
    onItemAdded: (ConfigItem) -> Unit
) {
    val currentSelections = remember { mutableStateMapOf<String, Set<ConfigOption>>() }

    LaunchedEffect(product) {
        product.configGroups.forEach { group ->
            if (group.type == SelectionType.SINGLE && group.options.isNotEmpty()) {
                currentSelections[group.id] = setOf(group.options.first())
            }
        }
    }

    val currentTotal = remember(currentSelections.values.toList()) {
        val extras = currentSelections.values.flatten().sumOf { it.extraPrice }
        product.basePrice + extras
    }
    Column(modifier) {
        // Header
        Column(Modifier.padding(16.dp)) {
            Text(product.name, style = MaterialTheme.typography.headlineMedium)
            Text("Base Price: $${product.basePrice}", style = MaterialTheme.typography.bodyMedium)
        }

        Divider()

        // Dynamic List of Groups
        LazyColumn(Modifier
            .weight(1f)
            .fillMaxWidth()) {
            items(product.configGroups) { group ->
                ConfigGroupRow(
                    group = group,
                    selectedInGroup = currentSelections[group.id] ?: emptySet(),
                    onOptionToggle = { option ->
                        if (group.type == SelectionType.SINGLE) {
                            currentSelections[group.id] = setOf(option)
                        } else {
                            val oldSet = currentSelections[group.id] ?: emptySet()
                            val newSet = oldSet.toMutableSet()
                            if (newSet.contains(option)) {
                                newSet.remove(option)
                            } else {
                                newSet.add(option)
                            }
                            currentSelections[group.id] = newSet
                        }
                    }
                )
                Divider()
            }
        }

        // Footer Actions
        Surface(shadowElevation = 8.dp) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = "Total: $${String.format("%.2f", currentTotal)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.End)
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        // Flatten selections to storage format
                        val finalOptions = currentSelections.values.flatten()

                        val cartItem = ConfigItem(
                            product = product,
                            selectedOptions = finalOptions
                        )

                        onItemAdded(cartItem)
                        navController.pop()
                    }
                ) {
                    Text("Add to Basket")
                }
            }
        }
    }
}

@Composable
fun ConfigGroupRow(
    group: ConfigGroup,
    selectedInGroup: Set<ConfigOption>,
    onOptionToggle: (ConfigOption) -> Unit
) {
    Column(Modifier.padding(16.dp)) {
        Text(
            text = group.name + if (group.type == SelectionType.MULTIPLE) " (Choose multiple)" else "",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))

        group.options.forEach { option ->
            val isSelected = selectedInGroup.contains(option)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOptionToggle(option)
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (group.type == SelectionType.SINGLE) {
                    RadioButton(selected = isSelected, onClick = null) // onClick handled by Row
                } else {
                    Checkbox(checked = isSelected, onCheckedChange = null)
                }
                Spacer(Modifier.width(8.dp))
                Text(text = option.name, modifier = Modifier.weight(1f))
                if (option.extraPrice > 0) {
                    Text(
                        text = "+$${option.extraPrice}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}