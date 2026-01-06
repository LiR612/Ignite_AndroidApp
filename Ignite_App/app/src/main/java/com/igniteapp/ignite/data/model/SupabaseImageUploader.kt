package com.igniteapp.ignite.data.model

import android.content.Context
import android.net.Uri
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.http.*
import com.igniteapp.ignite.BuildConfig


suspend fun uploadImageToSupabase(
    context: Context,
    httpClient: HttpClient,
    imageUri: Uri,
    fileName: String,
    folder: String,
    bucket: String = "organisation-logos", // default bucket
    contentType: String = "image/png"
): String? {
    val inputStream = context.contentResolver.openInputStream(imageUri) ?: return null
    val imageBytes = inputStream.readBytes()
    inputStream.close()

    // Sanitize filename
    val safeFileName = fileName
        .lowercase()
        .replace("@", "_at_")
        .replace(".", "_dot_")
        .replace(Regex("[^a-zA-Z0-9_\\-]"), "") // remove unsafe chars

    val filePath = "$folder/$safeFileName.png"

    val response = httpClient.put("https://dpbqgqbjxdigkgtjjdyl.supabase.co/storage/v1/object/$bucket/$filePath") {
        headers {
            append("Authorization", "Bearer ${BuildConfig.SUPABASE_SERVICE_ROLE_KEY}")
            append(HttpHeaders.ContentType, contentType)
        }
        setBody(imageBytes)
    }

    return if (response.status.value in 200..299) {
        "https://dpbqgqbjxdigkgtjjdyl.supabase.co/storage/v1/object/public/$bucket/$filePath"
    } else {
        null
    }
}