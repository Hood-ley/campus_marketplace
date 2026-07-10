package com.grace.campusmarketplace.ui.Screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.grace.campusmarketplace.viewmodel.AuthViewModel
import com.grace.campusmarketplace.viewmodel.ProductState
import com.grace.campusmarketplace.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadProductsScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(),
    productViewModel: ProductViewModel = viewModel()
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    
    var schoolPickup by remember { mutableStateOf(true) }
    var homeDelivery by remember { mutableStateOf(false) }
    var isService by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Electronics") }

    var showTaxAgreement by remember { mutableStateOf(false) }

    val categories = listOf("Electronics", "Clothing", "Books", "Furniture", "Beauty & Hair", "Services", "Others")

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        imageUri = uri
    }

    val productState by productViewModel.productState.collectAsState()
    val profile by authViewModel.currentProfile.collectAsState()

    val isLoading = productState is ProductState.Loading

    LaunchedEffect(profile) {
        if (profile != null && !profile!!.hasAgreedToTax) {
            showTaxAgreement = true
        }
    }

    if (showTaxAgreement) {
        AlertDialog(
            onDismissRequest = { /* Prevent dismissal */ },
            title = { Text("Seller Tax Agreement") },
            text = {
                Text("By selling on Campus Marketplace, you agree to a 20% platform fee (tax) on every successful sale. This helps us maintain the platform and provide support.")
            },
            confirmButton = {
                Button(onClick = {
                    authViewModel.agreeToTax { success ->
                        if (success) showTaxAgreement = false
                    }
                }) {
                    Text("I Agree")
                }
            },
            dismissButton = {
                TextButton(onClick = { navController.popBackStack() }) {
                    Text("Cancel")
                }
            }
        )
    }

    LaunchedEffect(productState) {
        if (productState is ProductState.UploadSuccess) {
            productViewModel.resetState()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Upload Product", 
                        color = Color(0xFF4A148C), 
                        fontWeight = FontWeight.Bold 
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF4A148C)
                        )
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Field: Product Name
            Column {
                Text("Product Name", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Enter product name", color = Color.LightGray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.LightGray,
                        focusedBorderColor = Color(0xFF4A148C),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            }

            // Field: Price
            Column {
                Text("Price", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    placeholder = { Text("Enter price", color = Color.LightGray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.LightGray,
                        focusedBorderColor = Color(0xFF4A148C),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            }

            // Field: Description
            Column {
                Text("Description", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("Enter description", color = Color.LightGray) },
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color.LightGray,
                        focusedBorderColor = Color(0xFF4A148C),
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black
                    )
                )
            }

            // Image Picker Section
            Column {
                Text("Product Image", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF5F5F5))
                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (imageUri != null) {
                        androidx.compose.ui.layout.ContentScale.Crop
                        coil.compose.AsyncImage(
                            model = imageUri,
                            contentDescription = "Selected Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.AddAPhoto,
                                contentDescription = null,
                                tint = Color(0xFF4A148C)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text("Tap to select image", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Category
            Column {
                Text("Category", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Blue)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { 
                                selectedCategory = category
                                // Auto-check Service if category is Services or Beauty & Hair
                                if (category == "Services" || category == "Beauty & Hair") {
                                    isService = true
                                }
                            },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF4A148C).copy(alpha = 0.2f),
                                selectedLabelColor = Color(0xFF4A148C),
                                labelColor = Color.Black
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = Color.LightGray,
                                selectedBorderColor = Color(0xFF4A148C),
                                enabled = true,
                                selected = selectedCategory == category
                            )
                        )
                    }
                }
            }

            // Delivery Options
            Column {
                Text("Delivery Options", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF4A148C))
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = schoolPickup,
                        onCheckedChange = { schoolPickup = it },
                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFF4A148C))
                    )
                    Text("School Pickup", color = Color.Black)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = homeDelivery,
                        onCheckedChange = { homeDelivery = it },
                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFF4A148C))
                    )
                    Text("Home Delivery", color = Color.Black)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = isService,
                        onCheckedChange = { isService = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF4A148C))
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("This is a Service", fontWeight = FontWeight.Bold)
                        Text("Check this for Hair Styling, Nail work, etc.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Buttons
            Button(
                onClick = {
                    if (profile != null) {
                        productViewModel.uploadProduct(
                            context = context,
                            name = name,
                            description = description,
                            price = price.toDoubleOrNull() ?: 0.0,
                            category = selectedCategory,
                            imageUri = imageUri,
                            sellerId = profile!!.uid,
                            sellerName = profile!!.fullname,
                            isService = isService,
                            schoolPickup = schoolPickup,
                            homeDelivery = homeDelivery
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C)),
                enabled = !isLoading && name.isNotBlank() && price.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Upload Product", fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, Color(0xFF4A148C))
            ) {
                Text("Cancel", color = Color(0xFF4A148C), fontWeight = FontWeight.Bold)
            }
        }
    }
}
