package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.grace.campusmarketplace.ui.Theme.CampusMarketplaceTheme
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(
    navController: NavController
) {

    var email by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            // Back button
            TextButton(
                onClick = {
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                shape =

                RoundedCornerShape(12.dp)
            ) {

                Row(
                    verticalAlignment =
                    Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier =
                        Modifier.size(18.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        "Back to Login",
                        color =
                        MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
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
                    imageVector = Icons.Default.LockReset,
                    contentDescription = "Reset Password",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(
                    modifier = Modifier.height(16.dp)
                )

                Text(
                    text = "Forgot Password?",
                    style =
                    MaterialTheme.typography.headlineLarge
                )

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

                Text(
                    text = "Enter your campus email to receive a reset link",
                    style =
                    MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme
                        .onSurface
                        .copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(
                    modifier = Modifier.height(40.dp)
                )

                // Email input
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = {
                        Text("Campus Email")
                    },
                    modifier =
                    Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Email,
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
                    modifier = Modifier.height(24.dp)
                )

                // Reset button
                Button(
                    onClick = {
                        if (email.isNotEmpty() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Reset link sent to $email")
                            }
                        } else {
                            scope.launch {
                                snackbarHostState.showSnackbar("Please enter a valid email address")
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
                        "Send Reset Link",
                        style =
                        MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ForgotPasswordPreview() {

    CampusMarketplaceTheme {

        ForgotPasswordScreen(
            navController =
                rememberNavController()
        )
    }
}