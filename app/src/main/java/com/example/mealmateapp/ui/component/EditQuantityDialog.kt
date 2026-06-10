package com.example.mealmateapp.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.example.mealmateapp.data.model.GroceryResponse
import com.example.mealmateapp.ui.theme.HankenGroteskFamily
import com.example.mealmateapp.ui.theme.JetBrainsMonoFamily
import com.example.mealmateapp.ui.theme.MealMateAppTheme
import com.example.mealmateapp.ui.theme.OutlineColor
import com.example.mealmateapp.ui.theme.OutlineVariantColor
import com.example.mealmateapp.ui.theme.PrimaryGreen
import com.example.mealmateapp.ui.theme.SurfaceCard
import com.example.mealmateapp.ui.theme.TextMuted

@Composable
fun EditQuantityDialog(
    item: GroceryResponse,
    onDismissRequest: () -> Unit,
    onSave: (quantity: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    // Determine initial text: if integer, show as Int, otherwise Double
    val initialText = if (item.quantity % 1.0 == 0.0) item.quantity.toInt().toString() else item.quantity.toString()
    var quantityText by remember { mutableStateOf(initialText) }
    var localError by remember { mutableStateOf<String?>(null) }

    // Helper to parse current input safely
    val parsedValue = quantityText.toDoubleOrNull() ?: 0.0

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
                    Column {
                        Text(
                            text = "Edit Quantity",
                            fontFamily = HankenGroteskFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = Color(0xFF191C1D)
                        )
                        Text(
                            text = "Adjust stock level for ${item.name}",
                            fontFamily = HankenGroteskFamily,
                            fontSize = 14.sp,
                            color = TextMuted
                        )
                    }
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

                // Quantity adjuster: Minus, Textbox, Plus
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Minus Button
                    IconButton(
                        onClick = {
                            val newVal = maxOf(0.0, parsedValue - 1.0)
                            quantityText = if (newVal % 1.0 == 0.0) newVal.toInt().toString() else newVal.toString()
                            localError = null
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.dp, OutlineVariantColor, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Decrease",
                            tint = PrimaryGreen
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Textbox
                    OutlinedTextField(
                        value = quantityText,
                        onValueChange = {
                            quantityText = it
                            localError = null
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        textStyle = TextStyle(
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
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
                            .width(120.dp)
                            .height(52.dp)
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    // Plus Button
                    IconButton(
                        onClick = {
                            val newVal = parsedValue + 1.0
                            quantityText = if (newVal % 1.0 == 0.0) newVal.toInt().toString() else newVal.toString()
                            localError = null
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .border(1.dp, OutlineVariantColor, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Increase",
                            tint = PrimaryGreen
                        )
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

                Spacer(modifier = Modifier.height(2.dp))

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
                            val quantity = quantityText.toDoubleOrNull()
                            if (quantity == null || quantity < 0.0) {
                                localError = "Quantity cannot be negative"
                                return@Button
                            }
                            onSave(quantity)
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
                            text = "Save",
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
fun EditQuantityDialogPreview() {
    MealMateAppTheme {
        EditQuantityDialog(
            item = GroceryResponse(
                id = "1",
                name = "Fresh Salmon",
                quantity = 500.0,
                protein = 100.0,
                carbohydrates = 0.0,
                fat = 65.0,
                calories = 985.0
            ),
            onDismissRequest = {},
            onSave = {}
        )
    }
}
