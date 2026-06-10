@file:OptIn(ExperimentalMaterial3Api::class)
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.BreakfastDining
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import com.example.mealmateapp.data.model.MealResponse
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.ui.theme.BackgroundColor
import com.example.mealmateapp.ui.theme.ErrorRed
import com.example.mealmateapp.ui.theme.HankenGroteskFamily
import com.example.mealmateapp.ui.theme.JetBrainsMonoFamily
import com.example.mealmateapp.ui.theme.MealMateAppTheme
import com.example.mealmateapp.ui.theme.OnSecondaryContainer
import com.example.mealmateapp.ui.theme.OutlineColor
import com.example.mealmateapp.ui.theme.OutlineVariantColor
import com.example.mealmateapp.ui.theme.PrimaryContainer
import com.example.mealmateapp.ui.theme.PrimaryGreen
import com.example.mealmateapp.ui.theme.SecondaryContainer
import com.example.mealmateapp.ui.theme.SuccessGreen
import com.example.mealmateapp.ui.theme.SurfaceCard
import com.example.mealmateapp.ui.theme.TextMain
import com.example.mealmateapp.ui.theme.TextMuted
import com.example.mealmateapp.ui.theme.WarningOrange
import com.example.mealmateapp.ui.viewmodel.MealUiState
import com.example.mealmateapp.ui.viewmodel.MealViewModel
import com.example.mealmateapp.ui.viewmodel.MissingIngredient
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MealScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateToGroceries: () -> Unit,
    onNavigateToRecipes: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MealViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    MealContent(
        uiState = uiState,
        showLogoutConfirm = showLogoutConfirm,
        onDateSelected = { viewModel.selectDate(it) },
        onRecipeSelected = { viewModel.selectRecipe(it) },
        onMealTypeSelected = { viewModel.selectMealType(it) },
        onConfirmMealPlan = { viewModel.prepareMeal() },
        onDeleteMeal = { viewModel.deleteMeal(it) },
        onProfileClick = { showLogoutConfirm = true },
        onLogoutConfirmDismiss = { showLogoutConfirm = false },
        onLogoutConfirm = {
            showLogoutConfirm = false
            onLogout()
        },
        onNavigateToDashboard = onNavigateToDashboard,
        onNavigateToGroceries = onNavigateToGroceries,
        onNavigateToRecipes = onNavigateToRecipes,
        modifier = modifier
    )
}

@Composable
fun MealContent(
    uiState: MealUiState,
    showLogoutConfirm: Boolean,
    onDateSelected: (LocalDate) -> Unit,
    onRecipeSelected: (RecipeResponse?) -> Unit,
    onMealTypeSelected: (String) -> Unit,
    onConfirmMealPlan: () -> Unit,
    onDeleteMeal: (String) -> Unit,
    onProfileClick: () -> Unit,
    onLogoutConfirmDismiss: () -> Unit,
    onLogoutConfirm: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToGroceries: () -> Unit,
    onNavigateToRecipes: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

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
                    selected = false,
                    onClick = onNavigateToDashboard,
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = OutlineColor,
                        unselectedTextColor = TextMuted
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
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.Restaurant, contentDescription = "Meals") },
                    label = { Text("Meals", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnSecondaryContainer,
                        selectedTextColor = TextMain,
                        indicatorColor = SecondaryContainer
                    )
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
                .padding(top = 16.dp),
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

            // Header Row: Active Date + Change Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Selected Date",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryGreen,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiState.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.US)),
                            fontFamily = HankenGroteskFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 20.sp,
                            color = Color(0xFF191C1D)
                        )
                        val dayOfWeekAbbr = uiState.selectedDate.dayOfWeek.name.take(2).uppercase()
                        val dayOfMonthStr = String.format(Locale.US, "%03d", uiState.selectedDate.dayOfMonth)
                        Text(
                            text = "($dayOfWeekAbbr-$dayOfMonthStr)",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                TextButton(
                    onClick = { showDatePicker = true },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = PrimaryGreen)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Change",
                        fontFamily = HankenGroteskFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Date pills horizontal list
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(uiState.datePills) { date ->
                    val isSelected = date == uiState.selectedDate
                    val scale = if (isSelected) 1.05f else 1.0f

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryGreen else Color(0xFFE7E8E9),
                            contentColor = if (isSelected) Color.White else Color(0xFF404943)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .width(64.dp)
                            .height(72.dp)
                            .shadow(if (isSelected) 4.dp else 0.dp, RoundedCornerShape(12.dp))
                            .clickable { onDateSelected(date) }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = date.dayOfWeek.name.take(3).uppercase(),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = String.format(Locale.US, "%02d", date.dayOfMonth),
                                fontFamily = HankenGroteskFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Bento Grid: Responsive Layout
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isTablet = maxWidth >= 600.dp
                if (isTablet) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(5f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            PlanningFormSection(uiState, onRecipeSelected, onMealTypeSelected, onConfirmMealPlan)
                            DailyGoalAnalyticsSection(uiState)
                        }
                        Column(
                            modifier = Modifier.weight(7f),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ScheduleListSection(uiState, onDeleteMeal)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        PlanningFormSection(uiState, onRecipeSelected, onMealTypeSelected, onConfirmMealPlan)
                        DailyGoalAnalyticsSection(uiState)
                        ScheduleListSection(uiState, onDeleteMeal, modifier = Modifier.height(400.dp))
                    }
                }
            }
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val localDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.systemDefault())
                                .toLocalDate()
                            onDateSelected(localDate)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = OutlineColor)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Logout confirm dialog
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
fun PlanningFormSection(
    uiState: MealUiState,
    onRecipeSelected: (RecipeResponse?) -> Unit,
    onMealTypeSelected: (String) -> Unit,
    onConfirmMealPlan: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dropdownExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFEDEEEF)),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Add to Schedule",
                fontFamily = HankenGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextMain
            )

            // Meal Type Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "MEAL TYPE",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val mealTypes = listOf(
                        Triple("BREAKFAST", "Breakfast", Icons.Default.BreakfastDining),
                        Triple("LUNCH", "Lunch", Icons.Default.LunchDining),
                        Triple("DINNER", "Dinner", Icons.Default.DinnerDining),
                        Triple("SNACK", "Snacks", Icons.Default.Cookie)
                    )

                    mealTypes.forEach { (type, label, icon) ->
                        val isSelected = uiState.selectedMealType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF95D4B3).copy(alpha = 0.5f) else Color.Transparent)
                                .border(
                                    BorderStroke(
                                        if (isSelected) 2.dp else 1.dp,
                                        if (isSelected) PrimaryGreen else OutlineVariantColor
                                    ),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onMealTypeSelected(type) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) TextMain else Color(0xFF404943),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = label,
                                    fontFamily = HankenGroteskFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) TextMain else Color(0xFF191C1D)
                                )
                            }
                        }
                    }
                }
            }

            // Recipe Selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "RECIPE",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .background(Color(0xFFFFFFFF), RoundedCornerShape(8.dp))
                        .border(BorderStroke(1.dp, OutlineVariantColor), RoundedCornerShape(8.dp))
                        .clickable { dropdownExpanded = true }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.selectedRecipe?.name ?: "Select a recipe...",
                            fontFamily = HankenGroteskFamily,
                            fontSize = 16.sp,
                            color = if (uiState.selectedRecipe == null) TextMuted else Color(0xFF191C1D),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Dropdown",
                            tint = OutlineColor
                        )
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .background(SurfaceCard)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Select a recipe...", fontFamily = HankenGroteskFamily) },
                            onClick = {
                                onRecipeSelected(null)
                                dropdownExpanded = false
                            }
                        )
                        uiState.recipes.forEach { recipe ->
                            DropdownMenuItem(
                                text = { Text(recipe.name, fontFamily = HankenGroteskFamily) },
                                onClick = {
                                    onRecipeSelected(recipe)
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Real-time stock verification warning
            AnimatedVisibility(visible = uiState.missingIngredients.isNotEmpty()) {
                val missingText = uiState.missingIngredients.joinToString(separator = " and ") {
                    val qty = if (it.required % 1.0 == 0.0) it.required.toInt().toString() else it.required.toString()
                    "${qty}x ${it.name}"
                }
                Surface(
                    color = Color(0xFFFFDAD6),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Warning",
                            tint = ErrorRed,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "Missing Ingredients",
                                fontFamily = HankenGroteskFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF93000A)
                            )
                            Text(
                                text = "You need $missingText to prepare this.",
                                fontFamily = HankenGroteskFamily,
                                fontSize = 14.sp,
                                color = Color(0xFF93000A).copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }

            // Confirm Meal Button
            Button(
                onClick = onConfirmMealPlan,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddTask,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Confirm Meal Plan",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun DailyGoalAnalyticsSection(
    uiState: MealUiState,
    modifier: Modifier = Modifier
) {
    val consumed = uiState.dailyNutrition.calories
    val target = uiState.calorieGoal
    val progress = if (target > 0) (consumed / target).coerceIn(0.0, 1.0).toFloat() else 0.0f
    val percentStr = "${(progress * 100).toInt()}%"

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PrimaryContainer, contentColor = Color.White),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "DAILY GOAL",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White.copy(alpha = 0.8f)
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
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(64.dp)
            ) {
                CircularProgressIndicator(
                    progress = progress,
                    strokeWidth = 4.dp,
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = percentStr,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ScheduleListSection(
    uiState: MealUiState,
    onDeleteMeal: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Schedule",
                fontFamily = HankenGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color(0xFF191C1D)
            )
            val mealCount = uiState.meals.size
            val countText = if (mealCount == 1) "1 Meal Planned" else "$mealCount Meals Planned"
            Surface(
                color = SecondaryContainer,
                shape = RoundedCornerShape(100.dp)
            ) {
                Text(
                    text = countText,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = OnSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        if (uiState.meals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(SurfaceCard, RoundedCornerShape(12.dp))
                    .border(BorderStroke(1.dp, Color(0xFFEDEEEF)), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = OutlineVariantColor,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No meals planned today",
                        fontFamily = HankenGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF191C1D)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select a recipe and type above to schedule a meal.",
                        fontFamily = HankenGroteskFamily,
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(uiState.meals) { meal ->
                    // Find matching local recipe to extract details like type, calories
                    val recipe = uiState.recipes.firstOrNull { it.name.equals(meal.recipeName, ignoreCase = true) }

                    // Map typical meal times based on type
                    val timeText = when (meal.mealType.uppercase()) {
                        "BREAKFAST" -> "8:30 AM"
                        "LUNCH" -> "1:15 PM"
                        "DINNER" -> "7:45 PM"
                        else -> "4:30 PM"
                    }

                    // Dynamically sum calories of recipe ingredients
                    val calories = if (recipe != null) {
                        recipe.ingredients.sumOf { ingredient ->
                            val grocery = uiState.groceries.firstOrNull { it.id == ingredient.groceryId }
                            (grocery?.calories ?: 0.0) * ingredient.quantity
                        }
                    } else 0.0

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
                        border = BorderStroke(1.dp, Color(0xFFEDEEEF)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Recipe Image Placeholder
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE7E8E9)),
                                contentAlignment = Alignment.Center
                            ) {
                                val foodUrl = when (meal.mealType.uppercase()) {
                                    "BREAKFAST" -> "https://lh3.googleusercontent.com/aida-public/AB6AXuAXDGzyi5wEuTfFct4amENAipXQmfsa5bab9ipBpl2H6qdKrlVISHxIGFcyW671yT5t1OeH41bsBqr8bZaclMmgS1jrFUkZxCvXEDq8-1GQtmJkir-1k2rL-4dE2xLRqbbQ5PzTBMfrNXEARKRVmyg1jVJHg4Sxx0yR-lx-oiVqlLoqVJneJ8r1G7P2JzoVWumPtEpxtirCmoxWNiu5G4aX5vRTTHgVQz_WcfyIbo07PG6cooIFrJYQ_Cc4UVUeNay-NkyjIB_dKlk"
                                    "LUNCH" -> "https://lh3.googleusercontent.com/aida-public/AB6AXuCOx7EdEnSE-hcSreU4hoO7wrlUdf9JDxBQGMyVKAan1nBS09Cufv37wfUu0QEK8cXLrtTnA1KdAhBC2MNkMOaN2TyrlwDI_GSUY2trKnnZ2UQ6DiuDgjoqdgZwKpjrjscMcc51PYD2Y03JFGfmEFX9FWOc-5V3yykIv634Z5jbqfzaJ1p9D-V8jGfEkiUHxxSReAllJsIvkQKMS4koo3oTR-ZU-ft0-Ed4XY2HeKWt2qvBuLbOzAVVNqKhOWwRFj-SGzuW5zHDRHY"
                                    else -> "https://lh3.googleusercontent.com/aida-public/AB6AXuC7BDxJgDHcnnAtq6N4oPCV8KXp9av3UDjzvcnGM7ok5xUTqcYKWPw1ojyQI5Nla8sd9GAw4sticN6dwQdCZdrJxbVqpB6xgm74AGle8EeZAYPrhnXa21xkvUgXFEWxXx_SdKFmJ5x0ZD5nJw2ijJF0L4_cNo-ihtCKNzSq3qbfaIdKBpKMoFk8-WSbTvVIjB7JNAatS_Nk_iGCaDWTv4HqBGVFezjHwiZ62VyRpoRiF6KtdIArzrZDjQuP1fxY9nzViaTC-sQc3mY"
                                }
                                AsyncImage(
                                    model = foodUrl,
                                    contentDescription = meal.recipeName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            // Details
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column {
                                        // Badge
                                        Surface(
                                            color = when (meal.mealType.uppercase()) {
                                                "BREAKFAST" -> Color(0xFFB1F0CE)
                                                "LUNCH" -> Color(0xFFB0F1CC)
                                                "DINNER" -> Color(0xFFFFDAD2)
                                                else -> Color(0xFFE7E8E9)
                                            },
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = meal.mealType,
                                                fontFamily = JetBrainsMonoFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = when (meal.mealType.uppercase()) {
                                                    "BREAKFAST" -> Color(0xFF0E5138)
                                                    "LUNCH" -> Color(0xFF327053)
                                                    "DINNER" -> Color(0xFF6C382B)
                                                    else -> Color(0xFF404943)
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = meal.recipeName,
                                            fontFamily = HankenGroteskFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF191C1D)
                                        )
                                    }

                                    // Prepared badge + inline Delete Button
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = SuccessGreen.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(100.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    tint = SuccessGreen,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "PREPARED",
                                                    fontFamily = JetBrainsMonoFamily,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = SuccessGreen
                                                )
                                            }
                                        }

                                        IconButton(
                                            onClick = { onDeleteMeal(meal.mealId) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Meal Log",
                                                tint = Color(0xFFBA1A1A),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = TextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = timeText,
                                            fontFamily = HankenGroteskFamily,
                                            fontSize = 12.sp,
                                            color = TextMuted
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Whatshot,
                                            contentDescription = null,
                                            tint = TextMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "${calories.toInt()} kcal",
                                            fontFamily = HankenGroteskFamily,
                                            fontSize = 12.sp,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MealContentPreview() {
    MealMateAppTheme {
        val sampleRecipes = listOf(
            RecipeResponse("1", "Avocado Toast Toast Deluxe", "VEG"),
            RecipeResponse("2", "Grilled Chicken Quinoa Bowl", "NON_VEG"),
            RecipeResponse("3", "Spicy Salmon Roll", "NON_VEG")
        )

        val sampleMeals = listOf(
            MealResponse("m1", "BREAKFAST", "Avocado Toast Toast Deluxe"),
            MealResponse("m2", "LUNCH", "Grilled Chicken Quinoa Bowl")
        )

        MealContent(
            uiState = MealUiState(
                selectedDate = LocalDate.of(2026, 6, 8),
                datePills = listOf(
                    LocalDate.of(2026, 6, 6),
                    LocalDate.of(2026, 6, 7),
                    LocalDate.of(2026, 6, 8),
                    LocalDate.of(2026, 6, 9),
                    LocalDate.of(2026, 6, 10)
                ),
                meals = sampleMeals,
                recipes = sampleRecipes,
                dailyNutrition = DailyNutritionResponse(1450.0, 80.0, 160.0, 45.0),
                selectedRecipe = sampleRecipes[0],
                missingIngredients = listOf(
                    MissingIngredient("Eggs", 2.0, 1.0),
                    MissingIngredient("Avocado", 1.0, 0.0)
                )
            ),
            showLogoutConfirm = false,
            onDateSelected = {},
            onRecipeSelected = {},
            onMealTypeSelected = {},
            onConfirmMealPlan = {},
            onDeleteMeal = {},
            onProfileClick = {},
            onLogoutConfirmDismiss = {},
            onLogoutConfirm = {},
            onNavigateToDashboard = {},
            onNavigateToGroceries = {},
            onNavigateToRecipes = {}
        )
    }
}
