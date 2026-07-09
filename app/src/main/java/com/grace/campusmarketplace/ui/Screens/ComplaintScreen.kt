package com.grace.campusmarketplace.ui.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.grace.campusmarketplace.model.Complaint
import com.grace.campusmarketplace.viewmodel.AuthViewModel
import com.grace.campusmarketplace.viewmodel.ComplaintState
import com.grace.campusmarketplace.viewmodel.ComplaintViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintScreen(
    navController: NavController,
    targetId: String,
    targetName: String,
    authViewModel: AuthViewModel = viewModel(),
    complaintViewModel: ComplaintViewModel = viewModel()
) {
    var message by remember { mutableStateOf("") }
    val complaintState by complaintViewModel.complaintState.collectAsState()
    val currentProfile by authViewModel.currentProfile.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(complaintState) {
        if (complaintState is ComplaintState.Success) {
            snackbarHostState.showSnackbar((complaintState as ComplaintState.Success).message)
            complaintViewModel.resetState()
            navController.popBackStack()
        } else if (complaintState is ComplaintState.Error) {
            snackbarHostState.showSnackbar((complaintState as ComplaintState.Error).message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Report Issue", fontWeight = FontWeight.Bold, color = Color(0xFF4A148C)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF4A148C))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "What is the problem with $targetName?",
                style = MaterialTheme.typography.titleMedium,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                label = { Text("Describe your complaint") },
                modifier = Modifier.fillMaxWidth().height(200.dp),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF4A148C),
                    focusedLabelColor = Color(0xFF4A148C),
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val profile = currentProfile
                    if (profile != null && message.isNotBlank()) {
                        val complaint = Complaint(
                            userId = profile.uid,
                            userName = profile.fullname,
                            targetId = targetId,
                            targetName = targetName,
                            message = message
                        )
                        complaintViewModel.submitComplaint(complaint)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C)),
                enabled = message.isNotBlank() && complaintState !is ComplaintState.Loading
            ) {
                if (complaintState is ComplaintState.Loading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Submit Complaint", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Note: Only administrators can read and resolve this complaint.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}
