package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.grace.campusmarketplace.navigation.Screen
import com.grace.campusmarketplace.ui.Theme.CampusMarketplaceTheme

@Composable
fun RegisterScreen(navController: NavController) {

    // state for registration fields
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember {
        mutableStateOf(false)
    }

    var confirmPasswordVisible by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                MaterialTheme.colorScheme.background
            ),
        contentAlignment = Alignment.Center
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            horizontalAlignment =
                Alignment.CenterHorizontally,
            verticalArrangement =
                Arrangement.Center
        ) {

            Icon(
                imageVector = Icons.Default.PersonAdd,
                contentDescription = "Register Icon",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = "Create Account",
                style =
                    MaterialTheme.typography.headlineLarge
            )

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Text(
                text = "Join Campus Marketplace today",
                style =
                    MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme
                    .onSurface
                    .copy(alpha = 0.6f)
            )

            Spacer(
                modifier = Modifier.height(32.dp)
            )

            // Full Name
            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                },
                label = {
                    Text("Full Name")
                },
                modifier =
                    Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector =
                            Icons.Default.Person,
                        contentDescription = null
                    )
                },
                singleLine = true,
                shape =
                    RoundedCornerShape(12.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // Email
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                },
                label = {
                    Text("Campus Email")
                },
                modifier =
                    Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector =
                            Icons.Default.Email,
                        contentDescription = null
                    )
                },
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType =
                            KeyboardType.Email
                    ),
                singleLine = true,
                shape =
                    RoundedCornerShape(12.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // Password
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                },
                label = {
                    Text("Password")
                },
                modifier =
                    Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector =
                            Icons.Default.Lock,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            passwordVisible =
                                !passwordVisible
                        }
                    ) {
                        Icon(
                            imageVector =
                                if (passwordVisible)
                                    Icons.Default.Visibility
                                else
                                    Icons.Default.VisibilityOff,
                            contentDescription = null
                        )
                    }
                },
                visualTransformation =
                    if (passwordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType =
                            KeyboardType.Password
                    ),
                singleLine = true,
                shape =
                    RoundedCornerShape(12.dp)
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            // Confirm Password
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                },
                label = {
                    Text("Confirm Password")
                },
                modifier =
                    Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        imageVector =
                            Icons.Default.LockClock,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            confirmPasswordVisible =
                                !confirmPasswordVisible
                        }
                    ) {
                        Icon(
                            imageVector =
                                if (confirmPasswordVisible)
                                    Icons.Default.Visibility
                                else
                                    Icons.Default.VisibilityOff,
                            contentDescription = null
                        )
                    }
                },
                visualTransformation =
                    if (confirmPasswordVisible)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType =
                            KeyboardType.Password
                    ),
                singleLine = true,
                shape =
                    RoundedCornerShape(12.dp)
            )

            Spacer(
                modifier = Modifier.height(24.dp)
            )

            // Register Button
            Button(
                onClick = {

                    navController.navigate(
                        Screen.Dashboard.route
                    ) {
                        popUpTo(
                            Screen.Login.route
                        ) {
                            inclusive = true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape =
                    RoundedCornerShape(12.dp)
            ) {

                Text(
                    "Sign Up",
                    style =
                        MaterialTheme.typography.bodyLarge
                )
            }
        }

        // Login Link
        TextButton(
            onClick = {

                navController.navigate(
                    Screen.Login.route
                ) {
                    popUpTo(
                        Screen.Register.route
                    ) {
                        inclusive = true
                    }
                }
            },
            modifier =
                Modifier.align(
                    Alignment.BottomCenter
                ),
            shape =
                RoundedCornerShape(12.dp)
        ) {

            Text(
                "Already have an account? Login",
                color =
                    MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RegisterPreview() {

    CampusMarketplaceTheme {

        RegisterScreen(
            navController =
                rememberNavController()
        )
    }
}
