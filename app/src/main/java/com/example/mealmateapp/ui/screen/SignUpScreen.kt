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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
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
import com.example.mealmateapp.ui.viewmodel.SignUpUiState
import com.example.mealmateapp.ui.viewmodel.SignUpViewModel

@Composable
fun SignUpScreen(
    onSignUpSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SignUpViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSignUpSuccess()
            viewModel.resetState()
        }
    }

    SignUpContent(
        uiState = uiState,
        onUsernameChanged = { viewModel.onUsernameChanged(it) },
        onPasswordChanged = { viewModel.onPasswordChanged(it) },
        onTermsAcceptedChanged = { viewModel.onTermsAcceptedChanged(it) },
        onSignUpClick = { viewModel.signup() },
        onNavigateToLogin = onNavigateToLogin,
        modifier = modifier
    )
}

@Composable
fun SignUpContent(
    uiState: SignUpUiState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTermsAcceptedChanged: (Boolean) -> Unit,
    onSignUpClick: () -> Unit,
    onNavigateToLogin: () -> Unit,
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
                    .size(400.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                PrimaryGreen.copy(alpha = 0.15f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(300.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                SecondaryContainer.copy(alpha = 0.2f),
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

            // Header Section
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
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Create Account",
                    fontFamily = HankenGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = TextMain
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Join MealMate to start tracking your nutrition.",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 16.sp,
                    color = Color(0xFF404943),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(280.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Sign Up Form Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, OutlineVariantColor.copy(alpha = 0.8f), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceCard,
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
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

                    // Username Input
                    MealMateTextField(
                        label = "Username",
                        value = uiState.username,
                        onValueChange = onUsernameChanged,
                        placeholder = "Choose a unique username",
                        leadingIcon = Icons.Default.Person
                    )

                    // Password Input
                    MealMateTextField(
                        label = "Password",
                        value = uiState.password,
                        onValueChange = onPasswordChanged,
                        placeholder = "Create a strong password",
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        isPasswordVisible = isPasswordVisible,
                        onPasswordToggleClick = { isPasswordVisible = !isPasswordVisible }
                    )

                    // Terms and Conditions checkbox
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Checkbox(
                            checked = uiState.isTermsAccepted,
                            onCheckedChange = onTermsAcceptedChanged,
                            colors = CheckboxDefaults.colors(
                                checkedColor = PrimaryGreen,
                                uncheckedColor = OutlineVariantColor
                            ),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "I agree to the Terms of Service and Privacy Policy.",
                                fontFamily = HankenGroteskFamily,
                                fontSize = 14.sp,
                                color = Color(0xFF404943),
                                lineHeight = 18.sp
                            )
                        }
                    }

                    // Action Buttons (Sign Up Solid, OR, Login Outline)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Sign Up button
                        Button(
                            onClick = onSignUpClick,
                            enabled = !uiState.isLoading,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen,
                                contentColor = Color.White,
                                disabledContainerColor = PrimaryGreen.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 2.dp,
                                pressedElevation = 1.dp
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
                                        text = "Sign Up",
                                        fontFamily = HankenGroteskFamily,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Divider OR
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = OutlineVariantColor
                            )
                            Text(
                                text = "OR",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                color = OutlineColor,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = OutlineVariantColor
                            )
                        }

                        // Login Button (Navigation back)
                        OutlinedButton(
                            onClick = onNavigateToLogin,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = PrimaryGreen
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Text(
                                text = "Login",
                                fontFamily = HankenGroteskFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Footer Contact support
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Need help? ",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 14.sp,
                    color = Color(0xFF404943)
                )
                Text(
                    text = "Contact Support",
                    fontFamily = HankenGroteskFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryGreen,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { /* No action defined in V1 */ }
                )
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpContentPreview() {
    MealMateAppTheme {
        SignUpContent(
            uiState = SignUpUiState(
                username = "john_doe",
                password = "secure_password",
                isTermsAccepted = true,
                isLoading = false,
                error = null,
                isSuccess = false
            ),
            onUsernameChanged = {},
            onPasswordChanged = {},
            onTermsAcceptedChanged = {},
            onSignUpClick = {},
            onNavigateToLogin = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SignUpContentUncheckedPreview() {
    MealMateAppTheme {
        SignUpContent(
            uiState = SignUpUiState(
                username = "john_doe",
                password = "secure_password",
                isTermsAccepted = false,
                isLoading = false,
                error = "You must agree to the Terms and Privacy Policy",
                isSuccess = false
            ),
            onUsernameChanged = {},
            onPasswordChanged = {},
            onTermsAcceptedChanged = {},
            onSignUpClick = {},
            onNavigateToLogin = {}
        )
    }
}
