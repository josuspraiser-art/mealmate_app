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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.mealmateapp.ui.theme.HankenGroteskFamily
import com.example.mealmateapp.ui.theme.JetBrainsMonoFamily
import com.example.mealmateapp.ui.theme.MealMateAppTheme
import com.example.mealmateapp.ui.theme.OutlineColor
import com.example.mealmateapp.ui.theme.OutlineVariantColor
import com.example.mealmateapp.ui.theme.PrimaryGreen
import com.example.mealmateapp.ui.theme.SurfaceCard
import com.example.mealmateapp.ui.theme.TextMain
import com.example.mealmateapp.ui.theme.TextMuted

@Composable
fun AddGroceryDialog(
    onDismissRequest: () -> Unit,
    onSave: (name: String, quantity: Double, protein: Double, carbohydrates: Double, fat: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var quantityText by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("0") }
    var carbsText by remember { mutableStateOf("0") }
    var fatText by remember { mutableStateOf("0") }

    var categoryExpanded by remember { mutableStateOf(false) }
    val categories = listOf("Vegetables", "Proteins", "Dairy", "Fruits")
    var selectedCategory by remember { mutableStateOf(categories[0]) }

    var localError by remember { mutableStateOf<String?>(null) }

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
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add New Grocery",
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

                Spacer(modifier = Modifier.height(2.dp))

                // Item Name Input
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "ITEM NAME",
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
                                text = "e.g., Baby Spinach",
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

                // Quantity & Category Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quantity Input
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "QUANTITY",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = Color(0xFF404943),
                            letterSpacing = 0.05.sp
                        )
                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = {
                                quantityText = it
                                localError = null
                            },
                            placeholder = {
                                Text(
                                    text = "500g / 2 units",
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
                            modifier = Modifier.height(52.dp)
                        )
                    }

                    // Category Dropdown Selection
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "CATEGORY",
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
                                .clickable { categoryExpanded = true }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedCategory,
                                    fontFamily = HankenGroteskFamily,
                                    fontSize = 16.sp,
                                    color = Color(0xFF191C1D)
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Dropdown indicator",
                                    tint = OutlineColor
                                )
                            }
                            DropdownMenu(
                                expanded = categoryExpanded,
                                onDismissRequest = { categoryExpanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                categories.forEach { category ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = category,
                                                fontFamily = HankenGroteskFamily,
                                                fontSize = 16.sp,
                                                color = Color(0xFF191C1D)
                                            )
                                        },
                                        onClick = {
                                            selectedCategory = category
                                            categoryExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Nutritional Information Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3F4F5), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "NUTRITIONAL INFORMATION (PER 100G)",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        color = Color(0xFF404943),
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.05.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Protein
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "PROTEIN (G)",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = TextMuted,
                                letterSpacing = 0.05.sp
                            )
                            OutlinedTextField(
                                value = proteinText,
                                onValueChange = {
                                    proteinText = it
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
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
                                modifier = Modifier.height(48.dp)
                            )
                        }

                        // Carbs
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "CARBS (G)",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = TextMuted,
                                letterSpacing = 0.05.sp
                            )
                            OutlinedTextField(
                                value = carbsText,
                                onValueChange = {
                                    carbsText = it
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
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
                                modifier = Modifier.height(48.dp)
                            )
                        }

                        // Fat
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "FAT (G)",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = TextMuted,
                                letterSpacing = 0.05.sp
                            )
                            OutlinedTextField(
                                value = fatText,
                                onValueChange = {
                                    fatText = it
                                    localError = null
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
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
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }

                // Local Error Message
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
                                localError = "Item Name cannot be empty"
                                return@Button
                            }

                            // Clean and parse quantityText: e.g. "500g" -> 500.0, "2 units" -> 2.0
                            val cleanQty = quantityText.replace(Regex("[^0-9.]"), "")
                            val quantity = cleanQty.toDoubleOrNull()
                            if (quantity == null || quantity <= 0.0) {
                                localError = "Quantity must be greater than zero"
                                return@Button
                            }

                            val protein = proteinText.toDoubleOrNull()
                            val carbs = carbsText.toDoubleOrNull()
                            val fat = fatText.toDoubleOrNull()

                            if (protein == null || protein < 0.0 || carbs == null || carbs < 0.0 || fat == null || fat < 0.0) {
                                localError = "Macros must be valid positive numbers"
                                return@Button
                            }

                            onSave(trimmedName, quantity, protein, carbs, fat)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Save Item",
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
fun AddGroceryDialogPreview() {
    MealMateAppTheme {
        AddGroceryDialog(
            onDismissRequest = {},
            onSave = { _, _, _, _, _ -> }
        )
    }
}
