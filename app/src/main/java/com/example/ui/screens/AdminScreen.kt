package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
fun AdminScreen(
    viewModel: RealEstateViewModel
) {
    val allProperties by viewModel.allProperties.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()

    // Analytical metrics calculations
    val totalActive = allProperties.filter { it.isApproved }.size
    val pendingList = allProperties.filter { !it.isApproved }
    val totalUsersCount = allUsers.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Insights & Approvals", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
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
            // Section 1: Dynamic Metrics Row grid
            Text("Product Metrics Summary", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminMetricCard(
                    title = "Active",
                    value = "$totalActive Listed",
                    icon = Icons.Default.Campaign,
                    containerColor = BrandPrimary.copy(alpha = 0.1f),
                    contentColor = BrandPrimary,
                    modifier = Modifier.weight(1f)
                )

                AdminMetricCard(
                    title = "Pending",
                    value = "${pendingList.size} Reviews",
                    icon = Icons.Default.HourglassEmpty,
                    containerColor = BrandTertiary.copy(alpha = 0.1f),
                    contentColor = BrandTertiary,
                    modifier = Modifier.weight(1f)
                )

                AdminMetricCard(
                    title = "Users",
                    value = "$totalUsersCount Registered",
                    icon = Icons.Default.Group,
                    containerColor = BrandSecondary.copy(alpha = 0.1f),
                    contentColor = BrandSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            // Platform Revenue Metrics Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Total Platform Volume", fontSize = 12.sp, color = Color.Gray)
                    Text(text = "₦24,500,000", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Estimated verification charges, agent subscriptions and featured listing payments combined.", fontSize = 11.sp, color = Color.Gray)
                }
            }

            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

            // Graph representation via custom drawBox
            Text("User Growth Trajectory", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // draw basic graph curve
                            val w = size.width
                            val h = size.height
                            val path = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, h)
                                cubicTo(w * 0.25f, h * 0.8f, w * 0.5f, h * 0.4f, w, h * 0.1f)
                            }
                            drawPath(
                                path = path,
                                color = BrandPrimary,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 8f)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Jan", fontSize = 10.sp, color = Color.Gray)
                        Text("Feb", fontSize = 10.sp, color = Color.Gray)
                        Text("Mar", fontSize = 10.sp, color = Color.Gray)
                        Text("Apr", fontSize = 10.sp, color = Color.Gray)
                        Text("May", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }

            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f))

            // Section 2: Approvals Feed level items list
            Text("Review Pending Listings (${pendingList.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)

            if (pendingList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Verified, "Verified", tint = BrandPrimary, modifier = Modifier.size(54.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Listing backlog clean!", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("All user properties have been reviewed & verified.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            } else {
                // Renders pending lists
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pendingList.forEach { pendingProperty ->
                        AdminApprovalItemCard(
                            property = pendingProperty,
                            onApprove = { viewModel.approveListing(pendingProperty.id) },
                            onReject = { viewModel.rejectListing(pendingProperty.id) }
                        )
                    }
                }
            }
        }
    }
}

// Stats cards
@Composable
fun AdminMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = title, fontSize = 11.sp, color = Color.Gray)
            Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = contentColor)
        }
    }
}

// Single approval dashboard card
@Composable
fun AdminApprovalItemCard(
    property: Property,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₦" + NumberFormat.getNumberInstance(Locale.US).format(property.price),
                    color = BrandPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(BrandTertiary.copy(0.12f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(text = property.type, color = BrandTertiary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = property.title,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Text(
                text = "Submitted by ${property.agentName} | 📍 ${property.location}",
                color = Color.Gray,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = property.description,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons Row inside Admin Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                    border = BorderStroke(1.dp, Color.Red),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Cancel, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reject", fontSize = 12.sp)
                }

                Button(
                    onClick = onApprove,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Approve & Publish", fontSize = 12.sp)
                }
            }
        }
    }
}
