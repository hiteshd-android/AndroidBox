package com.example.androidbox.ui.bottomsheet

import android.app.AlertDialog
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.androidbox.R
import com.example.androidbox.databinding.BottomSheetDesignBinding
import com.example.androidbox.ui.adapters.AppsUsesTimeAdapter
import com.example.androidbox.ui.fragments.TodayAppUsage
import com.example.androidbox.utils.AppMonitorForegroundService
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AppsBottomSheet(
    private val title: String,
    private val appList: ArrayList<TodayAppUsage>
) : BottomSheetDialogFragment() {
    private lateinit var binding: BottomSheetDesignBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        super.onCreateView(inflater, container, savedInstanceState)
        binding = BottomSheetDesignBinding.inflate(inflater, container, false)
        initView()
        return binding.root
    }

    override fun getTheme(): Int {
        return R.style.BottomSheetDialogTheme
    }

    private fun initView() {
        binding.tvCatName.text = title

        val adapter = AppsUsesTimeAdapter { appUsage ->
            showSetTimerDialog(binding.rvApps.context, appUsage)
        }
        binding.rvApps.adapter = adapter
        binding.rvApps.layoutManager = LinearLayoutManager(binding.rvApps.context)
        adapter.addAll(appList)

    }

    fun showSetTimerDialog(context: Context, app: TodayAppUsage) {

        val dialogView = LayoutInflater.from(context)
            .inflate(R.layout.dialog_set_timer, null)

        val editText = dialogView.findViewById<EditText>(R.id.et_time)

        AlertDialog.Builder(context)
            .setTitle("Set Time Limit")
            .setView(dialogView)
            .setPositiveButton("Set") { _, _ ->

                val minutes = editText.text.toString().toLongOrNull() ?: 0L
                val limitMillis = minutes * 60 * 1000

                saveAppLimit(context, app.packageName, limitMillis)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    fun saveAppLimit(context: Context, packageName: String, limit: Long) {
        val pref = context.getSharedPreferences("app_limits", Context.MODE_PRIVATE)
        pref.edit().putLong(packageName, limit).apply()


        val limit = pref.getLong(packageName, 0L)

        Log.e("TAG", "saveAppLimit: ${limit}", )

        context.startForegroundService(
            Intent(context, AppMonitorForegroundService::class.java)
        )
    }


}