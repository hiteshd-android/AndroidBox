package com.example.androidbox.utils


import android.app.AppOpsManager
import android.app.ProgressDialog
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.provider.Settings
import com.example.androidbox.ui.fragments.TodayAppUsage
import java.util.Calendar
import java.util.concurrent.TimeUnit


object Common {
    private var progressDialog: ProgressDialog? = null

    fun show(context: Context) {
        hide()
        progressDialog = ProgressDialog(context).apply {
            setCancelable(false)
            isIndeterminate = true
            setMessage("is Loading...")
            show()
        }
    }

    fun hide() {
        progressDialog?.dismiss()
        progressDialog = null
    }


    fun getTodayUsedApps(context: Context): List<TodayAppUsage> {

        if (!hasUsagePermission(context)) return emptyList()

        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val packageManager = context.packageManager

        // Start of today (00:00)
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val startTime = calendar.timeInMillis
        val endTime = System.currentTimeMillis()

        val events = usageStatsManager.queryEvents(startTime, endTime)
        val event = UsageEvents.Event()

        val usageMap = mutableMapOf<String, Long>()
        val foregroundMap = mutableMapOf<String, Long>()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)

            val packageName = event.packageName ?: continue

            when (event.eventType) {

                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    foregroundMap[packageName] = event.timeStamp
                }

                UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                    val start = foregroundMap[packageName]
                    if (start != null) {
                        val duration = event.timeStamp - start
                        usageMap[packageName] = (usageMap[packageName] ?: 0L) + duration
                        foregroundMap.remove(packageName)
                    }
                }
            }
        }

        // If app still in foreground
        for ((packageName, start) in foregroundMap) {
            val duration = endTime - start
            usageMap[packageName] = (usageMap[packageName] ?: 0L) + duration
        }

        val MIN_USAGE_TIME = 60 * 1000L // 1 minute

        val result = mutableListOf<TodayAppUsage>()

        for ((packageName, totalTime) in usageMap) {

            if (totalTime < MIN_USAGE_TIME) continue
//            if (packageName == context.packageName) continue

            try {
                val appInfo = packageManager.getApplicationInfo(packageName, 0)
                val appName = packageManager.getApplicationLabel(appInfo).toString()
                val icon = packageManager.getApplicationIcon(appInfo)
                val category = getCategoryName(appInfo.category)

                result.add(
                    TodayAppUsage(
                        appName = appName,
                        packageName = packageName,
                        icon = icon,
                        totalTimeInForeground = totalTime,
                        category = category
                    )
                )
            } catch (_: Exception) {
            }
        }

        return result.sortedByDescending { it.totalTimeInForeground }
    }

    fun requestUsagePermission(context: Context) {
        context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }

    fun hasUsagePermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun formatTime(millis: Long): String {
        val hours = TimeUnit.MILLISECONDS.toHours(millis)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
        return "${hours}h ${minutes}m"
    }

    fun getCategoryName(category: Int): String {

        return when (category) {
            ApplicationInfo.CATEGORY_GAME -> "Games"
            ApplicationInfo.CATEGORY_SOCIAL -> "Social"
            ApplicationInfo.CATEGORY_VIDEO -> "Video"
            ApplicationInfo.CATEGORY_AUDIO -> "Music & Audio"
            ApplicationInfo.CATEGORY_PRODUCTIVITY -> "Productivity"
            ApplicationInfo.CATEGORY_NEWS -> "News"
            ApplicationInfo.CATEGORY_MAPS -> "Travel & Local"
            ApplicationInfo.CATEGORY_IMAGE -> "Photography"
            else -> "Other"
        }
    }

    fun formatSize(size: Long): String {
        val kb = 1024
        val mb = kb * 1024
        val gb = mb * 1024

        return when {
            size >= gb -> String.format("%.2f GB", size.toFloat() / gb)
            size >= mb -> String.format("%.2f MB", size.toFloat() / mb)
            size >= kb -> String.format("%.2f KB", size.toFloat() / kb)
            else -> "$size B"
        }
    }

}