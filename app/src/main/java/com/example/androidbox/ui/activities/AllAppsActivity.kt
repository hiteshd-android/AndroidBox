package com.example.androidbox.ui.activities

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Environment
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.androidbox.R
import com.example.androidbox.data.model.AllAppsModel
import com.example.androidbox.databinding.ActivityAllAppsBinding
import com.example.androidbox.ui.adapters.AllAppsAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class AllAppsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAllAppsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_all_apps)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()
    }

    private fun initView() {
        val content = intent.getStringExtra("content")

        val adapter = AllAppsAdapter()
        binding.rvAllApps.adapter = adapter
        binding.rvAllApps.layoutManager = GridLayoutManager(this, 3)

        when (content) {
            "APK" -> {
                val apkList = getAllApkFiles()
                adapter.addAll(ArrayList(apkList))
            }

            "Installed Apps" -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    val apkList = getInstalledApps(this@AllAppsActivity)
                    adapter.addAll(ArrayList(apkList))
                }
            }

            "System Apps" -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    val apkList = getSystemApps(this@AllAppsActivity)
                    adapter.addAll(ArrayList(apkList))
                }
            }
        }
    }


    fun getAllApkFiles(): List<AllAppsModel> {

        val root = Environment.getExternalStorageDirectory()
        val apkList = mutableListOf<AllAppsModel>()

        root.walkTopDown().forEach { file ->

            if (file.isFile && file.extension.equals("apk", true)) {

                apkList.add(
                    AllAppsModel(
                        appName = file.nameWithoutExtension,
                        packageName = file.absolutePath,
                        icon = null,
                        versionName = "",
                        isSystemApp = false
                    )
                )
            }
        }

        return apkList
    }

    suspend fun getInstalledApps(context: Context): List<AllAppsModel> =
        withContext(Dispatchers.IO) {

            val pm = context.packageManager
            val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

            val appList = mutableListOf<AllAppsModel>()

            apps.forEach { appInfo ->

                val packageInfo =
                    pm.getPackageInfo(appInfo.packageName, 0)

                val apkFile = File(appInfo.sourceDir)
                val appSize = if (apkFile.exists()) apkFile.length() else 0L

                val isSystem =
                    (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                val isUpdatedSystem =
                    (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

                val finalIsSystem = isSystem && !isUpdatedSystem

                appList.add(
                    AllAppsModel(
                        appName = pm.getApplicationLabel(appInfo).toString(),
                        packageName = appInfo.packageName,
                        icon = pm.getApplicationIcon(appInfo),
                        versionName = packageInfo.versionName ?: "",
                        /*apkPath = appInfo.sourceDir,
                        size = appSize,*/
                        isSystemApp = finalIsSystem
                    )
                )
            }

            appList.sortedBy { it.appName.lowercase() }
        }

    suspend fun getSystemApps(context: Context): List<AllAppsModel> =
        withContext(Dispatchers.IO) {

            val pm = context.packageManager
            val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

            val systemApps = mutableListOf<AllAppsModel>()

            apps.forEach { appInfo ->

                val isSystem =
                    (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                val isUpdatedSystem =
                    (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

                // Pure system apps only
                if (isSystem && !isUpdatedSystem) {

                    val packageInfo =
                        pm.getPackageInfo(appInfo.packageName, 0)

                    val apkFile = File(appInfo.sourceDir)
                    val size = if (apkFile.exists()) apkFile.length() else 0L

                    systemApps.add(
                        AllAppsModel(
                            appName = pm.getApplicationLabel(appInfo).toString(),
                            packageName = appInfo.packageName,
                            icon = pm.getApplicationIcon(appInfo),
                            versionName = packageInfo.versionName ?: "",
                            /*   apkPath = appInfo.sourceDir,
                               size = size,*/
                            isSystemApp = true
                        )
                    )
                }
            }

            systemApps.sortedBy { it.appName.lowercase() }
        }


}