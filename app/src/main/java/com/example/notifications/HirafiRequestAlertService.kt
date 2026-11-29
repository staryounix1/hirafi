package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.UserPreferencesDataStore
import com.example.data.model.UserRole
import com.example.data.remote.SupabaseClientProvider
import com.example.data.remote.SupabaseConfig
import com.example.data.remote.SupabaseServiceRequestDto
import com.example.data.remote.SupabaseSessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Keeps the craftsman reachable outside the app: a foreground service polls the marketplace for
 * new searching requests in the craftsman's specialty and posts notifications, so an order is
 * never missed while the app is closed or in the background.
 *
 * It runs only while the craftsman is signed in as a craftsman and their "متاح" switch is on.
 */
class HirafiRequestAlertService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var pollJob: Job? = null

    private lateinit var prefs: UserPreferencesDataStore
    private lateinit var sessionManager: SupabaseSessionManager

    override fun onCreate() {
        super.onCreate()
        prefs = UserPreferencesDataStore(applicationContext)
        sessionManager = SupabaseSessionManager(prefs)
        HirafiNotificationHelper.ensureChannels(this)
        ensureServiceChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopListening()
            return START_NOT_STICKY
        }

        startAsForeground()
        if (pollJob == null) {
            pollJob = serviceScope.launch { listenForRequests() }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        pollJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startAsForeground() {
        val openApp = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, CHANNEL_SERVICE)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("حرفي — أنت متاح")
            .setContentText("كيستقبل الطلبات الجديدة حتى والتطبيق مسدود")
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setContentIntent(openApp)
            .build()

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
        } else {
            0
        }
        runCatching {
            ServiceCompat.startForeground(this, NOTIFICATION_ID_SERVICE, notification, type)
        }.onFailure { err ->
            Log.w(TAG, "startForeground failed: ${err.message}")
        }
    }

    private suspend fun listenForRequests() {
        val api = SupabaseClientProvider.getApiServiceOrNull() ?: run {
            stopListening()
            return
        }
        val seen = SeenRequestStore(applicationContext)
        var firstPass = true

        while (serviceScope.isActive) {
            val session = runCatching { prefs.userSessionFlow.first() }.getOrNull()
            if (session == null || session.role != UserRole.CRAFTSMAN) {
                stopListening()
                return
            }
            if (!session.isCraftsmanOnline) {
                stopListening()
                return
            }

            val bearer = runCatching { sessionManager.getValidBearerToken() }.getOrNull()
            if (bearer != null) {
                val response = runCatching {
                    api.getServiceRequests(
                        apiKey = SupabaseConfig.anonKey,
                        bearer = bearer,
                        statusFilter = "eq.searching",
                        categoryIdFilter = "eq.${session.craftsmanSpecialtyId}"
                    )
                }.getOrNull()

                val requests = response?.body().orEmpty()
                if (response?.isSuccessful == true) {
                    val fresh = requests.filter { !seen.contains(it.id) }
                    if (!firstPass) {
                        fresh.take(3).forEach { dto -> notifyNewRequest(dto, session.fullName) }
                    }
                    seen.remember(requests.map { it.id } + fresh.map { it.id })
                }
                firstPass = false
            }

            delay(POLL_INTERVAL_MS)
        }
    }

    private fun notifyNewRequest(dto: SupabaseServiceRequestDto, craftsmanName: String) {
        val body = buildString {
            append(dto.categoryName.ifBlank { dto.title })
            append(" • ")
            append("${dto.proposedPrice} درهم")
            if (dto.addressLabel.isNotBlank()) {
                append(" • ")
                append(dto.addressLabel)
            }
            if (dto.isUrgent) append(" • ⚡ مستعجل")
        }
        HirafiNotificationHelper.showNotification(
            context = this,
            channelId = HirafiNotificationHelper.CHANNEL_ORDERS,
            notificationId = dto.id.hashCode(),
            title = "طلب جديد: ${dto.title}",
            body = "$craftsmanName، $body",
            targetRoute = null
        )
    }

    private fun stopListening() {
        pollJob?.cancel()
        pollJob = null
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun ensureServiceChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_SERVICE,
                "الاستقبال فالخلفية",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعار دائم كيبين بلي الحرفي متاح وكيستقبل الطلبات"
                setShowBadge(false)
            }
        )
    }

    /** Remembers already notified request ids so a poll never fires the same alert twice. */
    private class SeenRequestStore(context: Context) {
        private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        fun contains(id: String): Boolean = prefs.getStringSet(KEY_SEEN, emptySet())?.contains(id) == true

        fun remember(ids: List<String>) {
            if (ids.isEmpty()) return
            val current = prefs.getStringSet(KEY_SEEN, emptySet())?.toMutableSet() ?: mutableSetOf()
            current.addAll(ids)
            val trimmed = if (current.size > MAX_SEEN) current.toList().takeLast(MAX_SEEN).toSet() else current
            prefs.edit().putStringSet(KEY_SEEN, trimmed).apply()
        }
    }

    companion object {
        private const val TAG = "HirafiRequestAlert"
        private const val CHANNEL_SERVICE = "hirafi_background_alert"
        private const val NOTIFICATION_ID_SERVICE = 7301
        private const val POLL_INTERVAL_MS = 20_000L
        private const val MAX_SEEN = 200
        private const val PREFS_NAME = "hirafi_request_alerts"
        private const val KEY_SEEN = "seen_request_ids"

        const val ACTION_START = "com.example.hirafi.action.START_REQUEST_ALERTS"
        const val ACTION_STOP = "com.example.hirafi.action.STOP_REQUEST_ALERTS"

        fun start(context: Context) {
            val intent = Intent(context, HirafiRequestAlertService::class.java).apply {
                action = ACTION_START
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        fun stop(context: Context) {
            val intent = Intent(context, HirafiRequestAlertService::class.java).apply {
                action = ACTION_STOP
            }
            runCatching { context.startService(intent) }
        }
    }
}
