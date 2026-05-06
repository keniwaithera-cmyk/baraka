package com.barakaplaza.rentmanager.ui.theme.screens.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.barakaplaza.rentmanager.data.AuthViewModel
import com.barakaplaza.rentmanager.data.TenantViewModel
import com.barakaplaza.rentmanager.navigation.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    var selectedItem by remember { mutableIntStateOf(0) }
    val authViewModel: AuthViewModel = viewModel()
    val tenantViewModel: TenantViewModel = viewModel()
    val context = LocalContext.current

    val (totalTenants, vacantHouses, monthlyCollection) = remember {
        tenantViewModel.getDashboardStats(context)
    }
    val landlordName = remember { tenantViewModel.getLandlordName(context) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Baraka Plaza", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF388E3C)),
                actions = {
                    Text(
                        text = "Logout",
                        fontSize = 16.sp,
                        color = Color.Red,
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clickable { authViewModel.logout(navController, context) }
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF1565C0)) {
                NavigationBarItem(
                    selected = selectedItem == 0,
                    onClick = { selectedItem = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = selectedItem == 1,
                    onClick = { selectedItem = 1; navController.navigate(ROUTE_ADD_TENANT) },
                    icon = { Icon(Icons.Default.PersonAdd, contentDescription = "Add Tenant") },
                    label = { Text("Add") }
                )
                NavigationBarItem(
                    selected = selectedItem == 2,
                    onClick = { selectedItem = 2; navController.navigate(ROUTE_VIEW_TENANTS) },
                    icon = { Icon(Icons.Default.People, contentDescription = "Tenants") },
                    label = { Text("Tenants") }
                )
                NavigationBarItem(
                    selected = selectedItem == 3,
                    onClick = { selectedItem = 3; navController.navigate(ROUTE_PAYMENTS) },
                    icon = { Icon(Icons.Default.Payment, contentDescription = "Payments") },
                    label = { Text("Pay") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Welcome, $landlordName",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            // Monthly Collection Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Monthly Collection", color = Color.White, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "KSh ${"%.0f".format(monthlyCollection)}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            // Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Active Tenants",
                    value = totalTenants.toString(),
                    color = Color(0xFF1976D2)
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Vacant Houses",
                    value = vacantHouses.toString(),
                    color = Color(0xFFE65100)
                )
            }

            // Quick Action Cards
            Text("Quick Actions", fontSize = 16.sp, fontWeight = FontWeight.Bold)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    modifier = Modifier.weight(1f),
                    label = "+ New Tenant",
                    color = Color(0xFF4CAF50),
                    onClick = { navController.navigate(ROUTE_ADD_TENANT) }
                )
                QuickActionCard(
                    modifier = Modifier.weight(1f),
                    label = "Manage Houses",
                    color = Color(0xFF00897B),
                    onClick = { navController.navigate(ROUTE_HOUSES) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    modifier = Modifier.weight(1f),
                    label = "Record Payment",
                    color = Color(0xFF1E88E5),
                    onClick = { navController.navigate(ROUTE_PAYMENTS) }
                )
                QuickActionCard(
                    modifier = Modifier.weight(1f),
                    label = "Payment History",
                    color = Color(0xFFF57C00),
                    onClick = { navController.navigate(ROUTE_PAYMENT_HISTORY) }
                )
            }

            // Collection trend graph
            val trendData = listOf(8000f, 14000f, 11000f, 20000f, 16000f, 23000f, 19000f)
            CollectionGraph(data = trendData)
        }
    }
}

@Composable
fun StatCard(modifier: Modifier = Modifier, label: String, value: String, color: Color) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = Color.White, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun QuickActionCard(modifier: Modifier = Modifier, label: String, color: Color, onClick: () -> Unit) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(label, fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun CollectionGraph(data: List<Float>) {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    Column(modifier = Modifier.fillMaxWidth()) {
        Text("Weekly Collection Trend", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val maxVal = data.maxOrNull() ?: 1f
                        val spaceX = width / (data.size - 1)
                        val strokePath = Path().apply {
                            for (i in data.indices) {
                                val x = i * spaceX
                                val y = height - (data[i] / maxVal * height)
                                if (i == 0) moveTo(x, y) else lineTo(x, y)
                            }
                        }
                        val fillPath = android.graphics.Path(strokePath.asAndroidPath()).asComposePath().apply {
                            lineTo(width, height); lineTo(0f, height); close()
                        }
                        drawPath(fillPath, Brush.verticalGradient(listOf(Color(0xFF4CAF50).copy(alpha = 0.3f), Color.Transparent)))
                        drawPath(strokePath, Color(0xFF2E7D32), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    days.forEach { Text(it, fontSize = 10.sp, color = Color.Gray) }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardPreview() {
    DashboardScreen(rememberNavController())
}
