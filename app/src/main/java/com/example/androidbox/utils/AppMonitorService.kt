package com.example.androidbox.utils

import android.accessibilityservice.AccessibilityService
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.example.androidbox.ui.activities.TimeUpActivity
import java.util.Calendar

class AppMonitorService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        Log.e("TAG", "onAccessibilityEvent: $event", )

        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED)
            return

        val packageName = event.packageName?.toString() ?: return

        checkLimitAndBlock(packageName)
    }

    override fun onInterrupt() {}

    private fun checkLimitAndBlock(packageName: String) {

        val pref = getSharedPreferences("app_limits", MODE_PRIVATE)

        val limit = pref.getLong(packageName, 0L)

        if (limit == 0L) return

        val used = getAppUsageToday(this, packageName)

        if (used >= limit) {

            // 1️⃣ Go to Home
            performGlobalAction(GLOBAL_ACTION_HOME)

            // 2️⃣ Show Block Screen
            val intent = Intent(this, TimeUpActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            intent.putExtra("limit",limit)
            startActivity(intent)
        }
    }

    fun getAppUsageToday(context: Context, packageName: String): Long {

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }

        val stats = usm.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            calendar.timeInMillis,
            System.currentTimeMillis()
        )

        return stats?.firstOrNull {
            it.packageName == packageName
        }?.totalTimeInForeground ?: 0L
    }
}