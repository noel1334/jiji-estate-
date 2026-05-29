package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandSecondary
import com.example.ui.theme.BrandTertiary
import com.example.ui.viewmodel.RealEstateViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: RealEstateViewModel,
    onLogout: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()

    // Topup Dialog state
    var showTopupDialog by remember { mutableStateOf(false) }
    var topupAmountInput by remember { mutableStateOf("15000") }

    // Subscription Dialog state
    var showSubscriptionDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Jiji Profile", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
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
            // Section 1: User Profile summary Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(BrandPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null, tint = BrandPrimary, modifier = Modifier.size(36.dp))
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = currentUser?.name ?: "Guest User",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentUser?.email ?: "guest@jiji.com",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = currentUser?.phone ?: "+234 812 345 6789",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // User Persona Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(BrandPrimary)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = (currentUser?.role ?: "Buyer").uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Wallet & Financial top-ups (Simulating Paystack / Flutterwave)
            Card(
                colors = CardDefaults.cardColors(containerColor = BrandPrimary.copy(0.04f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BrandPrimary.copy(0.2f), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Ad Credits Wallet", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                text = "₦" + NumberFormat.getNumberInstance(Locale.US).format((currentUser?.walletBalance ?: 0.0).toLong()),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                        }

                        Button(
                            onClick = { showTopupDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Top Up", fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Divider(color = BrandPrimary.copy(alpha = 0.15f))

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Payment, "Paystack secure", tint = BrandSecondary, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Secured listing credit payments powered by Paystack and Flutterwave.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Subscription plans card chooser info
            if (currentUser?.role == "Agent" || currentUser?.role == "Admin") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text("Subscription Tier", fontSize = 13.sp, color = Color.Gray)
                                Text(
                                    text = currentUser?.subscriptionPlan ?: "Free Agent",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandSecondary
                                )
                            }

                            Button(
                                onClick = { showSubscriptionDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandSecondary),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("Change Plan", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Standard agents take up to 24 hours to review listings. Premium agents gain instant approved badges.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Section 2: Jiji support details
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileMenuRowItem(
                        icon = Icons.Default.Info,
                        title = "About Jiji Estate Platform"
                    )
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRowItem(
                        icon = Icons.Default.ContactSupport,
                        title = "Contact Support Representative"
                    )
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileMenuRowItem(
                        icon = Icons.Default.Security,
                        title = "Privacy & Escrow Guarantees"
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Logout action fields button
            Button(
                onClick = {
                    viewModel.logout()
                    onLogout()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ExitToApp, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Log Out of Session", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        // Simulating Paystack / Flutterwave Gateway Payment Integration Dialogue
        if (showTopupDialog) {
            AlertDialog(
                onDismissRequest = { showTopupDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CreditCard, "Card", tint = BrandSecondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Funds (Paystack Secure)")
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Complete secure debit card mock authentication under sandbox environments.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        OutlinedTextField(
                            value = topupAmountInput,
                            onValueChange = { topupAmountInput = it },
                            label = { Text("Top Up Amount (₦)") },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        onClick = {
                            val amt = topupAmountInput.toDoubleOrNull() ?: 5000.0
                            viewModel.fundWallet(amt)
                            showTopupDialog = false
                        }
                    ) {
                        Text("Simulate Paystack Deposit")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showTopupDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                },
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Subscription Plans Choose Dialogue Box
        if (showSubscriptionDialog) {
            AlertDialog(
                onDismissRequest = { showSubscriptionDialog = false },
                title = { Text("Select Agent Package Tier") },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SubscriptionItemRow(
                            planName = "Standard Agent Tier",
                            costStr = "₦10,000 / month",
                            perks = "• Up to 15 concurrent listings\n• Standard matching alerts",
                            onClick = {
                                viewModel.upgradeSubscription("Standard Agent Tier", 10000.0, {
                                    showSubscriptionDialog = false
                                }, {})
                            }
                        )

                        SubscriptionItemRow(
                            planName = "Premium Broker Tier",
                            costStr = "₦25,000 / month",
                            perks = "• Unlimited verified listings\n• Auto-Featured promotional priority\n• Direct chatbot leads inside detail screens",
                            onClick = {
                                viewModel.upgradeSubscription("Premium Broker Tier", 25000.0, {
                                    showSubscriptionDialog = false
                                }, {})
                            }
                        )
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = { showSubscriptionDialog = false }) {
                        Text("Close", color = Color.Gray)
                    }
                },
                shape = RoundedCornerShape(14.dp)
            )
        }
    }
}

// Subscription layout row helper Composable
@Composable
fun SubscriptionItemRow(
    planName: String,
    costStr: String,
    perks: String,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(0.3f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f), RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = planName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = BrandSecondary)
            Text(text = costStr, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandPrimary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = perks, fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(BrandPrimary)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Select & Subscribe Now", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Menu items
@Composable
fun ProfileMenuRowItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = BrandPrimary, modifier = Modifier.size(20.dp))
            Text(text = title, fontSize = 14.sp)
        }

        Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
    }
}
