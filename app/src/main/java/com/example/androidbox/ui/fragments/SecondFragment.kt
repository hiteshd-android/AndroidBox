package com.example.androidbox.ui.fragments

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidbox.databinding.FragmentSecondBinding
import com.example.androidbox.ui.adapters.AppsUsesTimeAdapter
import com.example.androidbox.ui.adapters.CategoriesAdapter
import com.example.androidbox.ui.bottomsheet.AppsBottomSheet
import com.example.androidbox.utils.Common
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar

@AndroidEntryPoint
class SecondFragment : Fragment(), CategoriesAdapter.ClickListener {
    private lateinit var binding: FragmentSecondBinding
    private lateinit var adapter: AppsUsesTimeAdapter
    private lateinit var layoutManager: LinearLayoutManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentSecondBinding.inflate(inflater, container, false)
        initView()
        return binding.root
    }

    private fun initView() {

        CategoriesAdapter.clickListener = this

        if (!Common.hasUsagePermission(requireActivity())) {
            Common.requestUsagePermission(requireActivity())
        }

        val totalUses = getTotalTodayUsageTime(requireActivity())
        binding.totalUses.text = Common.formatTime(totalUses)

        val list = Common.getTodayUsedApps(requireActivity())
        adapter = AppsUsesTimeAdapter {}
        layoutManager = LinearLayoutManager(requireActivity())
        binding.rvAppsUses.adapter = adapter
        binding.rvAppsUses.layoutManager = layoutManager
        adapter.addAll(ArrayList(list))


        val catAdapter = CategoriesAdapter()
        binding.rvCategories.adapter = catAdapter
        binding.rvCategories.layoutManager = LinearLayoutManager(requireActivity())
        catAdapter.addAll(ArrayList(getTodayCategoryUsage(requireActivity())))

        binding.ivRefresh.setOnClickListener {
            val totalUses = getTotalTodayUsageTime(requireActivity())
            binding.totalUses.text = Common.formatTime(totalUses)
            adapter.addAll(ArrayList(Common.getTodayUsedApps(requireActivity())))
            catAdapter.addAll(ArrayList(getTodayCategoryUsage(requireActivity())))
        }

    }


    fun getTotalTodayUsageTime(context: Context): Long {

        if (!Common.hasUsagePermission(context)) return 0L

        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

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

        val foregroundMap = mutableMapOf<String, Long>()
        var totalTime = 0L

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
                        totalTime += (event.timeStamp - start)
                        foregroundMap.remove(packageName)
                    }
                }
            }
        }

        // If any app still in foreground
        for ((_, start) in foregroundMap) {
            totalTime += (endTime - start)
        }

        return totalTime
    }

    fun getTodayCategoryUsage(context: Context): List<CategoryUsage> {

        if (!Common.hasUsagePermission(context)) return emptyList()

        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val packageManager = context.packageManager

        // Start of today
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

        val foregroundMap = mutableMapOf<String, Long>()
        val usageMap = mutableMapOf<String, Long>()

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
                        usageMap[packageName] =
                            (usageMap[packageName] ?: 0L) + duration
                        foregroundMap.remove(packageName)
                    }
                }
            }
        }

        // If still in foreground
        for ((packageName, start) in foregroundMap) {
            val duration = endTime - start
            usageMap[packageName] =
                (usageMap[packageName] ?: 0L) + duration
        }

        val categoryMap = mutableMapOf<String, Long>()

        for ((packageName, totalTime) in usageMap) {

            if (totalTime < 60 * 1000L) continue
//            if (packageName == context.packageName) continue

            try {

                val appInfo = packageManager.getApplicationInfo(packageName, 0)

                val categoryName = Common.getCategoryName(appInfo.category)

                categoryMap[categoryName] =
                    (categoryMap[categoryName] ?: 0L) + totalTime

            } catch (_: Exception) {
            }
        }

        return categoryMap.map {
            CategoryUsage(it.key, it.value)
        }.sortedByDescending { it.totalTime }
    }

    override fun onViewClickListener(
        appList: List<TodayAppUsage>,
        itemData: CategoryUsage
    ) {

        AppsBottomSheet(
            itemData.categoryName,
            ArrayList(appList)
        ).show(requireActivity().supportFragmentManager, "BottomSheet")
    }


}

data class TodayAppUsage(
    val appName: String,
    val packageName: String,
    val icon: Drawable,
    val totalTimeInForeground: Long,
    val category: String
)

data class CategoryUsage(
    val categoryName: String,
    val totalTime: Long
)
