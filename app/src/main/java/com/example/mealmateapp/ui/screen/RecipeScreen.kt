package com.example.mealmateapp.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.mealmateapp.data.model.RecipeIngredientRequest
import com.example.mealmateapp.data.model.RecipeIngredientResponse
import com.example.mealmateapp.data.model.RecipeResponse
import com.example.mealmateapp.ui.component.RecipeCard
import com.example.mealmateapp.ui.component.RecipeFormDialog
import com.example.mealmateapp.ui.theme.BackgroundColor
import com.example.mealmateapp.ui.theme.HankenGroteskFamily
import com.example.mealmateapp.ui.theme.JetBrainsMonoFamily
import com.example.mealmateapp.ui.theme.MealMateAppTheme
import com.example.mealmateapp.ui.theme.OnSecondaryContainer
import com.example.mealmateapp.ui.theme.OutlineColor
import com.example.mealmateapp.ui.theme.OutlineVariantColor
import com.example.mealmateapp.ui.theme.PrimaryGreen
import com.example.mealmateapp.ui.theme.SecondaryContainer
import com.example.mealmateapp.ui.theme.SurfaceCard
import com.example.mealmateapp.ui.theme.TextMain
import com.example.mealmateapp.ui.theme.TextMuted
import com.example.mealmateapp.ui.viewmodel.RecipeUiModel
import com.example.mealmateapp.ui.viewmodel.RecipeUiState
import com.example.mealmateapp.ui.viewmodel.RecipeViewModel

@Composable
fun RecipeScreen(
    onNavigateToDashboard: () -> Unit,
    onNavigateToGroceries: () -> Unit,
    onNavigateToMeals: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecipeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var isCreateDialogOpen by remember { mutableStateOf(false) }
    var editingRecipe by remember { mutableStateOf<RecipeResponse?>(null) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isActionSuccess) {
        if (uiState.isActionSuccess) {
            isCreateDialogOpen = false
            editingRecipe = null
            viewModel.resetActionSuccess()
        }
    }

    // Handle reloading groceries/recipes when entering screen
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    RecipeContent(
        uiState = uiState,
        isCreateDialogOpen = isCreateDialogOpen,
        editingRecipe = editingRecipe,
        showLogoutConfirm = showLogoutConfirm,
        onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
        onCreateClick = { isCreateDialogOpen = true },
        onEditClick = { recipeUiModel ->
            // Map uiModel back to DTO RecipeResponse
            val responseDto = RecipeResponse(
                id = recipeUiModel.id,
                name = recipeUiModel.name,
                type = recipeUiModel.type,
                ingredients = recipeUiModel.ingredients
            )
            editingRecipe = responseDto
        },
        onDeleteClick = { viewModel.deleteRecipe(it.id) },
        onCreateDialogDismiss = { isCreateDialogOpen = false },
        onCreateDialogSave = { name, type, ingredients ->
            viewModel.createRecipe(name, type, ingredients)
        },
        onEditDialogDismiss = { editingRecipe = null },
        onEditDialogSave = { name, type, ingredients ->
            editingRecipe?.let { recipe ->
                viewModel.updateRecipe(recipe.id, name, type, ingredients)
            }
        },
        onProfileClick = { showLogoutConfirm = true },
        onLogoutConfirmDismiss = { showLogoutConfirm = false },
        onLogoutConfirm = {
            showLogoutConfirm = false
            onLogout()
        },
        onNavigateToDashboard = onNavigateToDashboard,
        onNavigateToGroceries = onNavigateToGroceries,
        onNavigateToMeals = onNavigateToMeals,
        modifier = modifier
    )
}

@Composable
fun RecipeContent(
    uiState: RecipeUiState,
    isCreateDialogOpen: Boolean,
    editingRecipe: RecipeResponse?,
    showLogoutConfirm: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onCreateClick: () -> Unit,
    onEditClick: (RecipeUiModel) -> Unit,
    onDeleteClick: (RecipeUiModel) -> Unit,
    onCreateDialogDismiss: () -> Unit,
    onCreateDialogSave: (String, String, List<RecipeIngredientRequest>) -> Unit,
    onEditDialogDismiss: () -> Unit,
    onEditDialogSave: (String, String, List<RecipeIngredientRequest>) -> Unit,
    onProfileClick: () -> Unit,
    onLogoutConfirmDismiss: () -> Unit,
    onLogoutConfirm: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    onNavigateToGroceries: () -> Unit,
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
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Recipes") },
                    label = { Text("Recipes", fontFamily = JetBrainsMonoFamily, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = OnSecondaryContainer,
                        selectedTextColor = TextMain,
                        indicatorColor = SecondaryContainer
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

            // Header Section: Title & Create Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Your Recipes",
                        fontFamily = HankenGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = Color(0xFF191C1D)
                    )
                    Text(
                        text = "Manage your culinary creations and nutrition",
                        fontFamily = HankenGroteskFamily,
                        fontSize = 14.sp,
                        color = Color(0xFF404943)
                    )
                }

                Button(
                    onClick = onCreateClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryGreen,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Create Recipe",
                        fontFamily = HankenGroteskFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = {
                    Text(
                        text = "Search recipes...",
                        fontFamily = HankenGroteskFamily,
                        fontSize = 16.sp,
                        color = OutlineColor.copy(alpha = 0.7f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = OutlineColor
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                textStyle = TextStyle(
                    fontFamily = HankenGroteskFamily,
                    fontSize = 16.sp,
                    color = Color(0xFF191C1D)
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = Color(0xFF191C1D),
                    unfocusedTextColor = Color(0xFF191C1D)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .shadow(1.dp, RoundedCornerShape(12.dp))
            )

            // Content Grid / Loader / Empty view
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        color = PrimaryGreen,
                        modifier = Modifier.size(48.dp)
                    )
                } else if (uiState.filteredRecipes.isEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = OutlineVariantColor,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Your recipe book is empty",
                            fontFamily = HankenGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF191C1D)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Create custom recipes to keep track of macros.",
                            fontFamily = HankenGroteskFamily,
                            fontSize = 14.sp,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 300.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.filteredRecipes, key = { it.id }) { item ->
                            RecipeCard(
                                item = item,
                                onEditClick = { onEditClick(item) },
                                onDeleteClick = { onDeleteClick(item) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialogs
    if (isCreateDialogOpen) {
        RecipeFormDialog(
            groceries = uiState.groceries,
            onDismissRequest = onCreateDialogDismiss,
            onSave = onCreateDialogSave
        )
    }

    editingRecipe?.let { recipe ->
        RecipeFormDialog(
            groceries = uiState.groceries,
            recipe = recipe,
            onDismissRequest = onEditDialogDismiss,
            onSave = onEditDialogSave
        )
    }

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

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RecipeContentPreview() {
    MealMateAppTheme {
        val sampleRecipes = listOf(
            RecipeUiModel(
                "1", "Quinoa Power Bowl", "VEG",
                listOf(
                    RecipeIngredientResponse("1", "Quinoa", 50.0),
                    RecipeIngredientResponse("2", "Kale", 100.0)
                ),
                14.0, 42.0, 9.0, 305.0
            ),
            RecipeUiModel(
                "2", "Grilled Salmon Salad", "NON_VEG",
                listOf(
                    RecipeIngredientResponse("3", "Salmon", 150.0),
                    RecipeIngredientResponse("4", "Arugula", 80.0)
                ),
                32.0, 5.0, 21.0, 337.0
            )
        )

        RecipeContent(
            uiState = RecipeUiState(
                recipes = emptyList(),
                filteredRecipes = sampleRecipes,
                isLoading = false,
                error = null
            ),
            isCreateDialogOpen = false,
            editingRecipe = null,
            showLogoutConfirm = false,
            onSearchQueryChanged = {},
            onCreateClick = {},
            onEditClick = {},
            onDeleteClick = {},
            onCreateDialogDismiss = {},
            onCreateDialogSave = { _, _, _ -> },
            onEditDialogDismiss = {},
            onEditDialogSave = { _, _, _ -> },
            onProfileClick = {},
            onLogoutConfirmDismiss = {},
            onLogoutConfirm = {},
            onNavigateToDashboard = {},
            onNavigateToGroceries = {},
            onNavigateToMeals = {}
        )
    }
}
