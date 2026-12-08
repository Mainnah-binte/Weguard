package com.example.WGuard.data.repository

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.DataOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val profileImageUrl: String? = null
)
class ProfileRepository(
    private val context: Context
) {
    private val auth =
        FirebaseAuth.getInstance()
    private val firestore =
        FirebaseFirestore.getInstance()
    companion object {
        private const val CLOUDINARY_CLOUD_NAME =
            "bi0s5aeq"
        private const val CLOUDINARY_UPLOAD_PRESET =
            "wguard_profile"
        private const val CLOUDINARY_UPLOAD_URL =
            "https://api.cloudinary.com/v1_1/$CLOUDINARY_CLOUD_NAME/image/upload"
        private const val MAX_IMAGE_SIZE =
            10 * 1024 * 1024
    }
    suspend fun getProfile(): UserProfile? {

        val currentUser =
            auth.currentUser
                ?: return null

        val uid =
            currentUser.uid

        val document =
            firestore
                .collection("users")
                .document(uid)
                .get()
                .await()

        if (!document.exists()) {

            return UserProfile(
                uid = uid,
                fullName = "",
                email = currentUser.email ?: "",
                phone = "",
                profileImageUrl = null
            )
        }
        return UserProfile(
            uid = uid,

            fullName =
                document.getString("fullName")
                    ?: "",

            email =
                document.getString("email")
                    ?: currentUser.email
                    ?: "",

            phone =
                document.getString("phone")
                    ?: "",

            profileImageUrl =
                document.getString("profileImageUrl")
        )
    }

    suspend fun updateProfile(
        fullName: String,
        phone: String
    ) {

        val currentUser =
            auth.currentUser
                ?: throw Exception(
                    "User is not logged in."
                )

        val uid =
            currentUser.uid

        val updates =
            hashMapOf<String, Any>(
                "fullName" to fullName.trim(),
                "phone" to phone.trim()
            )

        firestore
            .collection("users")
            .document(uid)
            .set(
                updates,
                SetOptions.merge()
            )
            .await()
    }

    suspend fun saveProfileImage(
        sourceUri: Uri
    ): String {

        val currentUser =
            auth.currentUser
                ?: throw Exception(
                    "User is not logged in."
                )

        val uid =
            currentUser.uid

        val uniquePublicId =
            "wguard_profile_${uid}_${UUID.randomUUID()}"

        val cloudinaryUrl =
            uploadImageToCloudinary(
                sourceUri = sourceUri,
                publicId = uniquePublicId
            )

        val finalImageUrl =
            if (cloudinaryUrl.contains("?")) {
                "$cloudinaryUrl&v=${System.currentTimeMillis()}"
            } else {
                "$cloudinaryUrl?v=${System.currentTimeMillis()}"
            }
        firestore
            .collection("users")
            .document(uid)
            .set(
                mapOf(
                    "profileImageUrl" to finalImageUrl
                ),
                SetOptions.merge()
            )
            .await()

        return finalImageUrl
    }

    private suspend fun uploadImageToCloudinary(
        sourceUri: Uri,
        publicId: String
    ): String =
        withContext(Dispatchers.IO) {

            val resolver =
                context.contentResolver

            val inputStream =
                resolver.openInputStream(
                    sourceUri
                )
                    ?: throw Exception(
                        "Unable to open selected image."
                    )

            inputStream.use { input ->

                val imageBytes =
                    input.readBytes()

                if (imageBytes.isEmpty()) {

                    throw Exception(
                        "Selected image is empty."
                    )
                }

                if (imageBytes.size > MAX_IMAGE_SIZE) {

                    throw Exception(
                        "Image is too large. Please select an image smaller than 10 MB."
                    )
                }

                val mimeType =
                    resolver.getType(
                        sourceUri
                    )
                        ?: "image/jpeg"

                val uploadMimeType =
                    if (
                        mimeType.startsWith("image/")
                    ) {
                        mimeType
                    } else {
                        "image/jpeg"
                    }

                val boundary =
                    "----WGuardBoundary${UUID.randomUUID()}"

                val connection =
                    URL(
                        CLOUDINARY_UPLOAD_URL
                    )
                        .openConnection()
                            as HttpURLConnection

                try {

                    connection.requestMethod =
                        "POST"

                    connection.doInput =
                        true

                    connection.doOutput =
                        true

                    connection.useCaches =
                        false

                    connection.connectTimeout =
                        30_000

                    connection.readTimeout =
                        60_000

                    connection.setRequestProperty(
                        "Content-Type",
                        "multipart/form-data; boundary=$boundary"
                    )

                    connection.setRequestProperty(
                        "Accept",
                        "application/json"
                    )

                    DataOutputStream(
                        connection.outputStream
                    ).use { output ->

                        output.writeBytes(
                            "--$boundary\r\n"
                        )

                        output.writeBytes(
                            "Content-Disposition: form-data; name=\"upload_preset\"\r\n\r\n"
                        )

                        output.writeBytes(
                            "$CLOUDINARY_UPLOAD_PRESET\r\n"
                        )

                        output.writeBytes(
                            "--$boundary\r\n"
                        )

                        output.writeBytes(
                            "Content-Disposition: form-data; name=\"public_id\"\r\n\r\n"
                        )

                        output.writeBytes(
                            "$publicId\r\n"
                        )

                        output.writeBytes(
                            "--$boundary\r\n"
                        )

                        output.writeBytes(
                            "Content-Disposition: form-data; name=\"file\"; filename=\"profile.jpg\"\r\n"
                        )

                        output.writeBytes(
                            "Content-Type: $uploadMimeType\r\n\r\n"
                        )

                        output.write(
                            imageBytes
                        )

                        output.writeBytes(
                            "\r\n"
                        )

                        output.writeBytes(
                            "--$boundary--\r\n"
                        )

                        output.flush()
                    }

                    val responseCode =
                        connection.responseCode

                    val responseBody =
                        if (
                            responseCode in 200..299
                        ) {

                            connection
                                .inputStream
                                .bufferedReader()
                                .use {
                                    it.readText()
                                }

                        } else {

                            connection
                                .errorStream
                                ?.bufferedReader()
                                ?.use {
                                    it.readText()
                                }
                                ?: "Cloudinary upload failed."
                        }

                    if (
                        responseCode !in 200..299
                    ) {

                        val errorMessage =
                            try {

                                JSONObject(
                                    responseBody
                                )
                                    .optJSONObject(
                                        "error"
                                    )
                                    ?.optString(
                                        "message"
                                    )

                            } catch (
                                _: Exception
                            ) {

                                null
                            }

                        throw Exception(
                            errorMessage
                                ?: "Cloudinary upload failed. HTTP $responseCode"
                        )
                    }

                    val json =
                        JSONObject(
                            responseBody
                        )

                    val secureUrl =
                        json.optString(
                            "secure_url"
                        )

                    if (
                        secureUrl.isBlank()
                    ) {

                        throw Exception(
                            "Cloudinary did not return an image URL."
                        )
                    }

                    secureUrl

                } finally {

                    connection.disconnect()
                }
            }
        }
    suspend fun removeProfileImage() {

        val currentUser =
            auth.currentUser
                ?: throw Exception(
                    "User is not logged in."
                )

        val uid =
            currentUser.uid

        firestore
            .collection("users")
            .document(uid)
            .update(
                "profileImageUrl",
                FieldValue.delete()
            )
            .await()
    }
}