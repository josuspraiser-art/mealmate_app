package com.example.mealmateapp.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.mealmateapp.data.model.DailyNutritionResponse
import com.example.mealmateapp.ui.theme.BackgroundColor
import com.example.mealmateapp.ui.theme.ErrorRed
import com.example.mealmateapp.ui.theme.HankenGroteskFamily
import com.example.mealmateapp.ui.theme.JetBrainsMonoFamily
import com.example.mealmateapp.ui.theme.MealMateAppTheme
import com.example.mealmateapp.ui.theme.NonVegIndicator
import com.example.mealmateapp.ui.theme.OnSecondaryContainer
import com.example.mealmateapp.ui.theme.OutlineColor
import com.example.mealmateapp.ui.theme.OutlineVariantColor
import com.example.mealmateapp.ui.theme.PrimaryContainer
import com.example.mealmateapp.ui.theme.PrimaryGreen
import com.example.mealmateapp.ui.theme.SecondaryContainer
import com.example.mealmateapp.ui.theme.SecondaryMint
import com.example.mealmateapp.ui.theme.SuccessGreen
import com.example.mealmateapp.ui.theme.SurfaceCard
import com.example.mealmateapp.ui.theme.TextMain
import com.example.mealmateapp.ui.theme.TextMuted
import com.example.mealmateapp.ui.theme.VegIndicator
import com.example.mealmateapp.ui.theme.WarningOrange
import com.example.mealmateapp.ui.viewmodel.DashboardUiState
import com.example.mealmateapp.ui.viewmodel.DashboardViewModel
import com.example.mealmateapp.ui.viewmodel.EnrichedMealModel
import com.example.mealmateapp.ui.viewmodel.LowStockAlert
import com.example.mealmateapp.ui.viewmodel.PantryEssentialModel
import java.util.Locale

@Composable
fun DashboardScreen(
    onNavigateToGroceries: () -> Unit,
    onNavigateToRecipes: () -> Unit,
    onNavigateToMeals: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    DashboardContent(
        uiState = uiState,
        showLogoutConfirm = showLogoutConfirm,
        onProfileClick = { showLogoutConfirm = true },
        onLogoutConfirmDismiss = { showLogoutConfirm = false },
        onLogoutConfirm = {
            showLogoutConfirm = false
            onLogout()
        },
        onNavigateToGroceries = onNavigateToGroceries,
        onNavigateToRecipes = onNavigateToRecipes,
        onNavigateToMeals = onNavigateToMeals,
        modifier = modifier
    )
}

@Composable
fun DashboardContent(
    uiState: DashboardUiState,
    showLogoutConfirm: Boolean,
    onProfileClick: () -> Unit,
    onLogoutConfirmDismiss: () -> Unit,
    onLogoutConfirm: () -> Unit,
    onNavigateToGroceries: () -> Unit,
    onNavigateToRecipes: () -> Unit,
    onNavigateToMeals: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            Surface(
                color = SurfaceCard,
                modifier = Modifier.shadow(1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SecondaryContainer)
                                .clickable { onProfileClick() }
                        ) {
                            AsyncImage(
                                model = "https://lh3.googleusercontent.com/aida-public/AB6AXuCZfu1U3oORzopGKAFxLFd-1ctTFBBe3cLKqC7FBSqLyGrgl_vN99YjwTGVX28QeRzmKaS5NzrFJ2LcI7BZqTZJ6hZwI78Kg4zisTd6zNFG3_GLM2nyJU9-9LrTrnXdFE6S6KIrnO7j1XRaDEYFUDfk9hWiXk6ZEvduO_zTpA96eK5aNj5PX63PKo3EmO_WNMjDjmG_GFycCLITQYfXTbzbSuKC99ZPWAt8RVXnWs-_FzLXQAwYEiOuFRCVyi3lzcCAXiNHuzpvzxw",
                                contentDescription = "User Profile",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Text(
                            text = "MealMate",
                            fontFamily = HankenGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = TextMain
                        )
                    }
                    IconButton(
                        onClick = { /* V1 notifications placeholder */ },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color(0xFF404943)
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceCard,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        border = BorderStroke(1.dp, OutlineVariantColor.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                    )
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnSecondaryContainer,
                        selectedTextColor = TextMain,
                        indicatorColor = SecondaryContainer
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToGroceries,
                    icon = { Icon(Icons.Default.ShoppingBasket, contentDescription = "Groceries") },
                    label = { Text("Groceries", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = OutlineColor,
                        unselectedTextColor = TextMuted
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToRecipes,
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Recipes") },
                    label = { Text("Recipes", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = OutlineColor,
                        unselectedTextColor = TextMuted
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateToMeals,
                    icon = { Icon(Icons.Default.Restaurant, contentDescription = "Meals") },
                    label = { Text("Meals", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = OutlineColor,
                        unselectedTextColor = TextMuted
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToMeals,
                containerColor = PrimaryGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Log New Meal",
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        containerColor = BackgroundColor,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Error banner
            AnimatedVisibility(visible = uiState.error != null) {
                uiState.error?.let {
                    Surface(
                        color = Color(0xFFFEDAD6),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = it,
                            fontFamily = HankenGroteskFamily,
                            color = Color(0xFF93000A),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Hero progress section
            DailyProgressHero(uiState)

            // Bento Grid Section
            BentoGridLayout(uiState, onNavigateToMeals)

            // Pantry Essentials Section
            PantryEssentialsHeaderSection(onNavigateToGroceries)
            PantryEssentialsGrid(uiState)
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Logout Dialog
    if (showLogoutConfirm) {
        Dialog(onDismissRequest = onLogoutConfirmDismiss) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineVariantColor, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Logout",
                        fontFamily = HankenGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color(0xFF191C1D)
                    )
                    Text(
                        text = "Are you sure you want to log out of your session?",
                        fontFamily = HankenGroteskFamily,
                        fontSize = 16.sp,
                        color = Color(0xFF404943)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TextButton(
                            onClick = onLogoutConfirmDismiss,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Cancel",
                                fontFamily = HankenGroteskFamily,
                                color = Color(0xFF404943),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Button(
                            onClick = onLogoutConfirm,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBA1A1A)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Logout",
                                fontFamily = HankenGroteskFamily,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyProgressHero(uiState: DashboardUiState) {
    val consumed = uiState.dailyNutrition.calories
    val target = uiState.dailyCalorieGoal
    val progress = if (target > 0) (consumed / target).coerceIn(0.0, 1.0).toFloat() else 0.0f
    val percentStr = "${(progress * 100).toInt()}%"

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryContainer, contentColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DAILY PROGRESS",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.8f),
                        letterSpacing = 0.05.sp
                    )
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%,d", consumed.toInt()),
                            fontFamily = HankenGroteskFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "/ ${String.format(Locale.US, "%,d", target.toInt())} kcal",
                            fontFamily = HankenGroteskFamily,
                            fontSize = 14.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            // Macro targets progress bars
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Protein progress
                val pConsumed = uiState.dailyNutrition.protein
                val pGoal = uiState.proteinGoal
                val pProgress = if (pGoal > 0) (pConsumed / pGoal).coerceIn(0.0, 1.0).toFloat() else 0.0f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Protein", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = Color.White)
                        Text("${pConsumed.toInt()}g / ${pGoal.toInt()}g", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Color.Black.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(pProgress)
                                .height(8.dp)
                                .background(VegIndicator, RoundedCornerShape(100.dp))
                        )
                    }
                }

                // Carbs progress
                val cConsumed = uiState.dailyNutrition.carbohydrates
                val cGoal = uiState.carbsGoal
                val cProgress = if (cGoal > 0) (cConsumed / cGoal).coerceIn(0.0, 1.0).toFloat() else 0.0f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Carbs", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = Color.White)
                        Text("${cConsumed.toInt()}g / ${cGoal.toInt()}g", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Color.Black.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(cProgress)
                                .height(8.dp)
                                .background(Color(0xFF94D4B1), RoundedCornerShape(100.dp))
                        )
                    }
                }

                // Fat progress
                val fConsumed = uiState.dailyNutrition.fat
                val fGoal = uiState.fatGoal
                val fProgress = if (fGoal > 0) (fConsumed / fGoal).coerceIn(0.0, 1.0).toFloat() else 0.0f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Fats", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = Color.White)
                        Text("${fConsumed.toInt()}g / ${fGoal.toInt()}g", fontFamily = JetBrainsMonoFamily, fontSize = 12.sp, color = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .background(Color.Black.copy(alpha = 0.1f), RoundedCornerShape(100.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fProgress)
                                .height(8.dp)
                                .background(Color(0xFFFFB4A2), RoundedCornerShape(100.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BentoGridLayout(
    uiState: DashboardUiState,
    onViewMealsAllClick: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val isTablet = maxWidth >= 600.dp
        if (isTablet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(2f)) {
                    TodayMealsBentoItem(uiState.todayMeals, onViewMealsAllClick)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    WeeklyBentoItem(uiState.weeklyNutrition.calories)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LowStockBentoItem(uiState.lowStockAlerts)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TodayMealsBentoItem(uiState.todayMeals, onViewMealsAllClick)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        WeeklyBentoItem(uiState.weeklyNutrition.calories)
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        LowStockBentoItem(uiState.lowStockAlerts)
                    }
                }
            }
        }
    }
}

@Composable
fun TodayMealsBentoItem(
    meals: List<EnrichedMealModel>,
    onViewAllClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, OutlineVariantColor.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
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
                    text = "Today's Meals",
                    fontFamily = HankenGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = TextMain
                )
                Text(
                    text = "View All",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryGreen,
                    modifier = Modifier.clickable { onViewAllClick() }
                )
            }

            if (meals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(136.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = OutlineVariantColor,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No meals logged today",
                            fontFamily = HankenGroteskFamily,
                            fontSize = 14.sp,
                            color = TextMuted
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    meals.take(2).forEach { meal ->
                        val foodUrl = when (meal.mealType.uppercase()) {
                            "BREAKFAST" -> "https://lh3.googleusercontent.com/aida-public/AB6AXuAXDGzyi5wEuTfFct4amENAipXQmfsa5bab9ipBpl2H6qdKrlVISHxIGFcyW671yT5t1OeH41bsBqr8bZaclMmgS1jrFUkZxCvXEDq8-1GQtmJkir-1k2rL-4dE2xLRqbbQ5PzTBMfrNXEARKRVmyg1jVJHg4Sxx0yR-lx-oiVqlLoqVJneJ8r1G7P2JzoVWumPtEpxtirCmoxWNiu5G4aX5vRTTHgVQz_WcfyIbo07PG6cooIFrJYQ_Cc4UVUeNay-NkyjIB_dKlk"
                            "LUNCH" -> "https://lh3.googleusercontent.com/aida-public/AB6AXuCOx7EdEnSE-hcSreU4hoO7wrlUdf9JDxBQGMyVKAan1nBS09Cufv37wfUu0QEK8cXLrtTnA1KdAhBC2MNkMOaN2TyrlwDI_GSUY2trKnnZ2UQ6DiuDgjoqdgZwKpjrjscMcc51PYD2Y03JFGfmEFX9FWOc-5V3yykIv634Z5jbqfzaJ1p9D-V8jGfEkiUHxxSReAllJsIvkQKMS4koo3oTR-ZU-ft0-Ed4XY2HeKWt2qvBuLbOzAVVNqKhOWwRFj-SGzuW5zHDRHY"
                            else -> "https://lh3.googleusercontent.com/aida-public/AB6AXuC7BDxJgDHcnnAtq6N4oPCV8KXp9av3UDjzvcnGM7ok5xUTqcYKWPw1ojyQI5Nla8sd9GAw4sticN6dwQdCZdrJxbVqpB6xgm74AGle8EeZAYPrhnXa21xkvUgXFEWxXx_SdKFmJ5x0ZD5nJw2ijJF0L4_cNo-ihtCKNzSq3qbfaIdKBpKMoFk8-WSbTvVIjB7JNAatS_Nk_iGCaDWTv4HqBGVFezjHwiZ62VyRpoRiF6KtdIArzrZDjQuP1fxY9nzViaTC-sQc3mY"
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onViewAllClick() }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE7E8E9))
                            ) {
                                AsyncImage(
                                    model = foodUrl,
                                    contentDescription = meal.recipeName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = meal.recipeName,
                                        fontFamily = HankenGroteskFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF191C1D),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        color = if (meal.recipeType == "VEG") VegIndicator.copy(alpha = 0.1f) else NonVegIndicator.copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(100.dp)
                                    ) {
                                        Text(
                                            text = meal.recipeType,
                                            fontFamily = JetBrainsMonoFamily,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (meal.recipeType == "VEG") VegIndicator else NonVegIndicator,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${meal.mealType.lowercase().replaceFirstChar { it.titlecase() }} • ${meal.calories.toInt()} kcal",
                                    fontFamily = HankenGroteskFamily,
                                    fontSize = 14.sp,
                                    color = TextMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = OutlineVariantColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeeklyBentoItem(weeklyCalories: Double) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, OutlineVariantColor.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Weekly Total",
                    fontFamily = HankenGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextMain
                )
                Text(
                    text = "Compared to last week",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%,d", weeklyCalories.toInt()),
                    fontFamily = HankenGroteskFamily,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SuccessGreen
                )
                Text(
                    text = "kcal",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 14.sp,
                    color = TextMuted
                )
            }

            // Mini capsule bar chart matching mockup heights
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val heights = listOf(0.40f, 0.60f, 0.55f, 0.85f, 0.30f, 0.70f, 0.20f)
                heights.forEachIndexed { idx, pct ->
                    val isToday = idx == 3
                    val isGray = idx == 6
                    val color = when {
                        isToday -> PrimaryGreen
                        isGray -> OutlineVariantColor
                        else -> SecondaryContainer
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(pct)
                            .background(color, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun LowStockBentoItem(alerts: List<LowStockAlert>) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = ErrorRed.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = ErrorRed,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "LOW STOCK",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ErrorRed
                )
            }

            Text(
                text = "Restock Soon",
                fontFamily = HankenGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextMain
            )

            if (alerts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "All stocks healthy",
                        fontFamily = HankenGroteskFamily,
                        fontSize = 12.sp,
                        color = SuccessGreen,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    alerts.take(2).forEach { alert ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = alert.name,
                                fontFamily = HankenGroteskFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF191C1D)
                            )
                            Text(
                                text = alert.unitLabel,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ErrorRed
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PantryEssentialsHeaderSection(onAddClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column {
            Text(
                text = "Pantry Essentials",
                fontFamily = HankenGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextMain
            )
            Text(
                text = "Status of your frequent ingredients",
                fontFamily = HankenGroteskFamily,
                fontSize = 14.sp,
                color = TextMuted
            )
        }

        Button(
            onClick = onAddClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = SecondaryContainer,
                contentColor = OnSecondaryContainer
            ),
            shape = RoundedCornerShape(100.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            modifier = Modifier.height(36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Add Item",
                fontFamily = HankenGroteskFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun PantryEssentialsGrid(uiState: DashboardUiState) {
    val items = uiState.pantryEssentials.ifEmpty {
        listOf(
            PantryEssentialModel("Whole Milk", 75, "GREEN", "1.5 LITERS"),
            PantryEssentialModel("Brown Rice", 90, "GREEN", "4.2 KG"),
            PantryEssentialModel("Chicken Breast", 30, "ORANGE", "400 GRAMS"),
            PantryEssentialModel("Olive Oil", 100, "GREEN", "1.0 LITER")
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp) // Bound height to avoid scroll nesting crashes
    ) {
        items(items) { item ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                border = BorderStroke(1.dp, OutlineVariantColor.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when (item.statusColor) {
                                        "GREEN" -> VegIndicator
                                        "ORANGE" -> WarningOrange
                                        else -> ErrorRed
                                    }
                                )
                        )
                        Text(
                            text = "${item.percentage}%",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }

                    Text(
                        text = item.name,
                        fontFamily = HankenGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF191C1D),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = item.formattedQuantity,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        letterSpacing = (-0.02).sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardContentPreview() {
    MealMateAppTheme {
        val sampleMeals = listOf(
            EnrichedMealModel("1", "BREAKFAST", "Avocado Power Bowl", "VEG", 420.0),
            EnrichedMealModel("2", "LUNCH", "Lemon Zest Salmon", "NON_VEG", 580.0)
        )

        val sampleAlerts = listOf(
            LowStockAlert("Greek Yogurt", "150g"),
            LowStockAlert("Spinach", "1 pkt")
        )

        val sampleEssentials = listOf(
            PantryEssentialModel("Whole Milk", 75, "GREEN", "1.5 LITERS"),
            PantryEssentialModel("Brown Rice", 90, "GREEN", "4.2 KG"),
            PantryEssentialModel("Chicken Breast", 30, "ORANGE", "400 GRAMS"),
            PantryEssentialModel("Olive Oil", 100, "GREEN", "1.0 LITER")
        )

        DashboardContent(
            uiState = DashboardUiState(
                todayMeals = sampleMeals,
                dailyNutrition = DailyNutritionResponse(1840.0, 142.0, 180.0, 36.0),
                weeklyNutrition = DailyNutritionResponse(12450.0, 800.0, 1300.0, 240.0),
                lowStockAlerts = sampleAlerts,
                pantryEssentials = sampleEssentials
            ),
            showLogoutConfirm = false,
            onProfileClick = {},
            onLogoutConfirmDismiss = {},
            onLogoutConfirm = {},
            onNavigateToGroceries = {},
            onNavigateToRecipes = {},
            onNavigateToMeals = {}
        )
    }
}
