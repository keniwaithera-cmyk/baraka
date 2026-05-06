package com.barakaplaza.rentmanager.data

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.barakaplaza.rentmanager.models.*
import com.barakaplaza.rentmanager.navigation.ROUTE_VIEW_TENANTS
import java.text.SimpleDateFormat
import java.util.*

class TenantViewModel : ViewModel() {

    // ── Tenants ───────────────────────────────────────────────────────────────
    fun addTenant(tenant: TenantModel, navController: NavController, context: Context) {
        if (tenant.name.isBlank() || tenant.phone.isBlank() || tenant.idNumber.isBlank() || tenant.houseNumber.isBlank()) {
            Toast.makeText(context, "Please fill all required fields", Toast.LENGTH_LONG).show()
            return
        }
        val id = DatabaseHelper.getInstance(context).addTenant(tenant)
        if (id > 0) {
            Toast.makeText(context, "Tenant registered successfully", Toast.LENGTH_SHORT).show()
            navController.navigate(ROUTE_VIEW_TENANTS) { popUpTo(0) }
        } else {
            Toast.makeText(context, "Failed to register tenant", Toast.LENGTH_LONG).show()
        }
    }

    fun getAllTenants(context: Context): List<TenantModel> =
        DatabaseHelper.getInstance(context).getAllActiveTenants()

    fun getTenantById(context: Context, id: Int): TenantModel? =
        DatabaseHelper.getInstance(context).getTenantById(id)

    fun updateTenant(tenant: TenantModel, navController: NavController, context: Context) {
        if (DatabaseHelper.getInstance(context).updateTenant(tenant)) {
            Toast.makeText(context, "Tenant updated", Toast.LENGTH_SHORT).show()
            navController.navigate(ROUTE_VIEW_TENANTS) { popUpTo(0) }
        } else {
            Toast.makeText(context, "Update failed", Toast.LENGTH_LONG).show()
        }
    }

    fun deactivateTenant(tenantId: Int, houseNumber: String, context: Context): Boolean {
        val ok = DatabaseHelper.getInstance(context).deactivateTenant(tenantId, houseNumber)
        Toast.makeText(context, if (ok) "Tenant vacated" else "Failed", Toast.LENGTH_SHORT).show()
        return ok
    }

    fun deleteTenant(tenantId: Int, houseNumber: String, context: Context): Boolean {
        val ok = DatabaseHelper.getInstance(context).deleteTenant(tenantId, houseNumber)
        Toast.makeText(context, if (ok) "Tenant deleted permanently" else "Failed to delete", Toast.LENGTH_SHORT).show()
        return ok
    }

    // ── Houses ────────────────────────────────────────────────────────────────
    fun getAllHouses(context: Context): List<HouseModel> =
        DatabaseHelper.getInstance(context).getAllHouses()

    fun getAvailableHouses(context: Context): List<HouseModel> =
        DatabaseHelper.getInstance(context).getAvailableHouses()

    fun addHouse(house: HouseModel, context: Context) {
        val id = DatabaseHelper.getInstance(context).addHouse(house)
        Toast.makeText(context, if (id > 0) "House added" else "Failed", Toast.LENGTH_SHORT).show()
    }

    // ── Payments ──────────────────────────────────────────────────────────────
    fun addPayment(payment: PaymentModel, context: Context): Boolean {
        val id = DatabaseHelper.getInstance(context).addPayment(payment)
        return if (id > 0) {
            Toast.makeText(context, "Payment recorded", Toast.LENGTH_SHORT).show()
            true
        } else {
            Toast.makeText(context, "Failed to record payment", Toast.LENGTH_LONG).show()
            false
        }
    }

    fun getAllPayments(context: Context): List<PaymentModel> =
        DatabaseHelper.getInstance(context).getAllPayments()

    fun getPaymentsByTenant(context: Context, tenantId: Int): List<PaymentModel> =
        DatabaseHelper.getInstance(context).getPaymentsByTenant(tenantId)

    // ── Dashboard ─────────────────────────────────────────────────────────────
    fun getDashboardStats(context: Context): Triple<Int, Int, Double> {
        val db = DatabaseHelper.getInstance(context)
        val month = SimpleDateFormat("MMMM", Locale.getDefault()).format(Date())
        val year  = SimpleDateFormat("yyyy",  Locale.getDefault()).format(Date())
        return Triple(db.getTotalActiveTenants(), db.getVacantHousesCount(),
            db.getTotalCollectedThisMonth(month, year))
    }

    fun getLandlordName(context: Context): String =
        DatabaseHelper.getInstance(context).getLandlordName()

    fun getLandlordPhone(context: Context): String =
        DatabaseHelper.getInstance(context).getLandlordPhone()

    // ── Suggestions & Promises ────────────────────────────────────────────────
    fun getUnreadCounts(context: Context): Pair<Int, Int> {
        val db = DatabaseHelper.getInstance(context)
        return Pair(db.getUnreadSuggestionsCount(), db.getUnreadPromisesCount())
    }
}
