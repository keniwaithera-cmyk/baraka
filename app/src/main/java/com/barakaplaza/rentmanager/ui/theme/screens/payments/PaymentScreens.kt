package com.barakaplaza.rentmanager.ui.theme.screens.payments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.barakaplaza.rentmanager.data.TenantViewModel
import com.barakaplaza.rentmanager.models.PaymentModel
import com.barakaplaza.rentmanager.models.TenantModel
import com.barakaplaza.rentmanager.util.MpesaHelper
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(navController: NavController) {
    val context = LocalContext.current
    val vm: TenantViewModel = viewModel()

    val tenants = remember { vm.getAllTenants(context) }
    var selectedTenant by remember { mutableStateOf<TenantModel?>(null) }
    var tenantExpanded by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("") }
    var mpesaCode by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf(PaymentModel.METHOD_MPESA) }
    var showMpesaPrompt by remember { mutableStateOf(false) }
    var paymentSaved by remember { mutableStateOf(false) }

    val methods = listOf(PaymentModel.METHOD_MPESA, PaymentModel.METHOD_CASH, PaymentModel.METHOD_PAYBILL)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Payment", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF388E3C)),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── M-PESA info card ─────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1B5E20)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PhoneAndroid, null, tint = Color(0xFF69F0AE), modifier = Modifier.size(36.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("M-PESA Paybill", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Paybill: ${MpesaHelper.PAYBILL_NUMBER}", color = Color.White.copy(0.85f), fontSize = 13.sp)
                        Text("Account: ${MpesaHelper.ACCOUNT_NUMBER}", color = Color.White.copy(0.85f), fontSize = 13.sp)
                    }
                }
            }

            // ── Tenant selector ──────────────────────────────────────────────
            ExposedDropdownMenuBox(expanded = tenantExpanded, onExpandedChange = { tenantExpanded = it }) {
                OutlinedTextField(
                    value = selectedTenant?.let { "${it.name} — House ${it.houseNumber}" } ?: "",
                    onValueChange = {}, readOnly = true,
                    label = { Text("Select Tenant") },
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = tenantExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = tenantExpanded, onDismissRequest = { tenantExpanded = false }) {
                    tenants.forEach { t ->
                        DropdownMenuItem(
                            text = { Text("${t.name} — House ${t.houseNumber}") },
                            onClick = { selectedTenant = t; tenantExpanded = false; amount = "" }
                        )
                    }
                }
            }

            // Show house rent as hint
            selectedTenant?.houseNumber?.let { hn ->
                val house = vm.getAllHouses(context).firstOrNull { it.houseNumber == hn }
                house?.let {
                    Text(
                        "Expected rent: ${it.getRentDisplay()}",
                        fontSize = 12.sp, color = Color(0xFF388E3C), fontWeight = FontWeight.SemiBold
                    )
                }
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Amount (KSh)") },
                leadingIcon = { Icon(Icons.Default.AttachMoney, null) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            // Method chips
            Text("Payment Method", fontWeight = FontWeight.SemiBold, modifier = Modifier.align(Alignment.Start))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                methods.forEach { method ->
                    FilterChip(selected = selectedMethod == method, onClick = { selectedMethod = method },
                        label = { Text(method) })
                }
            }

            // M-PESA prompt button
            if (selectedMethod == PaymentModel.METHOD_MPESA) {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
                    onClick = {
                        val amt = amount.toDoubleOrNull()
                        if (amt != null && amt > 0) {
                            MpesaHelper.promptMpesaPayment(context, amt, selectedTenant?.name ?: "")
                            showMpesaPrompt = true
                        }
                    },
                    enabled = amount.isNotBlank() && selectedTenant != null
                ) {
                    Icon(Icons.Default.PhoneAndroid, null)
                    Spacer(Modifier.width(8.dp))
                    Text("📲 Open M-PESA Prompt")
                }

                OutlinedTextField(
                    value = mpesaCode,
                    onValueChange = { mpesaCode = it },
                    label = { Text("M-PESA Confirmation Code") },
                    leadingIcon = { Icon(Icons.Default.Receipt, null) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (optional)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(4.dp))

            // ── Save payment button ──────────────────────────────────────────
            Button(
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = selectedTenant != null && amount.isNotBlank(),
                onClick = {
                    val tenant = selectedTenant ?: return@Button
                    val amtValue = amount.toDoubleOrNull() ?: return@Button
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val monthFmt = SimpleDateFormat("MMMM", Locale.getDefault())
                    val yearFmt = SimpleDateFormat("yyyy", Locale.getDefault())
                    val now = Date()
                    val dateStr = sdf.format(now)

                    val saved = vm.addPayment(
                        PaymentModel(
                            tenantId = tenant.id,
                            tenantName = tenant.name,
                            houseNumber = tenant.houseNumber,
                            amount = amtValue,
                            paymentMethod = selectedMethod,
                            paymentDate = dateStr,
                            paymentMonth = monthFmt.format(now),
                            paymentYear = yearFmt.format(now),
                            mpesaCode = mpesaCode,
                            status = PaymentModel.STATUS_CONFIRMED,
                            notes = notes
                        ), context
                    )
                    if (saved) {
                        // Send SMS receipt to tenant
                        MpesaHelper.sendReceiptSms(context, tenant.phone, tenant.name, amtValue,
                            tenant.houseNumber, mpesaCode, dateStr)
                        // Send SMS to admin
                        val adminPhone = vm.getLandlordPhone(context)
                        MpesaHelper.sendAdminNotificationSms(context, adminPhone, tenant.name,
                            amtValue, tenant.houseNumber, mpesaCode)
                        paymentSaved = true
                        amount = ""; mpesaCode = ""; notes = ""
                        selectedTenant = null
                    }
                }
            ) {
                Icon(Icons.Default.Save, null)
                Spacer(Modifier.width(8.dp))
                Text("Save Payment & Send Receipt", fontSize = 15.sp)
            }

            if (paymentSaved) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, null, tint = Color(0xFF2E7D32))
                        Spacer(Modifier.width(8.dp))
                        Text("Payment saved! Receipt SMS sent to tenant and admin.", color = Color(0xFF2E7D32))
                    }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════
// Payment History Screen
// ════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistoryScreen(navController: NavController) {
    val context = LocalContext.current
    val vm: TenantViewModel = viewModel()
    val payments = remember { vm.getAllPayments(context) }

    val totalConfirmed = payments.filter { it.status == PaymentModel.STATUS_CONFIRMED }.sumOf { it.amount }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment History", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF388E3C)),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            // Summary card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Total Collected", color = Color.White, fontSize = 13.sp)
                        Text("KSh ${"%.0f".format(totalConfirmed)}", color = Color.White,
                            fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text("${payments.size} transactions recorded", color = Color.White.copy(0.8f), fontSize = 12.sp)
                    }
                }
            }

            if (payments.isEmpty()) {
                item { Text("No payment records yet.", color = Color.Gray, modifier = Modifier.padding(16.dp)) }
            }

            items(payments) { payment -> PaymentCard(payment) }
        }
    }
}

@Composable
fun PaymentCard(payment: PaymentModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Receipt, null, tint = Color(0xFF1976D2), modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(payment.tenantName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("House ${payment.houseNumber} • ${payment.paymentDate}", fontSize = 12.sp, color = Color.Gray)
                Text(payment.paymentMethod, fontSize = 12.sp, color = Color.Gray)
                if (payment.mpesaCode.isNotBlank())
                    Text("Code: ${payment.mpesaCode}", fontSize = 11.sp, color = Color.Gray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(payment.getAmountDisplay(), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF388E3C))
                val statusColor = when (payment.status) {
                    PaymentModel.STATUS_CONFIRMED -> Color(0xFF4CAF50)
                    PaymentModel.STATUS_PENDING   -> Color(0xFFF57C00)
                    else -> Color(0xFFD32F2F)
                }
                Card(colors = CardDefaults.cardColors(containerColor = statusColor), shape = RoundedCornerShape(6.dp)) {
                    Text(payment.status, color = Color.White, fontSize = 10.sp, modifier = Modifier.padding(4.dp, 2.dp))
                }
            }
        }
    }
}
