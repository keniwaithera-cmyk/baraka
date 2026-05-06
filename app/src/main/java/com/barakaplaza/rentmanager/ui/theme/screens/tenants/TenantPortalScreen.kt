package com.barakaplaza.rentmanager.ui.theme.screens.tenants

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.barakaplaza.rentmanager.data.DatabaseHelper
import com.barakaplaza.rentmanager.data.TenantViewModel
import com.barakaplaza.rentmanager.models.PaymentPromiseModel
import com.barakaplaza.rentmanager.models.SuggestionModel
import com.barakaplaza.rentmanager.models.TenantModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantPortalScreen(navController: NavController, tenantId: Int) {
    val context = LocalContext.current
    val vm: TenantViewModel = viewModel()
    val tenant = remember { vm.getTenantById(context, tenantId) }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Home", "Suggestion", "Pay Promise", "My Payments")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tenant Portal", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF1565C0)),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF1565C0)) {
                tabs.forEachIndexed { i, label ->
                    NavigationBarItem(
                        selected = selectedTab == i,
                        onClick = { selectedTab = i },
                        icon = {
                            Icon(
                                when (i) {
                                    0 -> Icons.Default.Home
                                    1 -> Icons.Default.Feedback
                                    2 -> Icons.Default.CalendarToday
                                    else -> Icons.Default.History
                                },
                                contentDescription = label
                            )
                        },
                        label = { Text(label, fontSize = 10.sp) }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> TenantHomeTab(tenant)
                1 -> SuggestionTab(tenant, context, vm)
                2 -> PaymentPromiseTab(tenant, context, vm)
                3 -> TenantPaymentHistoryTab(tenant, context, vm)
            }
        }
    }
}

@Composable
private fun TenantHomeTab(tenant: TenantModel?) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(64.dp))
                Spacer(Modifier.height(8.dp))
                Text(tenant?.name ?: "Tenant", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("House ${tenant?.houseNumber ?: "-"}", color = Color.White.copy(0.8f))
            }
        }

        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow("Phone",     tenant?.phone ?: "-")
                InfoRow("Email",     tenant?.email ?: "-")
                InfoRow("ID Number", tenant?.idNumber ?: "-")
                InfoRow("Move-in",   tenant?.moveInDate ?: "-")
                InfoRow("Emergency", tenant?.emergencyContact ?: "-")
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 13.sp)
        Text(value, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
}

@Composable
private fun SuggestionTab(tenant: TenantModel?, context: android.content.Context, vm: TenantViewModel) {
    var suggestion by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("House Welfare Suggestion", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Feedback, null, tint = Color(0xFF1565C0), modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send a suggestion to your landlord", fontWeight = FontWeight.SemiBold, color = Color(0xFF1565C0))
                }
                Spacer(Modifier.height(6.dp))
                Text("You can report maintenance issues, request improvements, or share any concern about the house or the building.",
                    fontSize = 13.sp, color = Color.Gray)
            }
        }

        OutlinedTextField(
            value = suggestion,
            onValueChange = { suggestion = it; sent = false },
            label = { Text("Your suggestion or complaint...") },
            modifier = Modifier.fillMaxWidth().height(160.dp),
            maxLines = 8
        )

        Button(
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = suggestion.isNotBlank() && tenant != null,
            onClick = {
                val db = DatabaseHelper.getInstance(context)
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                db.addSuggestion(
                    SuggestionModel(
                        tenantId = tenant!!.id,
                        tenantName = tenant.name,
                        houseNumber = tenant.houseNumber,
                        suggestion = suggestion,
                        dateSubmitted = today
                    )
                )
                sent = true
                suggestion = ""
            }
        ) {
            Icon(Icons.Default.Send, null)
            Spacer(Modifier.width(8.dp))
            Text("Send Suggestion to Landlord")
        }

        if (sent) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32))
                    Spacer(Modifier.width(8.dp))
                    Text("Suggestion sent to landlord successfully!", color = Color(0xFF2E7D32))
                }
            }
        }
    }
}

@Composable
private fun PaymentPromiseTab(tenant: TenantModel?, context: android.content.Context, vm: TenantViewModel) {
    var promisedAmount by remember { mutableStateOf("") }
    var promisedDate by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Payment Promise", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, null, tint = Color(0xFFE65100), modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Let your landlord know when you'll pay", fontWeight = FontWeight.SemiBold, color = Color(0xFFE65100))
                }
                Spacer(Modifier.height(6.dp))
                Text("If you're unable to pay on time, send a promise with the date and amount you plan to pay.",
                    fontSize = 13.sp, color = Color.Gray)
            }
        }

        OutlinedTextField(
            value = promisedAmount,
            onValueChange = { promisedAmount = it; sent = false },
            label = { Text("Amount I will pay (KSh)") },
            leadingIcon = { Icon(Icons.Default.AttachMoney, null) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = promisedDate,
            onValueChange = { promisedDate = it; sent = false },
            label = { Text("I will pay by (date, e.g. 2025-06-15)") },
            leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )

        OutlinedTextField(
            value = message,
            onValueChange = { message = it; sent = false },
            label = { Text("Additional message to landlord (optional)") },
            modifier = Modifier.fillMaxWidth().height(120.dp),
            maxLines = 5
        )

        Button(
            modifier = Modifier.fillMaxWidth().height(52.dp),
            enabled = promisedAmount.isNotBlank() && promisedDate.isNotBlank() && tenant != null,
            onClick = {
                val db = DatabaseHelper.getInstance(context)
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                db.addPaymentPromise(
                    PaymentPromiseModel(
                        tenantId = tenant!!.id,
                        tenantName = tenant.name,
                        houseNumber = tenant.houseNumber,
                        promisedAmount = promisedAmount.toDoubleOrNull() ?: 0.0,
                        promisedDate = promisedDate,
                        message = message,
                        dateSubmitted = today
                    )
                )
                sent = true
                promisedAmount = ""; promisedDate = ""; message = ""
            }
        ) {
            Icon(Icons.Default.Send, null)
            Spacer(Modifier.width(8.dp))
            Text("Send Payment Promise")
        }

        if (sent) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32))
                    Spacer(Modifier.width(8.dp))
                    Text("Payment promise sent to landlord!", color = Color(0xFF2E7D32))
                }
            }
        }
    }
}

@Composable
private fun TenantPaymentHistoryTab(tenant: TenantModel?, context: android.content.Context, vm: TenantViewModel) {
    val payments = remember(tenant) { tenant?.let { vm.getPaymentsByTenant(context, it.id) } ?: emptyList() }
    val total = payments.filter { it.status == "CONFIRMED" }.sumOf { it.amount }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("My Payment History", fontWeight = FontWeight.Bold, fontSize = 20.sp)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1565C0)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Total Paid", color = Color.White, fontSize = 13.sp)
                Text("KSh ${"%.0f".format(total)}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("${payments.size} payments", color = Color.White.copy(0.8f), fontSize = 12.sp)
            }
        }

        if (payments.isEmpty()) {
            Text("No payment records yet.", color = Color.Gray)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                payments.forEach { p ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Receipt, null, tint = Color(0xFF1976D2))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.paymentDate, fontWeight = FontWeight.Medium)
                                Text("${p.paymentMethod}${if (p.mpesaCode.isNotBlank()) " • ${p.mpesaCode}" else ""}",
                                    fontSize = 12.sp, color = Color.Gray)
                            }
                            Text(p.getAmountDisplay(), fontWeight = FontWeight.Bold, color = Color(0xFF388E3C))
                        }
                    }
                }
            }
        }
    }
}
