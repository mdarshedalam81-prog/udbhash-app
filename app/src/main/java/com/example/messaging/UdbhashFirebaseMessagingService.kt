package com.example.messaging

import com.example.data.DataStoreNotificationPreferencesRepository
import com.example.data.FirebaseCommunicationRepository
import com.example.model.CommunicationDeepLink
import com.example.model.CommunicationEventType
import com.example.model.NoticePriority
import com.example.model.NotificationPreferencesState
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class UdbhashFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        if (token.isBlank()) return
        val appContext = applicationContext
        serviceScope.launch {
            val repo = FirebaseCommunicationRepository(appContext)
            repo.syncFcmToken(token)
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        val appContext = applicationContext
        val data = remoteMessage.data
        val title = data["title"]?.takeIf { it.isNotBlank() }
            ?: remoteMessage.notification?.title
            ?: "উদ্ভাস বিজ্ঞপ্তি"
        val body = data["body"]?.takeIf { it.isNotBlank() }
            ?: remoteMessage.notification?.body
            ?: ""
        val dedupeKey = data["dedupeKey"]?.takeIf { it.isNotBlank() }
            ?: remoteMessage.messageId
            ?: "${title}_${body.hashCode()}"

        val eventType = CommunicationEventType.fromRaw(data["eventType"])
        val priority = NoticePriority.fromRaw(data["priority"])
        val deepLinkRoute = data["deepLinkRoute"].orEmpty().ifBlank {
            if (eventType == CommunicationEventType.DIRECT_MESSAGE) "messages" else "notifications"
        }
        val noticeId = data["noticeId"].orEmpty()
        val threadId = data["threadId"].orEmpty()

        serviceScope.launch {
            val prefs = runCatching {
                DataStoreNotificationPreferencesRepository(appContext).preferencesFlow.first()
            }.getOrDefault(NotificationPreferencesState())

            UdbhashNotificationManager.dispatchLocalNotificationIfEligible(
                context = appContext,
                dedupeKey = dedupeKey,
                title = title,
                body = body,
                eventType = eventType,
                priority = priority,
                deepLink = CommunicationDeepLink(
                    route = deepLinkRoute,
                    noticeId = noticeId,
                    threadId = threadId
                ),
                preferences = prefs
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
