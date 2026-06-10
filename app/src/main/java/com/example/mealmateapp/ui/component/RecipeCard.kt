package com.example.mealmateapp.ui.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.mealmateapp.data.model.RecipeIngredientResponse
import com.example.mealmateapp.ui.theme.HankenGroteskFamily
import com.example.mealmateapp.ui.theme.JetBrainsMonoFamily
import com.example.mealmateapp.ui.theme.MealMateAppTheme
import com.example.mealmateapp.ui.theme.NonVegIndicator
import com.example.mealmateapp.ui.theme.OutlineColor
import com.example.mealmateapp.ui.theme.OutlineVariantColor
import com.example.mealmateapp.ui.theme.PrimaryGreen
import com.example.mealmateapp.ui.theme.SuccessGreen
import com.example.mealmateapp.ui.theme.SurfaceCard
import com.example.mealmateapp.ui.theme.TextMain
import com.example.mealmateapp.ui.theme.TextMuted
import com.example.mealmateapp.ui.theme.VegIndicator
import com.example.mealmateapp.ui.theme.WarningOrange
import com.example.mealmateapp.ui.viewmodel.RecipeUiModel

@Composable
fun RecipeCard(
    item: RecipeUiModel,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageUrl = rememberRecipeImage(item.name)
    val isVeg = item.type == "VEG"
    val indicatorColor = if (isVeg) VegIndicator else NonVegIndicator
    val indicatorText = item.type

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, OutlineVariantColor, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            // Recipe Image with veg indicator overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = item.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Overlaid type tag
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(indicatorColor, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = indicatorText,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.05.sp
                    )
                }
            }

            // Recipe Info
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.name,
                        fontFamily = HankenGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextMain,
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit recipe",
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
                                contentDescription = "Delete recipe",
                                tint = Color(0xFFBA1A1A),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Short descriptive subtitle
                val subtitle = when {
                    item.name.lowercase().contains("salmon") -> "High-protein Mediterranean salad with wild-caught salmon."
                    item.name.lowercase().contains("quinoa") -> "A nutrient-dense bowl with lemon-tahini dressing."
                    item.name.lowercase().contains("curry") -> "A comforting plant-based protein bowl with turmeric."
                    else -> "Custom recipe containing ${item.ingredients.size} ingredients."
                }
                Text(
                    text = subtitle,
                    fontFamily = HankenGroteskFamily,
                    fontSize = 14.sp,
                    color = TextMuted
                )

                // Ingredients list chips
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.ingredients.forEach { ingredient ->
                        val qtyDisplay = if (ingredient.quantity % 1.0 == 0.0) ingredient.quantity.toInt().toString() else ingredient.quantity.toString()
                        val unit = when {
                            ingredient.name.lowercase().contains("egg") || ingredient.name.lowercase().contains("avocado") || ingredient.name.lowercase().contains("unit") -> ""
                            ingredient.name.lowercase().contains("yogurt") || ingredient.name.lowercase().contains("milk") || ingredient.quantity >= 100 -> "g"
                            else -> "kg"
                        }
                        val displayText = if (unit.isEmpty()) "${ingredient.name} ($qtyDisplay)" else "${ingredient.name} ($qtyDisplay$unit)"
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF3F4F5), RoundedCornerShape(6.dp))
                                .border(1.dp, OutlineVariantColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = displayText,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = Color(0xFF404943),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                // Macro Stats Grid separated by a top border
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(width = 0.dp, color = Color.Transparent) // placeholder
                        .padding(top = 12.dp)
                        .background(Color.Transparent),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val macros = listOf(
                        Triple("PROTEIN", item.protein, SuccessGreen),
                        Triple("CARBS", item.carbohydrates, PrimaryGreen),
                        Triple("FAT", item.fat, WarningOrange)
                    )

                    macros.forEach { (label, value, color) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFFF8F9FA), RoundedCornerShape(8.dp))
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = TextMuted,
                                letterSpacing = 0.05.sp
                            )
                            Text(
                                text = "${value.toInt()}g",
                                fontFamily = HankenGroteskFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun rememberRecipeImage(name: String): String {
    val lowercase = name.lowercase()
    return when {
        lowercase.contains("salmon") -> "https://lh3.googleusercontent.com/aida-public/AB6AXuAEcAlipPUJb4HIsuUy0c_4mrHlA5dWoLJ-4ruuNKTOzIABSx1dtCLvG9o-nLs3ZZVks444qFAgxXSKBJqPm09XL_btDxzkMcNMKokpISx45342TMDM0AyqSrB9ZFxjy_yq0sTaDr92i8CMGuNVgWwp-DmL7FsrbkIrBs9JoRFi8aJ25Vjfq6gk-cY0RgAEDusxkwF7ZySJsX9pw_BB3J_xsjCVRDnL5QrrURgRIsQvnXhy7EaRnE-qaWuKYoo2rjulI50NgsjKx_0"
        lowercase.contains("quinoa") || lowercase.contains("bowl") -> "https://lh3.googleusercontent.com/aida-public/AB6AXuCcw-sGoZKBGGuDMAr1btB14PeN6kdM_8maoe3VgzQTZHgmbpQjzsBOB1HZ9lYRJTPFwSKpr2wdVFf0Dgh36gD1Fbkbgo9Ok80IZKwfZJ1di56HX2OlnPWNjGZ3dScNJEiwM3Zk8xFCAmzor8cVp8dVVnzZzHdL85GWIWpjPJRkPQ8VoYE5ejuM7GvawaYiHf0lrcfYwGmNCT8ErU--gGwtvrq7uEHdzRPHbjcVXPG6vB-Lo2qkQraQ1RqEGZMC-Hz0E7Uw3j4HXcI"
        lowercase.contains("curry") || lowercase.contains("lentil") -> "https://lh3.googleusercontent.com/aida-public/AB6AXuDxTB7hpuriE8hqdLdiITxv40MYy-cVvOhM9ZUgL-AmDB04uq-CVz-DHhbeTnc7bVf_K5W1VU4xXVu8Aooz6m_ZXuQ4PLz_BfHfl7FVhb9opjMWCz-gDEsqUARfyduqp6Kh3tJLY6czFSM8iOKVUXRfSv1VMMk4XjrGCFXqKXNql_Bx8hOqNHPsH4tBK3ye5KJSyX7GpO88Lbz6G7KolZM6NzLZaGZe0wv87ST5RujHz4jdG79_7Xgah0J4xMfV23mJwB-1HEyvQdY"
        else -> "https://lh3.googleusercontent.com/aida-public/AB6AXuCcw-sGoZKBGGuDMAr1btB14PeN6kdM_8maoe3VgzQTZHgmbpQjzsBOB1HZ9lYRJTPFwSKpr2wdVFf0Dgh36gD1Fbkbgo9Ok80IZKwfZJ1di56HX2OlnPWNjGZ3dScNJEiwM3Zk8xFCAmzor8cVp8dVVnzZzHdL85GWIWpjPJRkPQ8VoYE5ejuM7GvawaYiHf0lrcfYwGmNCT8ErU--gGwtvrq7uEHdzRPHbjcVXPG6vB-Lo2qkQraQ1RqEGZMC-Hz0E7Uw3j4HXcI"
    }
}

@Preview(showBackground = true)
@Composable
fun RecipeCardPreview() {
    MealMateAppTheme {
        RecipeCard(
            item = RecipeUiModel(
                id = "1",
                name = "Quinoa Power Bowl",
                type = "VEG",
                ingredients = listOf(
                    RecipeIngredientResponse("1", "Quinoa", 50.0),
                    RecipeIngredientResponse("2", "Kale", 100.0),
                    RecipeIngredientResponse("3", "Chickpeas", 30.0)
                ),
                protein = 14.0,
                carbohydrates = 42.0,
                fat = 9.0,
                calories = 305.0
            ),
            onEditClick = {},
            onDeleteClick = {}
        )
    }
}
