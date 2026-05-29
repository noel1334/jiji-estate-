package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Property
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandTertiary
import com.example.ui.viewmodel.RealEstateViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PropertyDetailScreen(
    viewModel: RealEstateViewModel,
    propertyId: Long,
    onBack: () -> Unit,
    onStartChat: (Long) -> Unit
) {
    val properties by viewModel.allProperties.collectAsState()
    val activeProperty = properties.find { it.id == propertyId }

    if (activeProperty == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = BrandPrimary)
        }
        return
    }

    val scaffoldState = rememberBottomSheetScaffoldState()
    val context = LocalContext.current

    // Chat Trigger
    val currentUser by viewModel.currentUser.collectAsState()

    // Mortgage state
    var downPaymentPercent by remember { mutableStateOf(20f) }
    var loanTermYears by remember { mutableStateOf(15f) }
    val annualInterestRate = 18.5f // standard bank rate in Nigeria/sub-Saharan

    // Calculate mortgage
    val purchasePrice = activeProperty.price
    val downPaymentAmount = purchasePrice * (downPaymentPercent / 100)
    val principalLoan = purchasePrice - downPaymentAmount
    val monthlyInterestRate = (annualInterestRate / 100) / 12
    val totalMonths = loanTermYears.toInt() * 12
    
    val monthlyPaymentDue = if (principalLoan > 0) {
        if (monthlyInterestRate > 0) {
            (principalLoan * monthlyInterestRate) / (1 - Math.pow((1 + monthlyInterestRate).toDouble(), -totalMonths.toDouble())).toFloat()
        } else {
            principalLoan / totalMonths
        }
    } else {
        0.0
    }

    // AI generated description state
    val generatedDesc by viewModel.aiDescriptionState.collectAsState()
    val isAILoading by viewModel.aiLoading.collectAsState()

    // Map simulated points
    val nearbyPoints = listOf("Corona Secondary School (4 mins)", "Prestige General Hospital (8 mins)", "The City Center Mall (11 mins)")

    // Dialog state
    var showWhatsAppDialog by remember { mutableStateOf(false) }
    var showCallDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite(activeProperty.id) }) {
                        Icon(
                            imageVector = if (activeProperty.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Save Listing",
                            tint = if (activeProperty.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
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
        ) {
            // Large Carousel Slider simulated visual panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = if (isSystemInDarkTheme()) {
                                listOf(Color(0xFF343831), Color(0xFF161815))
                            } else {
                                listOf(Color(0xFFEBE8DF), Color(0xFF79766D))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Background visual drawing
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(BrandPrimary.copy(0.15f), BrandSecondary.copy(0.1f)),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, size.height)
                        )
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = when (activeProperty.type) {
                            "Apartment" -> Icons.Default.Apartment
                            "Commercial" -> Icons.Default.Business
                            "Land" -> Icons.Default.Landscape
                            else -> Icons.Default.Home
                        },
                        contentDescription = null,
                        tint = Color.White.copy(0.25f),
                        modifier = Modifier.size(80.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = activeProperty.title,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(0.85f),
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }

                // Featured stamp
                if (activeProperty.isFeatured) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BrandTertiary)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "PREMIUM MEMBER",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Bottom Content
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (activeProperty.status == "For Sale") BrandPrimary.copy(alpha = 0.12f) else BrandSecondary.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = activeProperty.status.uppercase(),
                            color = if (activeProperty.status == "For Sale") BrandPrimary else BrandSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    Text(
                        text = "₦" + NumberFormat.getNumberInstance(Locale.US).format(activeProperty.price) +
                                (if (activeProperty.status == "To Rent") " / year" else ""),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary
                    )
                }

                Text(
                    text = activeProperty.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, "Location marker", tint = BrandPrimary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = activeProperty.location,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.61f)
                    )
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(0.12f))

                // Core key property specs widgets
                Text(text = "Property Specs & Overview", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PropertySpecIndicatorChip(
                        icon = Icons.Default.Bed,
                        title = "Bedrooms",
                        value = "${activeProperty.bedrooms} Beds",
                        modifier = Modifier.weight(1f)
                    )

                    PropertySpecIndicatorChip(
                        icon = Icons.Default.Bathtub,
                        title = "Bathrooms",
                        value = "${activeProperty.bathrooms} Baths",
                        modifier = Modifier.weight(1f)
                    )

                    PropertySpecIndicatorChip(
                        icon = Icons.Default.Weekend,
                        title = "Furnished",
                        value = if (activeProperty.isFurnished) "Yes" else "No",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Main Description Card
                Column {
                    Text(text = "Description", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = generatedDesc ?: activeProperty.description,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }

                // AI writer assistant block (for Agents viewing, or as descriptive enhancer)
                if (currentUser?.id == activeProperty.agentId || currentUser?.role == "Agent") {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BrandPrimary.copy(alpha = 0.08f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BrandPrimary.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.AutoAwesome, null, tint = BrandPrimary)
                                Text(
                                    text = "Agent AI Marketing Writer",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = BrandPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Use Gemini AI to instantly generate a mesmerizing, high-conversion, professional description for this property.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    viewModel.generateDescriptionWithAI(
                                        title = activeProperty.title,
                                        type = activeProperty.type,
                                        bedrooms = activeProperty.bedrooms,
                                        location = activeProperty.location
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (isAILoading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                } else {
                                    Text(text = "Regenerate with AI Designer", fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }

                // Nearby landmarks lists
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "🏝️ Location & Nearby Landmarks", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        nearbyPoints.forEach { point ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, null, tint = BrandSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = point, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                            }
                        }
                    }
                }

                // Interactive Mortgage Calculator Section
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Calculate, null, tint = BrandPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Interactive Mortgage Calculator",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Project your monthly terms under Nigerian standard estate interest rates (currently ~18.5%).",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Term slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Down Payment: ${downPaymentPercent.toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(text = "₦" + NumberFormat.getNumberInstance(Locale.US).format(downPaymentAmount.toLong()), fontSize = 13.sp, color = BrandPrimary, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = downPaymentPercent,
                            onValueChange = { downPaymentPercent = it },
                            valueRange = 10f..80f,
                            colors = SliderDefaults.colors(thumbColor = BrandPrimary, activeTrackColor = BrandPrimary)
                        )

                        // Years Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Loan Duration: ${loanTermYears.toInt()} Years", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(text = "(${totalMonths} Mo)", fontSize = 13.sp, color = Color.Gray)
                        }
                        Slider(
                            value = loanTermYears,
                            onValueChange = { loanTermYears = it },
                            valueRange = 5f..30f,
                            colors = SliderDefaults.colors(thumbColor = BrandSecondary, activeTrackColor = BrandSecondary)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

                        Spacer(modifier = Modifier.height(12.dp))

                        // Calculated values
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "Monthly Mortgage Payment", fontSize = 12.sp, color = Color.Gray)
                                Text(
                                    text = "₦" + NumberFormat.getNumberInstance(Locale.US).format(monthlyPaymentDue.toLong()) + " / mo",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BrandPrimary)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = "Apply Now", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                // Mock Map graphic visualization via Drawing Canvas
                Column {
                    Text(text = "Map Real Estate Coordinates", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Draw background layout grid map style
                            drawRect(color = Color(0xFFE2E8F0))
                            
                            // Streets
                            drawLine(color = Color.White, start = Offset(0f, 150f), end = Offset(size.width, 150f), strokeWidth = 36f)
                            drawLine(color = Color.White, start = Offset(size.width / 2, 0f), end = Offset(size.width / 2, size.height), strokeWidth = 36f)
                            
                            // Coordinates pointer marker pin
                            drawCircle(color = Color.Red, radius = 16f, center = Offset(size.width / 2, size.height / 2))
                            drawCircle(color = Color.White, radius = 6f, center = Offset(size.width / 2, size.height / 2))
                        }

                        // Map detail indicator tag overlay
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(0.6f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(text = "📍 Lekki Phase 1 Center coordinates", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                // Interactive Agent / Contact Details panel
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(BrandPrimary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = BrandPrimary, modifier = Modifier.size(28.dp))
                            }

                            Column {
                                Text(
                                    text = activeProperty.agentName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activeProperty.agentPhone,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                                Text(
                                    text = "Response rate: 98% (Premium Agent)",
                                    fontSize = 11.sp,
                                    color = BrandTertiary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Direct In-App Chat Launcher
                        IconButton(
                            onClick = { onStartChat(activeProperty.agentId) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BrandPrimary)
                        ) {
                            Icon(Icons.Default.Chat, "Chat logo", tint = Color.White)
                        }
                    }
                }

                // Quick Buttons Panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showCallDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Phone, "Call")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Direct Call", fontSize = 14.sp)
                    }

                    Button(
                        onClick = { showWhatsAppDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)), // WhatsApp global signature green brand colors
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Message, "WhatsApp", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("WhatsApp", fontSize = 14.sp)
                    }
                }

                // Direct similar listings list rows
                Column {
                    Text(
                        text = "Similar Properties",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val similarList = properties.filter { it.type == activeProperty.type && it.id != activeProperty.id }

                    if (similarList.isEmpty()) {
                        Text(
                            text = "No other properties of identical type in Lekki, Lagos are listed currently.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(similarList) { item ->
                                Card(
                                    modifier = Modifier
                                        .width(220.dp)
                                        .clickable { viewModel.selectProperty(item.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(100.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(0xFF475569)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.HomeWork, null, tint = Color.White.copy(0.4f))
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(text = item.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        Text(text = "₦" + NumberFormat.getNumberInstance(Locale.US).format(item.price), color = BrandPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dialogs for Contacts action loops
        if (showWhatsAppDialog) {
            AlertDialog(
                onDismissRequest = { showWhatsAppDialog = false },
                title = { Text("Open WhatsApp Conversation?") },
                text = { Text("Open standard Jiji Estate secure portal with agent Group ${activeProperty.agentName} (+234 812 345 6789) to secure inspections or negotiate?") },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                        onClick = {
                            showWhatsAppDialog = false
                            try {
                                val intent = Intent(Intent.ACTION_VIEW)
                                intent.data = Uri.parse("https://api.whatsapp.com/send?phone=${activeProperty.agentPhone}&text=I%20am%20interested%20in%20your%20property%20listed%20on%20Jiji%20Estate:%20${activeProperty.title}")
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // fallback logic
                            }
                        }
                    ) {
                        Text("Connect WhatsApp", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showWhatsAppDialog = false }) {
                        Text("Back", color = Color.Gray)
                    }
                },
                shape = RoundedCornerShape(14.dp)
            )
        }

        if (showCallDialog) {
            AlertDialog(
                onDismissRequest = { showCallDialog = false },
                title = { Text("Initiate Direct Dial Phone Call?") },
                text = { Text("Place standard direct cellular phone call to premium Agent ${activeProperty.agentName} at ${activeProperty.agentPhone}?") },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                        onClick = {
                            showCallDialog = false
                            try {
                                val intent = Intent(Intent.ACTION_DIAL)
                                intent.data = Uri.parse("tel:${activeProperty.agentPhone}")
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // fallback
                            }
                        }
                    ) {
                        Text("Dial Call", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCallDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                },
                shape = RoundedCornerShape(14.dp)
            )
        }
    }
}

// Auxiliary chip detailers
@Composable
fun PropertySpecIndicatorChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(0.2f)),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = BrandPrimary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, fontSize = 11.sp, color = Color.Gray)
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
