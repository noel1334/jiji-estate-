package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Property
import com.example.ui.viewmodel.SearchFilters
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandTertiary
import com.example.ui.viewmodel.RealEstateViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: RealEstateViewModel,
    onNavigateToPropertyDetail: (Long) -> Unit
) {
    val properties by viewModel.filteredProperties.collectAsState()
    val filters by viewModel.currentFilters.collectAsState()
    val searchKeyword = filters.keyword
    val activeType = filters.type
    val activeStatus = filters.status
    val sortBySelected = filters.sortBy

    // Filter Sheet states
    var showFilterSheet by remember { mutableStateOf(false) }
    var showAISearchDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
                    .padding(vertical = 12.dp, horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Find Your Dream Home",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, "Location", tint = BrandPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Lagos, Nigeria",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    // Smart AI Matcher Bullet Indicator helper triggers
                    IconButton(
                        onClick = { showAISearchDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Assistant",
                            tint = BrandPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar + Filter Trigger Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchKeyword,
                        onValueChange = { viewModel.updateKeyword(it) },
                        placeholder = { Text("Search properties in Lagos...", color = Color(0xFF48473E).copy(alpha = 0.7f), fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, "Search", tint = BrandTertiary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color(0xFFF1EFE7),
                            unfocusedContainerColor = Color(0xFFF1EFE7),
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                        ),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("home_search_bar"),
                        shape = RoundedCornerShape(26.dp)
                    )

                    IconButton(
                        onClick = { showFilterSheet = true },
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(BrandPrimary)
                    ) {
                        Icon(Icons.Default.FilterList, "Filter details", tint = Color.White)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Horizontal Quick Rent vs Sale status selectors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "For Sale", "To Rent").forEach { status ->
                    val selected = activeStatus == status
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) BrandPrimary else MaterialTheme.colorScheme.surface
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.updateStatus(status) }
                            .border(
                                1.dp,
                                if (selected) Color.Transparent else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                RoundedCornerShape(10.dp)
                            )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = status,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Categories horizontal slider Row with beautiful custom emblems
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    CategoryItemChip(
                        title = "All Types",
                        icon = Icons.Default.GridOn,
                        selected = activeType == "All",
                        onClick = { viewModel.updateType("All") }
                    )
                }
                item {
                    CategoryItemChip(
                        title = "Apartment",
                        icon = Icons.Default.Apartment,
                        selected = activeType == "Apartment",
                        onClick = { viewModel.updateType("Apartment") }
                    )
                }
                item {
                    CategoryItemChip(
                        title = "House",
                        icon = Icons.Default.Home,
                        selected = activeType == "House",
                        onClick = { viewModel.updateType("House") }
                    )
                }
                item {
                    CategoryItemChip(
                        title = "Commercial",
                        icon = Icons.Default.Business,
                        selected = activeType == "Commercial",
                        onClick = { viewModel.updateType("Commercial") }
                    )
                }
                item {
                    CategoryItemChip(
                        title = "Land",
                        icon = Icons.Default.Landscape,
                        selected = activeType == "Land",
                        onClick = { viewModel.updateType("Land") }
                    )
                }
            }

            // Sorted by subheader
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${properties.size} Properties Available",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showFilterSheet = true }
                ) {
                    Text(
                        text = "Sort: $sortBySelected",
                        fontSize = 13.sp,
                        color = BrandPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Sorting details",
                        tint = BrandPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Main Listing Grid View list
            if (properties.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SearchOff,
                            contentDescription = "No results",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Listings Match Your Filters",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Try adjusting your search filters or clear inputs to see everything.",
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                viewModel.currentFilters.value = SearchFilters()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                        ) {
                            Text("Reset All Filters")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        AgentSpotlightCard()
                    }
                    items(properties, key = { it.id }) { property ->
                        PropertyListingCard(
                            property = property,
                            onClick = { onNavigateToPropertyDetail(property.id) },
                            onFavoriteClick = { viewModel.toggleFavorite(property.id) }
                        )
                    }
                }
            }
        }

        // Search Filters Bottom Sheet
        if (showFilterSheet) {
            ModalBottomSheet(
                onDismissRequest = { showFilterSheet = false },
                dragHandle = { BottomSheetDefaults.DragHandle() },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                FilterFormContent(
                    viewModel = viewModel,
                    onDismiss = { showFilterSheet = false }
                )
            }
        }

        // AI Matcher Dialog
        if (showAISearchDialog) {
            AIPromptDialog(
                viewModel = viewModel,
                onDismiss = { showAISearchDialog = false },
                onNavigateToDetail = { id ->
                    showAISearchDialog = false
                    onNavigateToPropertyDetail(id)
                }
            )
        }
    }
}

// Agent Spotlight helper Composable
@Composable
fun AgentSpotlightCard() {
    val isDark = isSystemInDarkTheme()
    val bgColor = if (isDark) Color(0xFF222B24) else Color(0xFFE7F0EB)
    val borderColor = if (isDark) Color(0xFF334237) else Color(0xFFCCE0D5)
    val textColor = if (isDark) Color(0xFFE5E2DA) else Color(0xFF1C1B17)
    val subTextColor = if (isDark) Color(0xFF94B0A0) else Color(0xFF5D7C6B)

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(24.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "AGENT SPOTLIGHT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Sarah Adebayo",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
                Text(
                    text = "Verified Professional • 42 Listings",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = subTextColor
                )
            }

            // Avatar badge SA
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(BrandPrimary)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SA",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// Category helper Composable
@Composable
fun CategoryItemChip(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val containerColor = if (selected) {
        BrandPrimary
    } else {
        if (isDark) MaterialTheme.colorScheme.surface else Color(0xFFF1EFE7)
    }
    val contentColor = if (selected) {
        Color.White
    } else {
        if (isDark) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f) else Color(0xFF48473E)
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor
            )
        }
    }
}

// Custom Grid Item layout styled cleanly
@Composable
fun PropertyListingCard(
    property: Property,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val outerBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
    val dividerColor = if (isDark) MaterialTheme.colorScheme.outline.copy(alpha = 0.15f) else Color(0xFFF1EFE7)
    val emblemBg = if (isDark) Color(0xFF2E332E) else Color(0xFFF1EFE7)

    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, outerBorderColor, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Top Section with custom image simulation panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF343831), Color(0xFF161815))
                            } else {
                                listOf(Color(0xFFEBE8DF), Color(0xFF79766D))
                            }
                        )
                    )
            ) {
                // Background subtle graphic drawing representing real estate aesthetic
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Badge container status
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Rent/Sale badge
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(BrandPrimary)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = property.status.uppercase(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            // Featured badge
                            if (property.isFeatured) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(BrandTertiary)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "FEATURED",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Save favorite round toggle button
                        IconButton(
                            onClick = { onFavoriteClick() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                        ) {
                            Icon(
                                imageVector = if (property.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Add Favorite",
                                tint = if (property.isFavorite) Color.Red else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Bottom info label inside image panel
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        // Cozy Home vector icon
                        Icon(
                            imageVector = when(property.type) {
                                "Apartment" -> Icons.Default.Apartment
                                "Commercial" -> Icons.Default.Business
                                "Land" -> Icons.Default.Landscape
                                else -> Icons.Default.Home
                            },
                            contentDescription = null,
                            tint = Color.White.copy(0.25f),
                            modifier = Modifier.size(48.dp)
                        )

                        // Big Bold Price overlay at bottom-left of image
                        Text(
                            text = "₦" + NumberFormat.getNumberInstance(Locale.US).format(property.price) +
                                    (if (property.status == "To Rent") " / yr" else ""),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(0.35f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Bottom Content details
            Column(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                // Title
                Text(
                    text = property.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Location row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Pos",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = property.location,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Divider(color = dividerColor, thickness = 1.dp)

                Spacer(modifier = Modifier.height(10.dp))

                // Specs bed/bath/furnished rows (Pill items like inside HTML layout)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (property.type != "Land") {
                        // Bed count
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(emblemBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🛏️", fontSize = 13.sp)
                            }
                            Text(
                                text = "${property.bedrooms} Bed${if (property.bedrooms > 1) "s" else ""}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Bath count
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(emblemBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🚿", fontSize = 13.sp)
                            }
                            Text(
                                text = "${property.bathrooms} Bath${if (property.bathrooms > 1) "s" else ""}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Size measurement
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(emblemBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📐", fontSize = 12.sp)
                            }
                            Text(
                                text = "320m²",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(emblemBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("📐", fontSize = 12.sp)
                            }
                            Text(
                                text = "Dry Land plot",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Verified Agent tag or similar details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Added " + property.dateAdded,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )

                    Text(
                        text = "Verified Agent",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF67947B) else BrandPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(BrandPrimary.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

// Search Filter Form Sheet layout Composable
@Composable
fun FilterFormContent(
    viewModel: RealEstateViewModel,
    onDismiss: () -> Unit
) {
    val filters by viewModel.currentFilters.collectAsState()
    val filterType = filters.type
    val sortBySelected = filters.sortBy
    val bedroomsSelected = filters.bedrooms

    var minPriceInput by remember { mutableStateOf(filters.minPrice.toLong().toString()) }
    var maxPriceInput by remember { mutableStateOf(filters.maxPrice.toLong().toString()) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Apply Filters",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            TextButton(
                onClick = {
                    viewModel.currentFilters.value = SearchFilters()
                    minPriceInput = "0"
                    maxPriceInput = "500000000"
                    onDismiss()
                }
            ) {
                Text("Clear All", color = Color.Red)
            }
        }

        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

        // Sort By Selection
        Text("Sort Listings By", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Newest", "Price Low to High", "Price High to Low").forEach { criteria ->
                val active = sortBySelected == criteria
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) BrandPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (active) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .clickable { viewModel.updateSortBy(criteria) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = criteria,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) BrandPrimary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }

        // Bedroom selection Row
        Text("Minimum Bedrooms", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0, 1, 2, 3, 4).forEach { count ->
                val active = bedroomsSelected == count
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) BrandPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface)
                        .border(1.dp, if (active) BrandPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                        .clickable { viewModel.updateBedrooms(count) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (count == 0) "Any" else "$count+",
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) BrandPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Price Min and Max
        Text("Price Range (₦)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = minPriceInput,
                onValueChange = { minPriceInput = it },
                label = { Text("Min Price") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            )

            OutlinedTextField(
                value = maxPriceInput,
                onValueChange = { maxPriceInput = it },
                label = { Text("Max Price") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                viewModel.updatePriceRange(
                    minPriceInput.toDoubleOrNull() ?: 0.0,
                    maxPriceInput.toDoubleOrNull() ?: 500000000.0
                )
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Apply Filters", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

// AI Matcher Dialog box with Gemini helper
@Composable
fun AIPromptDialog(
    viewModel: RealEstateViewModel,
    onDismiss: () -> Unit,
    onNavigateToDetail: (Long) -> Unit
) {
    var userPrompt by remember { mutableStateOf("") }
    val aiResponse by viewModel.aiRecommendationState.collectAsState()
    val isLoading by viewModel.aiLoading.collectAsState()

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = BrandTertiary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI Smart Match Advisor",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Tell our Gemini-powered assistant custom details about your home search, and get matching properties recommended instantly!",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                OutlinedTextField(
                    value = userPrompt,
                    onValueChange = { userPrompt = it },
                    placeholder = { Text("e.g., I want a 3 bedroom duplex in Lekki under 100M with a fenced pool") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp),
                    maxLines = 3,
                    shape = RoundedCornerShape(10.dp)
                )

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BrandPrimary)
                    }
                } else if (aiResponse != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(0.3f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .padding(12.dp)
                        ) {
                            item {
                                Text(
                                    text = aiResponse!!,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (userPrompt.isNotEmpty()) {
                        viewModel.getAIPromptRecommendations(userPrompt)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text("Seek Match")
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text("Close", color = Color.Gray)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}
