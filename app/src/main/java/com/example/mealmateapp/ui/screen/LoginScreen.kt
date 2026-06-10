package com.example.mealmateapp.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.mealmateapp.ui.component.MealMateTextField
import com.example.mealmateapp.ui.theme.BackgroundColor
import com.example.mealmateapp.ui.theme.HankenGroteskFamily
import com.example.mealmateapp.ui.theme.JetBrainsMonoFamily
import com.example.mealmateapp.ui.theme.MealMateAppTheme
import com.example.mealmateapp.ui.theme.OnPrimaryContainer
import com.example.mealmateapp.ui.theme.OutlineColor
import com.example.mealmateapp.ui.theme.OutlineVariantColor
import com.example.mealmateapp.ui.theme.PrimaryContainer
import com.example.mealmateapp.ui.theme.PrimaryGreen
import com.example.mealmateapp.ui.theme.SecondaryContainer
import com.example.mealmateapp.ui.theme.SurfaceCard
import com.example.mealmateapp.ui.theme.TextMain
import com.example.mealmateapp.ui.viewmodel.LoginUiState
import com.example.mealmateapp.ui.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onLoginSuccess()
            viewModel.resetState()
        }
    }

    LoginContent(
        uiState = uiState,
        onUsernameChanged = { viewModel.onUsernameChanged(it) },
        onPasswordChanged = { viewModel.onPasswordChanged(it) },
        onLoginClick = { viewModel.login() },
        onNavigateToSignUp = onNavigateToSignUp,
        modifier = modifier
    )
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLoginClick: () -> Unit,
    onNavigateToSignUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPasswordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        // Decorative Blurred Background Circles
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(380.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                PrimaryContainer.copy(alpha = 0.2f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(320.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                SecondaryContainer.copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Logo & Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .background(PrimaryContainer, RoundedCornerShape(12.dp))
                        .border(1.dp, OutlineVariantColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = "MealMate Logo",
                        tint = OnPrimaryContainer,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "MealMate",
                    fontFamily = HankenGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = TextMain
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your intelligent sous-chef for organized cooking and nutrition.",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 14.sp,
                    color = Color(0xFF404943),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Login Input Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineVariantColor, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Error view
                    AnimatedVisibility(visible = uiState.error != null) {
                        uiState.error?.let {
                            Text(
                                text = it,
                                fontFamily = HankenGroteskFamily,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Username
                    MealMateTextField(
                        label = "Username",
                        value = uiState.username,
                        onValueChange = onUsernameChanged,
                        placeholder = "Enter your username",
                        leadingIcon = Icons.Default.Person
                    )

                    // Password
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MealMateTextField(
                            label = "Password",
                            value = uiState.password,
                            onValueChange = onPasswordChanged,
                            placeholder = "••••••••",
                            leadingIcon = Icons.Default.Lock,
                            isPassword = true,
                            isPasswordVisible = isPasswordVisible,
                            onPasswordToggleClick = { isPasswordVisible = !isPasswordVisible }
                        )

                        // Forgot Password
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = "FORGOT PASSWORD?",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = PrimaryGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { /* No action defined in V1 */ }
                            )
                        }
                    }

                    // Login Button
                    Button(
                        onClick = onLoginClick,
                        enabled = !uiState.isLoading,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen,
                            contentColor = Color.White,
                            disabledContainerColor = PrimaryGreen.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 4.dp,
                            pressedElevation = 2.dp
                        )
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Login",
                                    fontFamily = HankenGroteskFamily,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer navigation
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Don't have an account? ",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 14.sp,
                    color = Color(0xFF404943)
                )
                Text(
                    text = "Sign Up",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryGreen,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onNavigateToSignUp() }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Food images row at the bottom (opacity 50%)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val imageUrls = listOf(
                    "https://lh3.googleusercontent.com/aida-public/AB6AXuCFVR5o_v0loThNGO3fKYwjngxZUMK99LCott_dCrkRGYXKd2YzK_prTAf4UmZ_wSno9xhhOSmkfhdhWqN5B0ROQgILU3zdxgDWYvb-sOK9abh9ZJMHwB8dZi4g7fTzRIsJo8KcjYtylwiew_Caq8G2O1Zc9uULeCAlS7dBS7JT5sxre4rl_9UkAX7M8dRVx9zl2wyLYDFdEChlqseclyo6E2ZAGzM9P9YakJK6MzqKm77tlZxfTga-hd6N14nhJH0Ne7oeHnE--Vo",
                    "https://lh3.googleusercontent.com/aida-public/AB6AXuBhSGeYbOwMcDVrXeGeVZRehsuLI2Ur1hxWSroIwZG8atDBtV4IPzyImVDp-2cOj0avhOuDtbeZ8qDA_dqe_jU6ROaLoAe8MlqyQqhfzAoxAAUVsyBCI3dyukpOFxOObQGKVjZftjmamXxCPKuTxciuYxg8LRCgPDNiaNRo-rpYBW_dh-4Nw6f12zgoDlaYyUTPSpPflysLrNkvKXP7U-3-3Q09aWJlu0TRqPF1ykip2AW-IjaidYGOIbrGqUTSm1dRJNpP978TPrA",
                    "https://lh3.googleusercontent.com/aida-public/AB6AXuAvLSUBysrIRT-2v0QEgYO3QLaqsgxAWBBUqSK3BftRoLdHw1VXfZVQndRo_obsjOiZcyOnhsDrMOnK-xB7admk0nhkMeiNKI4fhYxRUJjVbxfgeA9xtmxuVMprkq81GxR1SGzHHby7aP2qXS8vluXa7PgSIiuqnrHkiIplYowzvM9ZrwrqV-LAaNNk7dGYC3X4_PrnvSwuoqms8JDvkVasdKg7xkR3RS8mY72LrrfWevmmdTD6DPVtFkwAuBJGTpHe1c7PtWe3RpM"
                )

                imageUrls.forEachIndexed { index, url ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.LightGray)
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = "Food representation $index",
                            contentScale = ContentScale.Crop,
                            alpha = 0.5f,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginContentPreview() {
    MealMateAppTheme {
        LoginContent(
            uiState = LoginUiState(
                username = "john_doe",
                password = "password123",
                isLoading = false,
                error = null,
                isSuccess = false
            ),
            onUsernameChanged = {},
            onPasswordChanged = {},
            onLoginClick = {},
            onNavigateToSignUp = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginContentLoadingPreview() {
    MealMateAppTheme {
        LoginContent(
            uiState = LoginUiState(
                username = "john_doe",
                password = "password123",
                isLoading = true,
                error = null,
                isSuccess = false
            ),
            onUsernameChanged = {},
            onPasswordChanged = {},
            onLoginClick = {},
            onNavigateToSignUp = {}
        )
    }
}
