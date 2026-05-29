package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.viewmodel.RealEstateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddListingScreen(
    viewModel: RealEstateViewModel,
    onSuccess: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var priceInput by remember { mutableStateOf("") }
    var locationInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }
    
    var typeSelected by remember { mutableStateOf("Apartment") } // "Apartment", "House", "Land", "Commercial"
    var statusSelected by remember { mutableStateOf("For Sale") } // "For Sale", "To Rent"
    
    var bedroomsInput by remember { mutableStateOf("3") }
    var bathroomsInput by remember { mutableStateOf("3") }
    var isFurnished by remember { mutableStateOf(false) }

    // Upload mock image list
    val uploadedImages = remember { mutableStateListOf("prop_pic_1", "prop_pic_2") }

    val aiResponse by viewModel.aiDescriptionState.collectAsState()
    val isAILoading by viewModel.aiLoading.collectAsState()

    // Sync generated AI description with description field
    LaunchedEffect(aiResponse) {
        if (!aiResponse.isNullOrEmpty()) {
            descriptionInput = aiResponse!!
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Publish Property Listing", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Upload media
            Text("Listing Media & Photos", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Add button trigger
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(0.3f))
                        .border(1.dp, BrandPrimary.copy(0.4f), RoundedCornerShape(10.dp))
                        .clickable { uploadedImages.add("prop_pic_${uploadedImages.size + 1}") },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddPhotoAlternate, "Upload", tint = BrandPrimary)
                        Text("Add Photo", fontSize = 11.sp, color = BrandPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                // Show uploaded photos mock
                uploadedImages.forEachIndexed { idx, visual ->
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF334155))
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Image, "Uploaded photo", tint = Color.White.copy(0.5f))
                            Text("Image #$idx", color = Color.White.copy(0.7f), fontSize = 10.sp)
                        }

                        // Close trigger
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = "Remove photo",
                            tint = Color.Red,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(18.dp)
                                .clickable { uploadedImages.remove(visual) }
                        )
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.outline.copy(0.12f))

            // Standard details form fields
            Text("Listing Information", fontWeight = FontWeight.Bold, fontSize = 14.sp)

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Listing Title") },
                placeholder = { Text("e.g., Luxury 4 Bedroom Estate Duplex") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            // Select Status (Buy, Rent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("For Sale", "To Rent").forEach { status ->
                    val selected = statusSelected == status
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) BrandPrimary else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { statusSelected = status }
                            .border(
                                1.dp,
                                if (selected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(0.2f),
                                RoundedCornerShape(8.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = status,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Select Type selector grid rows
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Apartment", "House", "Land", "Commercial").forEach { currentType ->
                    val selected = typeSelected == currentType
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) BrandSecondary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface)
                            .border(
                                1.dp,
                                if (selected) BrandSecondary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { typeSelected = currentType }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentType,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) BrandSecondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            OutlinedTextField(
                value = priceInput,
                onValueChange = { priceInput = it },
                label = { Text("Price (in Naira - ₦)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            OutlinedTextField(
                value = locationInput,
                onValueChange = { locationInput = it },
                label = { Text("Location Address (e.g., Lekki Phase 1, Lagos)") },
                placeholder = { Text("Ikeja GRA, Lagos / Gwarinpa, Abuja") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            )

            // Specs fields row (Beds and baths)
            if (typeSelected != "Land") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = bedroomsInput,
                        onValueChange = { bedroomsInput = it },
                        label = { Text("Bedrooms") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = bathroomsInput,
                        onValueChange = { bathroomsInput = it },
                        label = { Text("Bathrooms") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                // Furnished toggles row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isFurnished = !isFurnished }
                ) {
                    Checkbox(
                        checked = isFurnished,
                        onCheckedChange = { isFurnished = it },
                        colors = CheckboxDefaults.colors(checkedColor = BrandPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("This property is fully furnished & serviced")
                }
            }

            Divider(color = MaterialTheme.colorScheme.outline.copy(0.12f))

            // AI copywriter button trigger
            Card(
                colors = CardDefaults.cardColors(containerColor = BrandPrimary.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Need Marketing Text?", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandPrimary)
                        Text("Let Gemini write a brilliant persuasive description based on your inputs.", fontSize = 11.sp, color = Color.Gray)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandPrimary)
                            .clickable {
                                if (title.isNotEmpty() && locationInput.isNotEmpty()) {
                                    viewModel.generateDescriptionWithAI(
                                        title = title,
                                        type = typeSelected,
                                        bedrooms = bedroomsInput.toIntOrNull() ?: 3,
                                        location = locationInput
                                    )
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        if (isAILoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp))
                        } else {
                            Text(text = "AI Write", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Description text fields
            OutlinedTextField(
                value = descriptionInput,
                onValueChange = { descriptionInput = it },
                label = { Text("Property Details & Marketing Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                maxLines = 6,
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Submit buttons
            Button(
                onClick = {
                    if (title.isNotEmpty() && priceInput.isNotEmpty() && locationInput.isNotEmpty()) {
                        viewModel.addListing(
                            title = title,
                            description = descriptionInput.ifEmpty { "Beautful and newly listed $bedroomsInput bed $typeSelected located in the high brow estate area of $locationInput." },
                            price = priceInput.toDoubleOrNull() ?: 1500000.0,
                            type = typeSelected,
                            bedrooms = bedroomsInput.toIntOrNull() ?: 0,
                            bathrooms = bathroomsInput.toIntOrNull() ?: 0,
                            location = locationInput,
                            status = statusSelected,
                            isFurnished = isFurnished,
                            images = uploadedImages,
                            onSuccess = onSuccess
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Publish Property Now", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}
