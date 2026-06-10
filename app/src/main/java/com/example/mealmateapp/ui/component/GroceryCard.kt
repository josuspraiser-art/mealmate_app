package com.example.mealmateapp.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EggAlt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.ui.theme.HankenGroteskFamily
import com.example.mealmateapp.ui.theme.JetBrainsMonoFamily
import com.example.mealmateapp.ui.theme.OutlineColor
import com.example.mealmateapp.ui.theme.OutlineVariantColor
import com.example.mealmateapp.ui.theme.PrimaryGreen
import com.example.mealmateapp.ui.theme.SecondaryContainer
import com.example.mealmateapp.ui.theme.SuccessGreen
import com.example.mealmateapp.ui.theme.SurfaceCard
import com.example.mealmateapp.ui.theme.TextMain
import com.example.mealmateapp.ui.theme.TextMuted
import com.example.mealmateapp.ui.theme.WarningOrange

@Composable
fun GroceryCard(
    item: GroceryResponse,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLowStock = item.quantity < 5.0
    val statusColor = if (isLowStock) WarningOrange else SuccessGreen
    val statusText = if (isLowStock) "LOW STOCK" else "IN STOCK"

    // Pick dynamic icon based on item name
    val lowercaseName = item.name.lowercase()
    val categoryIcon = when {
        lowercaseName.contains("salmon") || lowercaseName.contains("fish") || lowercaseName.contains("meat") || lowercaseName.contains("chicken") -> Icons.Default.Restaurant
        lowercaseName.contains("avocado") || lowercaseName.contains("spinach") || lowercaseName.contains("veg") || lowercaseName.contains("fruit") || lowercaseName.contains("apple") -> Icons.Default.Eco
        lowercaseName.contains("yogurt") || lowercaseName.contains("egg") || lowercaseName.contains("milk") || lowercaseName.contains("cheese") || lowercaseName.contains("dairy") -> Icons.Default.EggAlt
        else -> Icons.Default.Restaurant
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Icon + Info + Edit/Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(48.dp)
                            .background(SecondaryContainer, RoundedCornerShape(8.dp))
                    ) {
                        Icon(
                            imageVector = categoryIcon,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = item.name,
                            fontFamily = HankenGroteskFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = TextMain
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(statusColor, CircleShape)
                            )
                            Text(
                                text = statusText,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = TextMuted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                // Actions
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit quantity",
                            tint = OutlineColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete item",
                            tint = Color(0xFFBA1A1A),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Progress bar & Quantity
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "QUANTITY",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = Color(0xFF404943)
                    )
                    Text(
                        text = formatQuantity(item.quantity, item.name),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = PrimaryGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
                // Progress Bar Background
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEDEEEF))
                ) {
                    // Fill Progress Bar
                    val fillFraction = minOf(1f, item.quantity.toFloat() / 10f)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fillFraction)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(statusColor)
                    )
                }
            }

            // Macros Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val macroItems = listOf(
                    Triple("PROTEIN", item.protein, "g"),
                    Triple("CARBS", item.carbohydrates, "g"),
                    Triple("FAT", item.fat, "g")
                )
                macroItems.forEach { (label, value, unit) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFF3F4F5), RoundedCornerShape(8.dp))
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = label,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                        Text(
                            text = "${value.toInt()}$unit",
                            fontFamily = HankenGroteskFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF191C1D)
                        )
                    }
                }
            }
        }
    }
}

private fun formatQuantity(quantity: Double, name: String): String {
    val lowercaseName = name.lowercase()
    val isUnitType = lowercaseName.contains("egg") || lowercaseName.contains("avocado") || lowercaseName.contains("unit")
    val displayQuantity = if (quantity % 1.0 == 0.0) quantity.toInt().toString() else quantity.toString()
    return when {
        isUnitType -> if (quantity.toInt() == 1) "$displayQuantity Unit" else "$displayQuantity Units"
        lowercaseName.contains("yogurt") || lowercaseName.contains("milk") || quantity >= 100 -> "${displayQuantity}g"
        else -> "${displayQuantity}kg"
    }
}
