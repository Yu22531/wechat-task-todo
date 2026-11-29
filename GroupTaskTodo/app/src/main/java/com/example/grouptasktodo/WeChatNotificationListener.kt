package com.example.grouptasktodo

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * 通知监听：只处理微信（com.tencent.mm）通知，且忽略被折叠的「N 条未读」。
 * 用户需在系统设置中手动开启「通知使用权」，App 只能跳转引导。
 */
class WeChatNotificationListener : NotificationListenerService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != "com.tencent.mm") return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()

        if (text.isEmpty()) return
        if (text.contains("条未读") || text.contains("条消息")) return

        val group = title.ifBlank { "未知群" }
        scope.launch {
            (application as App).repo.ingest(
                rawText = text,
                group = group,
                sender = null,
                source = 0
            )
        }
    }
}
