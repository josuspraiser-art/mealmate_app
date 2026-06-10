package com.example.mealmateapp.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.data.model.RecipeIngredientRequest
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.ui.theme.HankenGroteskFamily
import com.example.mealmateapp.ui.theme.JetBrainsMonoFamily
import com.example.mealmateapp.ui.theme.MealMateAppTheme
import com.example.mealmateapp.ui.theme.OutlineColor
import com.example.mealmateapp.ui.theme.OutlineVariantColor
import com.example.mealmateapp.ui.theme.PrimaryGreen
import com.example.mealmateapp.ui.theme.SuccessGreen
import com.example.mealmateapp.ui.theme.SurfaceCard
import com.example.mealmateapp.ui.theme.TextMain
import com.example.mealmateapp.ui.theme.TextMuted
import com.example.mealmateapp.ui.theme.WarningOrange

@Composable
fun RecipeFormDialog(
    groceries: List<GroceryResponse>,
    onDismissRequest: () -> Unit,
    onSave: (name: String, type: String, ingredients: List<RecipeIngredientRequest>) -> Unit,
    modifier: Modifier = Modifier,
    recipe: RecipeResponse? = null // if provided, we are editing
) {
    var name by remember { mutableStateOf(recipe?.name ?: "") }
    var type by remember { mutableStateOf(recipe?.type ?: "VEG") }

    // maps groceryId -> quantity
    val selectedIngredients = remember {
        mutableStateMapOf<String, Double>().apply {
            recipe?.ingredients?.forEach {
                put(it.groceryId, it.quantity)
            }
        }
    }

    // Maps groceryId -> current text field entry
    val inputQuantities = remember {
        mutableStateMapOf<String, String>().apply {
            recipe?.ingredients?.forEach {
                val qtyStr = if (it.quantity % 1.0 == 0.0) it.quantity.toInt().toString() else it.quantity.toString()
                put(it.groceryId, qtyStr)
            }
        }
    }

    var localError by remember { mutableStateOf<String?>(null) }
    var typeExpanded by remember { mutableStateOf(false) }

    // Live calculations
    var liveProtein = 0.0
    var liveCarbs = 0.0
    var liveFat = 0.0
    var liveCalories = 0.0

    selectedIngredients.forEach { (groceryId, quantity) ->
        val grocery = groceries.firstOrNull { it.id == groceryId }
        if (grocery != null) {
            liveProtein += grocery.protein * quantity
            liveCarbs += grocery.carbohydrates * quantity
            liveFat += grocery.fat * quantity
            liveCalories += grocery.calories * quantity
        }
    }

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .border(1.dp, OutlineVariantColor, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxHeight(0.9f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (recipe == null) "Create New Recipe" else "Edit Recipe",
                        fontFamily = HankenGroteskFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = Color(0xFF191C1D)
                    )
                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = OutlineColor
                        )
                    }
                }

                // Scrollable Form Content
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Recipe Basics
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Recipe Name
                            Column(
                                modifier = Modifier.weight(1.2f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "RECIPE NAME",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    color = Color(0xFF404943),
                                    letterSpacing = 0.05.sp
                                )
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = {
                                        name = it
                                        localError = null
                                    },
                                    placeholder = {
                                        Text(
                                            text = "e.g., Protein Oats",
                                            fontFamily = HankenGroteskFamily,
                                            fontSize = 16.sp,
                                            color = OutlineColor.copy(alpha = 0.7f)
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp),
                                    textStyle = TextStyle(
                                        fontFamily = HankenGroteskFamily,
                                        fontSize = 16.sp,
                                        color = Color(0xFF191C1D)
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = Color.White,
                                        unfocusedContainerColor = Color.White,
                                        focusedBorderColor = PrimaryGreen,
                                        unfocusedBorderColor = OutlineVariantColor
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                )
                            }

                            // Recipe Type Dropdown
                            Column(
                                modifier = Modifier.weight(0.8f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "RECIPE TYPE",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 12.sp,
                                    color = Color(0xFF404943),
                                    letterSpacing = 0.05.sp
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .border(1.dp, OutlineVariantColor, RoundedCornerShape(8.dp))
                                        .background(Color.White, RoundedCornerShape(8.dp))
                                        .clickable { typeExpanded = true }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = type,
                                            fontFamily = HankenGroteskFamily,
                                            fontSize = 16.sp,
                                            color = Color(0xFF191C1D)
                                        )
                                        Icon(
                                            imageVector = Icons.Default.ArrowDropDown,
                                            contentDescription = "Dropdown",
                                            tint = OutlineColor
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = typeExpanded,
                                        onDismissRequest = { typeExpanded = false },
                                        modifier = Modifier.background(Color.White)
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("VEG", fontFamily = HankenGroteskFamily, fontSize = 16.sp, color = Color(0xFF191C1D)) },
                                            onClick = {
                                                type = "VEG"
                                                typeExpanded = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("NON_VEG", fontFamily = HankenGroteskFamily, fontSize = 16.sp, color = Color(0xFF191C1D)) },
                                            onClick = {
                                                type = "NON_VEG"
                                                typeExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Ingredients Section
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SELECT INGREDIENTS",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = Color(0xFF404943),
                                letterSpacing = 0.05.sp
                            )
                            Text(
                                text = "In Inventory: ${groceries.size} items",
                                fontFamily = HankenGroteskFamily,
                                fontSize = 12.sp,
                                color = PrimaryGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    // Available pantry items list
                    items(groceries, key = { it.id }) { grocery ->
                        val isAdded = selectedIngredients.containsKey(grocery.id)
                        val currentQtyText = inputQuantities[grocery.id] ?: ""

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isAdded) Color(0xFFEDF7F2) else Color.White,
                                    RoundedCornerShape(8.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isAdded) PrimaryGreen.copy(alpha = 0.4f) else OutlineVariantColor.copy(alpha = 0.5f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = grocery.name,
                                    fontFamily = HankenGroteskFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    color = TextMain
                                )
                                val displayInv = if (grocery.quantity % 1.0 == 0.0) grocery.quantity.toInt().toString() else grocery.quantity.toString()
                                val unit = if (grocery.name.lowercase().contains("egg") || grocery.name.lowercase().contains("avocado")) " units" else "g"
                                Text(
                                    text = "Inventory: $displayInv$unit",
                                    fontFamily = HankenGroteskFamily,
                                    fontSize = 12.sp,
                                    color = TextMuted
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Quantity textfield
                            OutlinedTextField(
                                value = currentQtyText,
                                onValueChange = {
                                    inputQuantities[grocery.id] = it
                                    localError = null
                                },
                                placeholder = {
                                    Text(
                                        text = "Qty",
                                        fontFamily = HankenGroteskFamily,
                                        fontSize = 14.sp,
                                        color = OutlineColor.copy(alpha = 0.5f)
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(6.dp),
                                textStyle = TextStyle(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 14.sp,
                                    color = Color(0xFF191C1D),
                                    textAlign = TextAlign.Center
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    focusedBorderColor = PrimaryGreen,
                                    unfocusedBorderColor = OutlineVariantColor
                                ),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .width(80.dp)
                                    .height(44.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // Action button
                            if (isAdded) {
                                IconButton(
                                    onClick = {
                                        selectedIngredients.remove(grocery.id)
                                        inputQuantities.remove(grocery.id)
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFFFFDAD6), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remove",
                                        tint = Color(0xFFBA1A1A),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        val qty = currentQtyText.toDoubleOrNull()
                                        if (qty != null && qty > 0.0) {
                                            selectedIngredients[grocery.id] = qty
                                            localError = null
                                        } else {
                                            localError = "Please enter a valid quantity first"
                                        }
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(PrimaryGreen.copy(alpha = 0.1f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add",
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Live Macro Summary Block
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PrimaryGreen.copy(alpha = 0.06f), RoundedCornerShape(12.dp))
                                .border(1.dp, PrimaryGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "LIVE MACRO CALCULATION",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = PrimaryGreen,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.05.sp
                            )

                            // 3 Macros Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val summary = listOf(
                                    Triple("Protein", liveProtein, SuccessGreen),
                                    Triple("Carbs", liveCarbs, PrimaryGreen),
                                    Triple("Fats", liveFat, WarningOrange)
                                )

                                summary.forEach { (label, value, color) ->
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            fontFamily = HankenGroteskFamily,
                                            fontSize = 12.sp,
                                            color = Color(0xFF404943)
                                        )
                                        // Progress Bar
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(Color.White)
                                        ) {
                                            val fill = minOf(1f, value.toFloat() / 100f)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(fill)
                                                    .fillMaxHeight()
                                                    .background(color)
                                            )
                                        }
                                        Text(
                                            text = "${"%.1f".format(value)}g",
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextMain
                                        )
                                    }
                                }
                            }

                            // Calories aggregation
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Estimated Energy:",
                                    fontFamily = HankenGroteskFamily,
                                    fontSize = 14.sp,
                                    color = Color(0xFF404943)
                                )
                                Text(
                                    text = "${liveCalories.toInt()} kcal",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }
                }

                // Error Message
                if (localError != null) {
                    Text(
                        text = localError!!,
                        fontFamily = HankenGroteskFamily,
                        color = Color(0xFFBA1A1A),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }

                // Actions Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismissRequest,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            fontFamily = HankenGroteskFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF404943)
                        )
                    }

                    Button(
                        onClick = {
                            val trimmedName = name.trim()
                            if (trimmedName.isEmpty()) {
                                localError = "Recipe Name cannot be empty"
                                return@Button
                            }
                            if (selectedIngredients.isEmpty()) {
                                localError = "Recipe ingredients list cannot be empty"
                                return@Button
                            }

                            // Build final request list
                            val requests = selectedIngredients.map { (id, qty) ->
                                RecipeIngredientRequest(id, qty)
                            }
                            onSave(trimmedName, type, requests)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(2f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Save Recipe",
                            fontFamily = HankenGroteskFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecipeFormDialogPreview() {
    MealMateAppTheme {
        val sampleGroceries = listOf(
            GroceryResponse("1", "Rolled Oats", 10.0, 12.0, 60.0, 7.0, 350.0),
            GroceryResponse("2", "Blueberries", 5.0, 1.0, 14.0, 0.0, 60.0),
            GroceryResponse("3", "Peanut Butter", 2.0, 25.0, 20.0, 50.0, 600.0)
        )
        RecipeFormDialog(
            groceries = sampleGroceries,
            onDismissRequest = {},
            onSave = { _, _, _ -> }
        )
    }
}
