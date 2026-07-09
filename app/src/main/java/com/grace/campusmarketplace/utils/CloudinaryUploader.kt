package com.grace.campusmarketplace.utils

import android.content.Context
import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object CloudinaryUploader {
    suspend fun uploadImage(context: Context, imageUri: Uri): String = suspendCancellableCoroutine { continuation ->
        MediaManager.get().upload(imageUri)
            .option("upload_preset", "campus_market")
            .option("unsigned", true) // Ensure unsigned is explicitly set in options
            .callback(object : UploadCallback {
                override fun onStart(requestId: String) {
                    // Start
                }

                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {
                    // Progress
                }

                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val imageUrl = resultData["secure_url"] as? String ?: resultData["url"] as? String
                    if (imageUrl != null) {
                        continuation.resume(imageUrl)
                    } else {
                        continuation.resumeWithException(Exception("Failed to get image URL from Cloudinary"))
                    }
                }

                override fun onError(requestId: String, error: ErrorInfo) {
                    continuation.resumeWithException(Exception(error.description))
                }

                override fun onReschedule(requestId: String, error: ErrorInfo) {
                    // Reschedule
                }
            })
            .dispatch(context)
    }
}
