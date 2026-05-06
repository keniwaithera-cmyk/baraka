package com.barakaplaza.rentmanager.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.barakaplaza.rentmanager.models.*

class DatabaseHelper private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "BarakaPlaza.db"
        private const val DATABASE_VERSION = 3   // bumped for new tables + columns

        // Tables
        const val TABLE_TENANTS      = "tenants"
        const val TABLE_HOUSES       = "houses"
        const val TABLE_PAYMENTS     = "payments"
        const val TABLE_LANDLORD     = "landlord"
        const val TABLE_SUGGESTIONS  = "suggestions"
        const val TABLE_PROMISES     = "payment_promises"

        // Tenant columns
        const val COL_TENANT_ID               = "id"
        const val COL_TENANT_NAME             = "name"
        const val COL_TENANT_PHONE            = "phone"
        const val COL_TENANT_EMAIL            = "email"
        const val COL_TENANT_ID_NUMBER        = "id_number"
        const val COL_TENANT_HOUSE_NUMBER     = "house_number"
        const val COL_TENANT_MOVE_IN_DATE     = "move_in_date"
        const val COL_TENANT_EMERGENCY_CONTACT= "emergency_contact"
        const val COL_TENANT_ACTIVE           = "is_active"
        const val COL_TENANT_BALANCE          = "balance"

        // House columns
        const val COL_HOUSE_ID          = "id"
        const val COL_HOUSE_NUMBER      = "house_number"
        const val COL_HOUSE_FLOOR       = "floor"
        const val COL_HOUSE_TYPE        = "type"
        const val COL_HOUSE_RENT        = "monthly_rent"
        const val COL_HOUSE_OCCUPIED    = "is_occupied"
        const val COL_HOUSE_DESCRIPTION = "description"
        const val COL_HOUSE_IMAGE_URL   = "image_url"

        // Payment columns
        const val COL_PAY_ID           = "id"
        const val COL_PAY_TENANT_ID    = "tenant_id"
        const val COL_PAY_TENANT_NAME  = "tenant_name"
        const val COL_PAY_HOUSE_NUMBER = "house_number"
        const val COL_PAY_AMOUNT       = "amount"
        const val COL_PAY_METHOD       = "payment_method"
        const val COL_PAY_DATE         = "payment_date"
        const val COL_PAY_MONTH        = "payment_month"
        const val COL_PAY_YEAR         = "payment_year"
        const val COL_PAY_REFERENCE    = "reference_number"
        const val COL_PAY_MPESA_CODE   = "mpesa_code"
        const val COL_PAY_STATUS       = "status"
        const val COL_PAY_RECEIPT_PATH = "receipt_path"
        const val COL_PAY_NOTES        = "notes"

        // Landlord columns
        const val COL_LANDLORD_ID       = "id"
        const val COL_LANDLORD_NAME     = "name"
        const val COL_LANDLORD_PHONE    = "phone"
        const val COL_LANDLORD_EMAIL    = "email"
        const val COL_LANDLORD_PASSWORD = "password"
        const val COL_LANDLORD_PAYBILL  = "paybill_number"
        const val COL_LANDLORD_ACCOUNT  = "account_number"
        const val COL_LANDLORD_MPESA    = "mpesa_number"

        // Suggestion columns
        const val COL_SUG_ID           = "id"
        const val COL_SUG_TENANT_ID    = "tenant_id"
        const val COL_SUG_TENANT_NAME  = "tenant_name"
        const val COL_SUG_HOUSE_NUMBER = "house_number"
        const val COL_SUG_TEXT         = "suggestion"
        const val COL_SUG_DATE         = "date_submitted"
        const val COL_SUG_READ         = "is_read"

        // Promise columns
        const val COL_PRO_ID           = "id"
        const val COL_PRO_TENANT_ID    = "tenant_id"
        const val COL_PRO_TENANT_NAME  = "tenant_name"
        const val COL_PRO_HOUSE_NUMBER = "house_number"
        const val COL_PRO_AMOUNT       = "promised_amount"
        const val COL_PRO_DATE         = "promised_date"
        const val COL_PRO_MESSAGE      = "message"
        const val COL_PRO_SUBMITTED    = "date_submitted"
        const val COL_PRO_READ         = "is_read"

        @Volatile private var instance: DatabaseHelper? = null
        fun getInstance(context: Context): DatabaseHelper =
            instance ?: synchronized(this) { instance ?: DatabaseHelper(context).also { instance = it } }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE $TABLE_TENANTS (
            $COL_TENANT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_TENANT_NAME TEXT NOT NULL, $COL_TENANT_PHONE TEXT NOT NULL,
            $COL_TENANT_EMAIL TEXT, $COL_TENANT_ID_NUMBER TEXT NOT NULL,
            $COL_TENANT_HOUSE_NUMBER TEXT NOT NULL, $COL_TENANT_MOVE_IN_DATE TEXT NOT NULL,
            $COL_TENANT_EMERGENCY_CONTACT TEXT, $COL_TENANT_ACTIVE INTEGER DEFAULT 1,
            $COL_TENANT_BALANCE REAL DEFAULT 0)""")

        db.execSQL("""CREATE TABLE $TABLE_HOUSES (
            $COL_HOUSE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_HOUSE_NUMBER TEXT NOT NULL UNIQUE, $COL_HOUSE_FLOOR TEXT,
            $COL_HOUSE_TYPE TEXT, $COL_HOUSE_RENT REAL NOT NULL,
            $COL_HOUSE_OCCUPIED INTEGER DEFAULT 0, $COL_HOUSE_DESCRIPTION TEXT,
            $COL_HOUSE_IMAGE_URL TEXT DEFAULT '')""")

        db.execSQL("""CREATE TABLE $TABLE_PAYMENTS (
            $COL_PAY_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_PAY_TENANT_ID INTEGER, $COL_PAY_TENANT_NAME TEXT,
            $COL_PAY_HOUSE_NUMBER TEXT, $COL_PAY_AMOUNT REAL NOT NULL,
            $COL_PAY_METHOD TEXT NOT NULL, $COL_PAY_DATE TEXT NOT NULL,
            $COL_PAY_MONTH TEXT, $COL_PAY_YEAR TEXT, $COL_PAY_REFERENCE TEXT,
            $COL_PAY_MPESA_CODE TEXT, $COL_PAY_STATUS TEXT DEFAULT 'CONFIRMED',
            $COL_PAY_RECEIPT_PATH TEXT, $COL_PAY_NOTES TEXT)""")

        db.execSQL("""CREATE TABLE $TABLE_LANDLORD (
            $COL_LANDLORD_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_LANDLORD_NAME TEXT NOT NULL, $COL_LANDLORD_PHONE TEXT NOT NULL,
            $COL_LANDLORD_EMAIL TEXT, $COL_LANDLORD_PASSWORD TEXT NOT NULL,
            $COL_LANDLORD_PAYBILL TEXT, $COL_LANDLORD_ACCOUNT TEXT,
            $COL_LANDLORD_MPESA TEXT)""")

        db.execSQL("""CREATE TABLE $TABLE_SUGGESTIONS (
            $COL_SUG_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_SUG_TENANT_ID INTEGER, $COL_SUG_TENANT_NAME TEXT,
            $COL_SUG_HOUSE_NUMBER TEXT, $COL_SUG_TEXT TEXT NOT NULL,
            $COL_SUG_DATE TEXT, $COL_SUG_READ INTEGER DEFAULT 0)""")

        db.execSQL("""CREATE TABLE $TABLE_PROMISES (
            $COL_PRO_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COL_PRO_TENANT_ID INTEGER, $COL_PRO_TENANT_NAME TEXT,
            $COL_PRO_HOUSE_NUMBER TEXT, $COL_PRO_AMOUNT REAL DEFAULT 0,
            $COL_PRO_DATE TEXT, $COL_PRO_MESSAGE TEXT,
            $COL_PRO_SUBMITTED TEXT, $COL_PRO_READ INTEGER DEFAULT 0)""")

        insertDefaultLandlord(db)
        insertDefaultHouses(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        listOf(TABLE_TENANTS, TABLE_HOUSES, TABLE_PAYMENTS, TABLE_LANDLORD, TABLE_SUGGESTIONS, TABLE_PROMISES)
            .forEach { db.execSQL("DROP TABLE IF EXISTS $it") }
        onCreate(db)
    }

    private fun insertDefaultLandlord(db: SQLiteDatabase) {
        db.insert(TABLE_LANDLORD, null, ContentValues().apply {
            put(COL_LANDLORD_NAME, "Baraka Plaza Manager")
            put(COL_LANDLORD_PHONE, "0726352338")
            put(COL_LANDLORD_EMAIL, "manager@barakaplaza.co.ke")
            put(COL_LANDLORD_PASSWORD, "admin1234")
            put(COL_LANDLORD_PAYBILL, "247247")
            put(COL_LANDLORD_ACCOUNT, "BARAKA")
            put(COL_LANDLORD_MPESA, "0726352338")
        })
    }

    private fun insertDefaultHouses(db: SQLiteDatabase) {
        listOf(
            arrayOf("A1","Ground Floor","Bedsitter","5000"),
            arrayOf("A2","Ground Floor","Bedsitter","5000"),
            arrayOf("A3","Ground Floor","1 Bedroom","8000"),
            arrayOf("B1","1st Floor","1 Bedroom","8000"),
            arrayOf("B2","1st Floor","2 Bedroom","12000"),
            arrayOf("B3","1st Floor","2 Bedroom","12000"),
            arrayOf("C1","2nd Floor","2 Bedroom","13000"),
            arrayOf("C2","2nd Floor","3 Bedroom","18000"),
            arrayOf("C3","2nd Floor","3 Bedroom","18000"),
            arrayOf("D1","3rd Floor","Penthouse","25000"),
        ).forEach { h ->
            db.insert(TABLE_HOUSES, null, ContentValues().apply {
                put(COL_HOUSE_NUMBER, h[0]); put(COL_HOUSE_FLOOR, h[1])
                put(COL_HOUSE_TYPE, h[2]); put(COL_HOUSE_RENT, h[3].toDouble())
                put(COL_HOUSE_OCCUPIED, 0); put(COL_HOUSE_IMAGE_URL, "")
            })
        }
    }

    // ==================== LANDLORD ====================
    fun validateLandlordLogin(phone: String, password: String): Boolean {
        val c = readableDatabase.query(TABLE_LANDLORD, null,
            "$COL_LANDLORD_PHONE=? AND $COL_LANDLORD_PASSWORD=?", arrayOf(phone, password), null, null, null)
        return c.use { it.count > 0 }
    }
    fun getLandlordName(): String {
        val c = readableDatabase.query(TABLE_LANDLORD, arrayOf(COL_LANDLORD_NAME), null, null, null, null, null)
        return c.use { if (it.moveToFirst()) it.getString(0) else "Manager" }
    }
    fun getLandlordPhone(): String {
        val c = readableDatabase.query(TABLE_LANDLORD, arrayOf(COL_LANDLORD_MPESA), null, null, null, null, null)
        return c.use { if (it.moveToFirst()) it.getString(0) else "" }
    }
    fun getLandlordPaybill(): String {
        val c = readableDatabase.query(TABLE_LANDLORD, arrayOf(COL_LANDLORD_PAYBILL, COL_LANDLORD_ACCOUNT), null, null, null, null, null)
        return c.use { if (it.moveToFirst()) "${it.getString(0)}#${it.getString(1)}" else "247247#BARAKA" }
    }
    fun getTotalActiveTenants(): Int {
        val c = readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_TENANTS WHERE $COL_TENANT_ACTIVE=1", null)
        return c.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }
    fun getVacantHousesCount(): Int {
        val c = readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_HOUSES WHERE $COL_HOUSE_OCCUPIED=0", null)
        return c.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }
    fun getTotalCollectedThisMonth(month: String, year: String): Double {
        val c = readableDatabase.rawQuery(
            "SELECT SUM($COL_PAY_AMOUNT) FROM $TABLE_PAYMENTS WHERE $COL_PAY_MONTH=? AND $COL_PAY_YEAR=? AND $COL_PAY_STATUS='CONFIRMED'",
            arrayOf(month, year))
        return c.use { if (it.moveToFirst()) it.getDouble(0) else 0.0 }
    }
    fun getUnreadSuggestionsCount(): Int {
        val c = readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_SUGGESTIONS WHERE $COL_SUG_READ=0", null)
        return c.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }
    fun getUnreadPromisesCount(): Int {
        val c = readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_PROMISES WHERE $COL_PRO_READ=0", null)
        return c.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }

    // ==================== TENANTS ====================
    fun addTenant(tenant: TenantModel): Long {
        val id = writableDatabase.insert(TABLE_TENANTS, null, ContentValues().apply {
            put(COL_TENANT_NAME, tenant.name); put(COL_TENANT_PHONE, tenant.phone)
            put(COL_TENANT_EMAIL, tenant.email); put(COL_TENANT_ID_NUMBER, tenant.idNumber)
            put(COL_TENANT_HOUSE_NUMBER, tenant.houseNumber); put(COL_TENANT_MOVE_IN_DATE, tenant.moveInDate)
            put(COL_TENANT_EMERGENCY_CONTACT, tenant.emergencyContact)
            put(COL_TENANT_ACTIVE, 1); put(COL_TENANT_BALANCE, 0.0)
        })
        if (id > 0) writableDatabase.update(TABLE_HOUSES, ContentValues().apply { put(COL_HOUSE_OCCUPIED, 1) },
            "$COL_HOUSE_NUMBER=?", arrayOf(tenant.houseNumber))
        return id
    }
    fun getAllActiveTenants(): List<TenantModel> {
        val list = mutableListOf<TenantModel>()
        readableDatabase.query(TABLE_TENANTS, null, "$COL_TENANT_ACTIVE=1", null, null, null, COL_TENANT_NAME)
            .use { while (it.moveToNext()) list.add(cursorToTenant(it)) }
        return list
    }
    fun getAllTenants(): List<TenantModel> {
        val list = mutableListOf<TenantModel>()
        readableDatabase.query(TABLE_TENANTS, null, null, null, null, null, COL_TENANT_NAME)
            .use { while (it.moveToNext()) list.add(cursorToTenant(it)) }
        return list
    }
    fun getTenantById(id: Int): TenantModel? {
        val c = readableDatabase.query(TABLE_TENANTS, null, "$COL_TENANT_ID=?", arrayOf(id.toString()), null, null, null)
        return c.use { if (it.moveToFirst()) cursorToTenant(it) else null }
    }
    fun getTenantByHouse(houseNumber: String): TenantModel? {
        val c = readableDatabase.query(TABLE_TENANTS, null,
            "$COL_TENANT_HOUSE_NUMBER=? AND $COL_TENANT_ACTIVE=1", arrayOf(houseNumber), null, null, null)
        return c.use { if (it.moveToFirst()) cursorToTenant(it) else null }
    }
    fun updateTenant(tenant: TenantModel): Boolean =
        writableDatabase.update(TABLE_TENANTS, ContentValues().apply {
            put(COL_TENANT_NAME, tenant.name); put(COL_TENANT_PHONE, tenant.phone)
            put(COL_TENANT_EMAIL, tenant.email); put(COL_TENANT_ID_NUMBER, tenant.idNumber)
            put(COL_TENANT_EMERGENCY_CONTACT, tenant.emergencyContact)
        }, "$COL_TENANT_ID=?", arrayOf(tenant.id.toString())) > 0

    fun deactivateTenant(tenantId: Int, houseNumber: String): Boolean {
        val rows = writableDatabase.update(TABLE_TENANTS, ContentValues().apply { put(COL_TENANT_ACTIVE, 0) },
            "$COL_TENANT_ID=?", arrayOf(tenantId.toString()))
        if (rows > 0) writableDatabase.update(TABLE_HOUSES, ContentValues().apply { put(COL_HOUSE_OCCUPIED, 0) },
            "$COL_HOUSE_NUMBER=?", arrayOf(houseNumber))
        return rows > 0
    }
    fun deleteTenant(tenantId: Int, houseNumber: String): Boolean {
        val rows = writableDatabase.delete(TABLE_TENANTS, "$COL_TENANT_ID=?", arrayOf(tenantId.toString()))
        if (rows > 0) writableDatabase.update(TABLE_HOUSES, ContentValues().apply { put(COL_HOUSE_OCCUPIED, 0) },
            "$COL_HOUSE_NUMBER=?", arrayOf(houseNumber))
        return rows > 0
    }
    private fun cursorToTenant(c: android.database.Cursor) = TenantModel(
        id = c.getInt(c.getColumnIndexOrThrow(COL_TENANT_ID)),
        name = c.getString(c.getColumnIndexOrThrow(COL_TENANT_NAME)) ?: "",
        phone = c.getString(c.getColumnIndexOrThrow(COL_TENANT_PHONE)) ?: "",
        email = c.getString(c.getColumnIndexOrThrow(COL_TENANT_EMAIL)) ?: "",
        idNumber = c.getString(c.getColumnIndexOrThrow(COL_TENANT_ID_NUMBER)) ?: "",
        houseNumber = c.getString(c.getColumnIndexOrThrow(COL_TENANT_HOUSE_NUMBER)) ?: "",
        moveInDate = c.getString(c.getColumnIndexOrThrow(COL_TENANT_MOVE_IN_DATE)) ?: "",
        emergencyContact = c.getString(c.getColumnIndexOrThrow(COL_TENANT_EMERGENCY_CONTACT)) ?: "",
        isActive = c.getInt(c.getColumnIndexOrThrow(COL_TENANT_ACTIVE)) == 1,
        balance = c.getDouble(c.getColumnIndexOrThrow(COL_TENANT_BALANCE))
    )

    // ==================== HOUSES ====================
    fun getAllHouses(): List<HouseModel> {
        val list = mutableListOf<HouseModel>()
        readableDatabase.query(TABLE_HOUSES, null, null, null, null, null, COL_HOUSE_NUMBER)
            .use { while (it.moveToNext()) list.add(cursorToHouse(it)) }
        return list
    }
    fun getAvailableHouses(): List<HouseModel> {
        val list = mutableListOf<HouseModel>()
        readableDatabase.query(TABLE_HOUSES, null, "$COL_HOUSE_OCCUPIED=0", null, null, null, COL_HOUSE_NUMBER)
            .use { while (it.moveToNext()) list.add(cursorToHouse(it)) }
        return list
    }
    fun addHouse(house: HouseModel): Long = writableDatabase.insert(TABLE_HOUSES, null, ContentValues().apply {
        put(COL_HOUSE_NUMBER, house.houseNumber); put(COL_HOUSE_FLOOR, house.floor)
        put(COL_HOUSE_TYPE, house.type); put(COL_HOUSE_RENT, house.monthlyRent)
        put(COL_HOUSE_OCCUPIED, 0); put(COL_HOUSE_DESCRIPTION, house.description)
        put(COL_HOUSE_IMAGE_URL, house.imageUrl)
    })
    fun updateHouseImageUrl(houseNumber: String, imageUrl: String): Boolean =
        writableDatabase.update(TABLE_HOUSES, ContentValues().apply { put(COL_HOUSE_IMAGE_URL, imageUrl) },
            "$COL_HOUSE_NUMBER=?", arrayOf(houseNumber)) > 0
    fun updateHouseRent(houseNumber: String, newRent: Double): Boolean =
        writableDatabase.update(TABLE_HOUSES, ContentValues().apply { put(COL_HOUSE_RENT, newRent) },
            "$COL_HOUSE_NUMBER=?", arrayOf(houseNumber)) > 0
    private fun cursorToHouse(c: android.database.Cursor) = HouseModel(
        id = c.getInt(c.getColumnIndexOrThrow(COL_HOUSE_ID)),
        houseNumber = c.getString(c.getColumnIndexOrThrow(COL_HOUSE_NUMBER)) ?: "",
        floor = c.getString(c.getColumnIndexOrThrow(COL_HOUSE_FLOOR)) ?: "",
        type = c.getString(c.getColumnIndexOrThrow(COL_HOUSE_TYPE)) ?: "",
        monthlyRent = c.getDouble(c.getColumnIndexOrThrow(COL_HOUSE_RENT)),
        isOccupied = c.getInt(c.getColumnIndexOrThrow(COL_HOUSE_OCCUPIED)) == 1,
        description = c.getString(c.getColumnIndexOrThrow(COL_HOUSE_DESCRIPTION)) ?: "",
        imageUrl = try { c.getString(c.getColumnIndexOrThrow(COL_HOUSE_IMAGE_URL)) ?: "" } catch (_: Exception) { "" }
    )

    // ==================== PAYMENTS ====================
    fun addPayment(payment: PaymentModel): Long = writableDatabase.insert(TABLE_PAYMENTS, null, ContentValues().apply {
        put(COL_PAY_TENANT_ID, payment.tenantId); put(COL_PAY_TENANT_NAME, payment.tenantName)
        put(COL_PAY_HOUSE_NUMBER, payment.houseNumber); put(COL_PAY_AMOUNT, payment.amount)
        put(COL_PAY_METHOD, payment.paymentMethod); put(COL_PAY_DATE, payment.paymentDate)
        put(COL_PAY_MONTH, payment.paymentMonth); put(COL_PAY_YEAR, payment.paymentYear)
        put(COL_PAY_REFERENCE, payment.referenceNumber); put(COL_PAY_MPESA_CODE, payment.mpesaCode)
        put(COL_PAY_STATUS, payment.status); put(COL_PAY_NOTES, payment.notes)
    })
    fun getAllPayments(): List<PaymentModel> {
        val list = mutableListOf<PaymentModel>()
        readableDatabase.query(TABLE_PAYMENTS, null, null, null, null, null, "$COL_PAY_DATE DESC")
            .use { while (it.moveToNext()) list.add(cursorToPayment(it)) }
        return list
    }
    fun getPaymentsByTenant(tenantId: Int): List<PaymentModel> {
        val list = mutableListOf<PaymentModel>()
        readableDatabase.query(TABLE_PAYMENTS, null, "$COL_PAY_TENANT_ID=?",
            arrayOf(tenantId.toString()), null, null, "$COL_PAY_DATE DESC")
            .use { while (it.moveToNext()) list.add(cursorToPayment(it)) }
        return list
    }
    private fun cursorToPayment(c: android.database.Cursor) = PaymentModel(
        id = c.getInt(c.getColumnIndexOrThrow(COL_PAY_ID)),
        tenantId = c.getInt(c.getColumnIndexOrThrow(COL_PAY_TENANT_ID)),
        tenantName = c.getString(c.getColumnIndexOrThrow(COL_PAY_TENANT_NAME)) ?: "",
        houseNumber = c.getString(c.getColumnIndexOrThrow(COL_PAY_HOUSE_NUMBER)) ?: "",
        amount = c.getDouble(c.getColumnIndexOrThrow(COL_PAY_AMOUNT)),
        paymentMethod = c.getString(c.getColumnIndexOrThrow(COL_PAY_METHOD)) ?: "",
        paymentDate = c.getString(c.getColumnIndexOrThrow(COL_PAY_DATE)) ?: "",
        paymentMonth = c.getString(c.getColumnIndexOrThrow(COL_PAY_MONTH)) ?: "",
        paymentYear = c.getString(c.getColumnIndexOrThrow(COL_PAY_YEAR)) ?: "",
        referenceNumber = c.getString(c.getColumnIndexOrThrow(COL_PAY_REFERENCE)) ?: "",
        mpesaCode = c.getString(c.getColumnIndexOrThrow(COL_PAY_MPESA_CODE)) ?: "",
        status = c.getString(c.getColumnIndexOrThrow(COL_PAY_STATUS)) ?: "",
        receiptPath = c.getString(c.getColumnIndexOrThrow(COL_PAY_RECEIPT_PATH)) ?: "",
        notes = c.getString(c.getColumnIndexOrThrow(COL_PAY_NOTES)) ?: ""
    )

    // ==================== SUGGESTIONS ====================
    fun addSuggestion(sug: SuggestionModel): Long = writableDatabase.insert(TABLE_SUGGESTIONS, null, ContentValues().apply {
        put(COL_SUG_TENANT_ID, sug.tenantId); put(COL_SUG_TENANT_NAME, sug.tenantName)
        put(COL_SUG_HOUSE_NUMBER, sug.houseNumber); put(COL_SUG_TEXT, sug.suggestion)
        put(COL_SUG_DATE, sug.dateSubmitted); put(COL_SUG_READ, 0)
    })
    fun getAllSuggestions(): List<SuggestionModel> {
        val list = mutableListOf<SuggestionModel>()
        readableDatabase.query(TABLE_SUGGESTIONS, null, null, null, null, null, "$COL_SUG_DATE DESC")
            .use { c -> while (c.moveToNext()) list.add(SuggestionModel(
                id = c.getInt(c.getColumnIndexOrThrow(COL_SUG_ID)),
                tenantId = c.getInt(c.getColumnIndexOrThrow(COL_SUG_TENANT_ID)),
                tenantName = c.getString(c.getColumnIndexOrThrow(COL_SUG_TENANT_NAME)) ?: "",
                houseNumber = c.getString(c.getColumnIndexOrThrow(COL_SUG_HOUSE_NUMBER)) ?: "",
                suggestion = c.getString(c.getColumnIndexOrThrow(COL_SUG_TEXT)) ?: "",
                dateSubmitted = c.getString(c.getColumnIndexOrThrow(COL_SUG_DATE)) ?: "",
                isRead = c.getInt(c.getColumnIndexOrThrow(COL_SUG_READ)) == 1
            )) }
        return list
    }
    fun markSuggestionRead(id: Int) = writableDatabase.update(TABLE_SUGGESTIONS,
        ContentValues().apply { put(COL_SUG_READ, 1) }, "$COL_SUG_ID=?", arrayOf(id.toString()))

    // ==================== PAYMENT PROMISES ====================
    fun addPaymentPromise(p: PaymentPromiseModel): Long = writableDatabase.insert(TABLE_PROMISES, null, ContentValues().apply {
        put(COL_PRO_TENANT_ID, p.tenantId); put(COL_PRO_TENANT_NAME, p.tenantName)
        put(COL_PRO_HOUSE_NUMBER, p.houseNumber); put(COL_PRO_AMOUNT, p.promisedAmount)
        put(COL_PRO_DATE, p.promisedDate); put(COL_PRO_MESSAGE, p.message)
        put(COL_PRO_SUBMITTED, p.dateSubmitted); put(COL_PRO_READ, 0)
    })
    fun getAllPromises(): List<PaymentPromiseModel> {
        val list = mutableListOf<PaymentPromiseModel>()
        readableDatabase.query(TABLE_PROMISES, null, null, null, null, null, "$COL_PRO_SUBMITTED DESC")
            .use { c -> while (c.moveToNext()) list.add(PaymentPromiseModel(
                id = c.getInt(c.getColumnIndexOrThrow(COL_PRO_ID)),
                tenantId = c.getInt(c.getColumnIndexOrThrow(COL_PRO_TENANT_ID)),
                tenantName = c.getString(c.getColumnIndexOrThrow(COL_PRO_TENANT_NAME)) ?: "",
                houseNumber = c.getString(c.getColumnIndexOrThrow(COL_PRO_HOUSE_NUMBER)) ?: "",
                promisedAmount = c.getDouble(c.getColumnIndexOrThrow(COL_PRO_AMOUNT)),
                promisedDate = c.getString(c.getColumnIndexOrThrow(COL_PRO_DATE)) ?: "",
                message = c.getString(c.getColumnIndexOrThrow(COL_PRO_MESSAGE)) ?: "",
                dateSubmitted = c.getString(c.getColumnIndexOrThrow(COL_PRO_SUBMITTED)) ?: "",
                isRead = c.getInt(c.getColumnIndexOrThrow(COL_PRO_READ)) == 1
            )) }
        return list
    }
    fun markPromiseRead(id: Int) = writableDatabase.update(TABLE_PROMISES,
        ContentValues().apply { put(COL_PRO_READ, 1) }, "$COL_PRO_ID=?", arrayOf(id.toString()))
}
