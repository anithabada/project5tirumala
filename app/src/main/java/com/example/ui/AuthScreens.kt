package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserEntity
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SoftCream
import com.example.viewmodel.AuthSubScreen
import com.example.viewmodel.TirumalaViewModel
import kotlinx.coroutines.launch

@Composable
fun AuthScreens(viewModel: TirumalaViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftCream)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("auth_scaffold_box")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Beautiful Rounded Golden Crest Logo Image Badge
            Box(
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(SoftCream)
                    .border(2.dp, RoyalGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_logo),
                    contentDescription = "Tirumala Logo",
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Header Brand
            Text(
                text = "TIRUMALA",
                fontSize = 32.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = DeepMaroon,
                letterSpacing = 6.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("auth_brand_heading")
            )
            Text(
                text = "EPITOME OF LUXURY WEAR",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = RoyalGold,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            // Switch sub-screens
            when (viewModel.currentAuthSubScreen) {
                is AuthSubScreen.Login -> LoginScreen(viewModel)
                is AuthSubScreen.Register -> RegisterScreen(viewModel)
                is AuthSubScreen.ForgotPassword -> ForgotPasswordScreen(viewModel)
                is AuthSubScreen.EmailVerification -> EmailVerificationScreen(viewModel)
            }
        }
    }
}

@Composable
fun LoginScreen(viewModel: TirumalaViewModel) {
    var passwordVisible by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("login_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "WELCOME TO THE SHOWROOM",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DeepMaroon,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Username input
            OutlinedTextField(
                value = viewModel.authEmail,
                onValueChange = { viewModel.authEmail = it },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = DeepMaroon) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = Color.LightGray,
                    focusedLabelColor = DeepMaroon
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("username_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Password Input
            OutlinedTextField(
                value = viewModel.authPassword,
                onValueChange = { viewModel.authPassword = it },
                label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = DeepMaroon) },
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(image, contentDescription = null, tint = DeepMaroon)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RoyalGold,
                    unfocusedBorderColor = Color.LightGray,
                    focusedLabelColor = DeepMaroon
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_input")
            )

            // Forgot Password link
            Text(
                text = "Forgot Password?",
                color = DeepMaroon,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(vertical = 12.dp)
                    .clickable { viewModel.currentAuthSubScreen = AuthSubScreen.ForgotPassword }
                    .testTag("forgot_password_link")
            )

            // Error Message display
            AnimatedVisibility(visible = viewModel.authErrorMsg.isNotEmpty()) {
                Text(
                    text = viewModel.authErrorMsg,
                    color = Color.Red,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .testTag("auth_error_banner")
                )
            }

            // LOGIN BUTTON
            Button(
                onClick = { viewModel.login() },
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("login_button")
            ) {
                Text("ENTER THE ARCHIVES", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick bypass buttons for easier review
            Divider(color = Color.LightGray, modifier = Modifier.padding(bottom = 16.dp))
            
            Text(
                text = "ROYAL MEMBERS DIRECT ACCESS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = RoyalGold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // User direct
                OutlinedButton(
                    onClick = {
                        viewModel.authEmail = "demo@tirumala.com"
                        viewModel.authPassword = "demo123"
                        viewModel.login()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepMaroon),
                    border = BorderStroke(1.2.dp, RoyalGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("direct_user_bypass")
                ) {
                    Text("Princess VIP", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                // Admin direct
                OutlinedButton(
                    onClick = {
                        viewModel.authEmail = "admin@tirumala.com"
                        viewModel.authPassword = "admin123"
                        viewModel.login()
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6E4E00)),
                    border = BorderStroke(1.2.dp, RoyalGold),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("direct_admin_bypass")
                ) {
                    Text("Royal Admin", fontSize = 11.sp, color = DeepMaroon, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text("First visit with us? ", fontSize = 14.sp)
        Text(
            text = "Create Royal Profile",
            color = DeepMaroon,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .clickable { viewModel.currentAuthSubScreen = AuthSubScreen.Register }
                .testTag("register_navigation_link")
        )
    }
}

@Composable
fun RegisterScreen(viewModel: TirumalaViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CREATE YOUR HEIR PROFILE",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DeepMaroon,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = viewModel.authFullName,
                onValueChange = { viewModel.authFullName = it },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = DeepMaroon) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_fullname_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.authEmail,
                onValueChange = { viewModel.authEmail = it },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = DeepMaroon) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_email_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            var passVisible by remember { mutableStateOf(false) }
            var confirmPassVisible by remember { mutableStateOf(false) }

            OutlinedTextField(
                value = viewModel.authPassword,
                onValueChange = { viewModel.authPassword = it },
                label = { Text("Secure Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = DeepMaroon) },
                trailingIcon = {
                    val image = if (passVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passVisible = !passVisible }) {
                        Icon(image, contentDescription = null, tint = DeepMaroon)
                    }
                },
                visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_password_input")
            )

            // Password Strength Indicator Meter
            if (viewModel.authPassword.isNotEmpty()) {
                val pass = viewModel.authPassword
                val hasLetter = pass.any { it.isLetter() }
                val hasDigit = pass.any { it.isDigit() }
                val lengthVal = pass.length

                val (strengthText, color) = when {
                    lengthVal >= 8 && hasLetter && hasDigit -> "STRONG SECURITY LOCK" to Color(0xFF2E7D32)
                    lengthVal >= 6 -> "MEDIUM PROTECTION" to Color(0xFFE65100)
                    else -> "WEAK PASSWORD" to Color(0xFFC62828)
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Password Strength:", fontSize = 10.sp, color = Color.Gray)
                    Text(strengthText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color)
                }
                LinearProgressIndicator(
                    progress = when {
                        lengthVal >= 8 && hasLetter && hasDigit -> 1f
                        lengthVal >= 6 -> 0.6f
                        else -> 0.3f
                    },
                    color = color,
                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Confirm Password field
            OutlinedTextField(
                value = viewModel.authConfirmPassword,
                onValueChange = { viewModel.authConfirmPassword = it },
                label = { Text("Confirm Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = DeepMaroon) },
                trailingIcon = {
                    val image = if (confirmPassVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { confirmPassVisible = !confirmPassVisible }) {
                        Icon(image, contentDescription = null, tint = DeepMaroon)
                    }
                },
                visualTransformation = if (confirmPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("register_confirm_password_input")
            )

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedVisibility(visible = viewModel.authErrorMsg.isNotEmpty()) {
                Text(
                    text = viewModel.authErrorMsg,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Button(
                onClick = { viewModel.register() },
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("register_submit_button")
            ) {
                Text("PETITION AN ACCESS ACCOUNT", fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        Text("Already registered? ", fontSize = 14.sp)
        Text(
            text = "Back to Login",
            color = DeepMaroon,
            fontWeight = FontWeight.Bold,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier.clickable { viewModel.currentAuthSubScreen = AuthSubScreen.Login }
        )
    }
}

@Composable
fun ForgotPasswordScreen(viewModel: TirumalaViewModel) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "RECOVER ACCOUNT KEYS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DeepMaroon,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "We will transmit key recovery parameters to your verified address in the vault network.",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = viewModel.authEmail,
                onValueChange = { viewModel.authEmail = it },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = DeepMaroon) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedVisibility(visible = viewModel.authSuccessMsg.isNotEmpty()) {
                Text(
                    text = viewModel.authSuccessMsg,
                    color = Color(0xFF1E7B34),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Button(
                onClick = { viewModel.sendForgotCode() },
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("DISPATCH KEY RESET", fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
        text = "Back to Login",
        color = DeepMaroon,
        fontWeight = FontWeight.Bold,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable { viewModel.currentAuthSubScreen = AuthSubScreen.Login }
    )
}

@Composable
fun EmailVerificationScreen(viewModel: TirumalaViewModel) {
    var codeText by remember { mutableStateOf("") }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CREDENTIAL VAULT OTP",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = DeepMaroon,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "A mockup email code was triggered to verify access. For our showcase testing, please input the code: 7777",
                fontSize = 13.sp,
                color = Color.DarkGray,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            OutlinedTextField(
                value = codeText,
                onValueChange = { codeText = it },
                label = { Text("4-Digit Security Code") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = RoyalGold, focusedLabelColor = DeepMaroon),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verification_code_input")
            )

            Spacer(modifier = Modifier.height(20.dp))

            AnimatedVisibility(visible = viewModel.authErrorMsg.isNotEmpty()) {
                Text(
                    text = viewModel.authErrorMsg,
                    color = Color.Red,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Button(
                onClick = { viewModel.verifyCode(codeText) },
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("verify_code_button")
            ) {
                Text("VERIFY & OPEN DOORS", fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
        text = "Abort and sign in with demo",
        color = DeepMaroon,
        fontWeight = FontWeight.Bold,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable {
            viewModel.currentAuthSubScreen = AuthSubScreen.Login
            viewModel.authEmail = "demo@tirumala.com"
            viewModel.authPassword = "demo123"
            viewModel.login()
        }
    )
}
