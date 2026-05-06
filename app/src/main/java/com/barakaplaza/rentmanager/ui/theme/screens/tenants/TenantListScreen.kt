package com.barakaplaza.rentmanager.ui.theme.screens.tenants

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.barakaplaza.rentmanager.data.TenantViewModel
import com.barakaplaza.rentmanager.models.TenantModel
import com.barakaplaza.rentmanager.navigation.ROUTE_TENANT_PORTAL
import com.barakaplaza.rentmanager.navigation.ROUTE_UPDATE_TENANT

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantListScreen(navController: NavController) {
    val context = LocalContext.current
    val vm: TenantViewModel = viewModel()
    var tenants by remember { mutableStateOf(vm.getAllTenants(context)) }
    var showVacateDialog by remember { mutableStateOf<TenantModel?>(null) }
    var showDeleteDialog by remember { mutableStateOf<TenantModel?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tenants (${tenants.size})", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF388E3C)),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                }
            )
        }
    ) { padding ->
        if (tenants.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No active tenants", fontSize = 16.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(tenants) { tenant ->
                    TenantCard(
                        tenant = tenant,
                        onEdit    = { navController.navigate("$ROUTE_UPDATE_TENANT/${tenant.id}") },
                        onVacate  = { showVacateDialog = tenant },
                        onDelete  = { showDeleteDialog = tenant },
                        onPortal  = { navController.navigate("$ROUTE_TENANT_PORTAL/${tenant.id}") }
                    )
                }
            }
        }
    }

    // Vacate dialog
    showVacateDialog?.let { tenant ->
        AlertDialog(
            onDismissRequest = { showVacateDialog = null },
            title = { Text("Vacate Tenant") },
            text  = { Text("Mark ${tenant.name} as vacated from house ${tenant.houseNumber}? Record kept for history.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deactivateTenant(tenant.id, tenant.houseNumber, context)
                    tenants = vm.getAllTenants(context)
                    showVacateDialog = null
                }) { Text("Vacate", color = Color(0xFFF57C00)) }
            },
            dismissButton = { TextButton(onClick = { showVacateDialog = null }) { Text("Cancel") } }
        )
    }

    // Delete dialog
    showDeleteDialog?.let { tenant ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Delete Tenant") },
            text  = { Text("⚠️ Permanently delete ${tenant.name} and ALL their records? This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteTenant(tenant.id, tenant.houseNumber, context)
                    tenants = vm.getAllTenants(context)
                    showDeleteDialog = null
                }) { Text("Delete Permanently", color = Color.Red) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun TenantCard(
    tenant: TenantModel,
    onEdit: () -> Unit,
    onVacate: () -> Unit,
    onDelete: () -> Unit,
    onPortal: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Person, null, tint = Color(0xFF388E3C))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(tenant.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("House ${tenant.houseNumber}", fontSize = 13.sp, color = Color.Gray)
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = if (tenant.isActive) Color(0xFF4CAF50) else Color.Gray),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        if (tenant.isActive) "Active" else "Vacated",
                        color = Color.White, fontSize = 11.sp,
                        modifier = Modifier.padding(4.dp, 2.dp)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))

            Row { Icon(Icons.Default.Phone, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp)); Text(tenant.phone, fontSize = 13.sp) }
            Spacer(Modifier.height(2.dp))
            Row { Icon(Icons.Default.CalendarToday, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp)); Text("Since ${tenant.moveInDate}", fontSize = 13.sp, color = Color.Gray) }

            Spacer(Modifier.height(10.dp))

            // Row 1: Edit + Vacate
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp)); Text("Edit")
                }
                Button(
                    onClick = onVacate, modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF57C00))
                ) {
                    Icon(Icons.Default.ExitToApp, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp)); Text("Vacate")
                }
            }

            Spacer(Modifier.height(6.dp))

            // Row 2: Delete + Tenant Portal
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onDelete, modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp)); Text("Delete")
                }
                OutlinedButton(onClick = onPortal, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.OpenInNew, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp)); Text("Portal")
                }
            }
        }
    }
}
