package com.barakaplaza.rentmanager.util

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object CloudinaryHelper {

    // ── Replace these with your real Cloudinary credentials ──────────────────
    private const val CLOUD_NAME   = "your_cloud_name"
    private const val UPLOAD_PRESET = "baraka_houses"   // set to unsigned preset in Cloudinary dashboard
    // ─────────────────────────────────────────────────────────────────────────

    private val client = OkHttpClient()

    /**
     * Uploads a Uri image to Cloudinary and returns the secure URL, or null on failure.
     * Call from a coroutine (uses Dispatchers.IO internally).
     */
    suspend fun uploadImage(context: Context, imageUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val file = uriToTempFile(context, imageUri) ?: return@withContext null
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "file", file.name,
                    file.asRequestBody("image/*".toMediaType())
                )
                .addFormDataPart("upload_preset", UPLOAD_PRESET)
                .addFormDataPart("folder", "baraka_plaza/houses")
                .build()

            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload")
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val json = JSONObject(response.body?.string() ?: "")
                json.optString("secure_url").takeIf { it.isNotBlank() }
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun uriToTempFile(context: Context, uri: Uri): File? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val tempFile = File.createTempFile("house_img_", ".jpg", context.cacheDir)
            FileOutputStream(tempFile).use { out -> inputStream.copyTo(out) }
            tempFile
        } catch (e: Exception) {
            null
        }
    }
}
