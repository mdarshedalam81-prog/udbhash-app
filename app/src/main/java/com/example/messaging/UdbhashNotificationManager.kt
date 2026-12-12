package com.example.messaging

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.model.CommunicationDeepLink
import com.example.model.CommunicationEventType
import com.example.model.NoticePriority
import com.example.model.NotificationPreferencesState

object UdbhashNotificationManager {

    const val CHANNEL_URGENT_NOTICES = "udbhash_urgent_notices"
    const val CHANNEL_GENERAL_ACADEMIC = "udbhash_general_academic"
    const val CHANNEL_DIRECT_MESSAGES = "udbhash_direct_messages"

    const val EXTRA_DEEP_LINK_ROUTE = "extra_deep_link_route"
    const val EXTRA_NOTICE_ID = "extra_notice_id"
    const val EXTRA_THREAD_ID = "extra_thread_id"

    private const val PREFS_DEDUPE = "udbhash_notification_dedupe"
    private const val KEY_DELIVERED_SET = "delivered_keys"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()

        val urgentChannel = NotificationChannel(
            CHANNEL_URGENT_NOTICES,
            "জরুরি নোটিশ ও ঘোষণা",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "জরুরি বিদ্যালয় নোটিশ এবং তাৎক্ষণিক সতর্কবার্তা"
            enableVibration(true)
            setSound(soundUri, audioAttrs)
        }

        val academicChannel = NotificationChannel(
            CHANNEL_GENERAL_ACADEMIC,
            "একাডেমিক ও সাধারণ আপডেট",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "পরীক্ষার সূচি, রুটিন পরিবর্তন, বাড়ির কাজ, ফলাফল এবং উপস্থিতি বিজ্ঞপ্তি"
            enableVibration(true)
        }

        val messageChannel = NotificationChannel(
            CHANNEL_DIRECT_MESSAGES,
            "সরাসরি বার্তা",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "শিক্ষক, অভিভাবক, অ্যাডমিন এবং স্টাফদের মধ্যকার নিরাপদ বার্তা"
            enableVibration(true)
            setSound(soundUri, audioAttrs)
        }

        manager.createNotificationChannels(listOf(urgentChannel, academicChannel, messageChannel))
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    fun isKeyAlreadyDelivered(context: Context, dedupeKey: String): Boolean {
        val clean = dedupeKey.trim()
        if (clean.isBlank()) return false
        val prefs = context.applicationContext.getSharedPreferences(PREFS_DEDUPE, Context.MODE_PRIVATE)
        val existing = prefs.getStringSet(KEY_DELIVERED_SET, emptySet()).orEmpty()
        return clean in existing
    }

    fun markKeyDelivered(context: Context, dedupeKey: String) {
        val clean = dedupeKey.trim()
        if (clean.isBlank()) return
        val prefs = context.applicationContext.getSharedPreferences(PREFS_DEDUPE, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_DELIVERED_SET, emptySet()).orEmpty().toMutableList()
        if (clean !in current) {
            current.add(clean)
            if (current.size > 150) {
                current.removeAt(0)
            }
            prefs.edit().putStringSet(KEY_DELIVERED_SET, current.toSet()).apply()
        }
    }

    fun dispatchLocalNotificationIfEligible(
        context: Context,
        dedupeKey: String,
        title: String,
        body: String,
        eventType: CommunicationEventType,
        priority: NoticePriority,
        deepLink: CommunicationDeepLink,
        preferences: NotificationPreferencesState
    ): Boolean {
        if (!preferences.isEventAllowed(eventType, priority)) return false
        if (isKeyAlreadyDelivered(context, dedupeKey)) return false

        ensureChannels(context)
        markKeyDelivered(context, dedupeKey)

        if (!hasNotificationPermission(context)) return false

        val channelId = when {
            priority == NoticePriority.URGENT || eventType == CommunicationEventType.URGENT_ANNOUNCEMENT -> CHANNEL_URGENT_NOTICES
            eventType == CommunicationEventType.DIRECT_MESSAGE -> CHANNEL_DIRECT_MESSAGES
            else -> CHANNEL_GENERAL_ACADEMIC
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_DEEP_LINK_ROUTE, deepLink.route)
            if (deepLink.noticeId.isNotBlank()) putExtra(EXTRA_NOTICE_ID, deepLink.noticeId)
            if (deepLink.threadId.isNotBlank()) putExtra(EXTRA_THREAD_ID, deepLink.threadId)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            dedupeKey.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title.ifBlank { "উদ্ভাস বিদ্যালয় বিজ্ঞপ্তি" })
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(
                when {
                    priority == NoticePriority.URGENT -> NotificationCompat.PRIORITY_HIGH
                    eventType == CommunicationEventType.DIRECT_MESSAGE -> NotificationCompat.PRIORITY_HIGH
                    else -> NotificationCompat.PRIORITY_DEFAULT
                }
            )

        if (!preferences.soundEnabled && priority != NoticePriority.URGENT) {
            builder.setSilent(true)
        }

        return runCatching {
            NotificationManagerCompat.from(context).notify(dedupeKey.hashCode(), builder.build())
            true
        }.getOrDefault(false)
    }

    fun extractDeepLinkFromIntent(intent: Intent?): CommunicationDeepLink? {
        if (intent == null) return null
        val route = intent.getStringExtra(EXTRA_DEEP_LINK_ROUTE).orEmpty().trim()
        val noticeId = intent.getStringExtra(EXTRA_NOTICE_ID).orEmpty().trim()
        val threadId = intent.getStringExtra(EXTRA_THREAD_ID).orEmpty().trim()
        if (route.isBlank() && noticeId.isBlank() && threadId.isBlank()) return null
        return CommunicationDeepLink(
            route = route.ifBlank { if (threadId.isNotBlank()) "messages" else "notifications" },
            noticeId = noticeId,
            threadId = threadId
        )
    }
}
