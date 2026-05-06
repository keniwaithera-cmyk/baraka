package com.barakaplaza.rentmanager.data

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import com.barakaplaza.rentmanager.navigation.ROUTE_DASHBOARD
import com.barakaplaza.rentmanager.navigation.ROUTE_LOGIN

class AuthViewModel : ViewModel() {

    fun login(phone: String, password: String, navController: NavController, context: Context) {
        if (phone.isBlank() || password.isBlank()) {
            Toast.makeText(context, "Phone and Password are required", Toast.LENGTH_LONG).show()
            return
        }
        val db = DatabaseHelper.getInstance(context)
        if (db.validateLandlordLogin(phone, password)) {
            Toast.makeText(context, "Welcome, ${db.getLandlordName()}!", Toast.LENGTH_SHORT).show()
            navController.navigate(ROUTE_DASHBOARD) { popUpTo(0) }
        } else {
            Toast.makeText(context, "Invalid credentials. Try again.", Toast.LENGTH_LONG).show()
        }
    }

    fun logout(navController: NavController, context: Context) {
        Toast.makeText(context, "Logged out successfully", Toast.LENGTH_SHORT).show()
        navController.navigate(ROUTE_LOGIN) { popUpTo(0) }
    }
}
