package com.example.androidbox.ui.activities

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.androidbox.R
import com.example.androidbox.data.model.AppStats
import com.example.androidbox.data.model.CategoryModel
import com.example.androidbox.data.model.CategoryStats
import com.example.androidbox.databinding.ActivityFileManagerBinding
import com.example.androidbox.ui.adapters.FileCatAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FileManagerActivity : AppCompatActivity() {
    private lateinit var binding: ActivityFileManagerBinding
    private var categoryList: List<CategoryModel> = ArrayList()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_file_manager)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()
    }

    private fun initView() {

        val adapter = FileCatAdapter { itemData ->
            Log.e("TAG", "initView:gggg ${itemData.name} ")
            when (itemData.name.trim()) {
                "Images" -> {
                    val imageIntent = Intent(this, AllImagesActivity::class.java)
                    imageIntent.putExtra("content", "Images")
                    startActivity(imageIntent)
                }

                "Videos" -> {
                    val videoIntent = Intent(this, AllImagesActivity::class.java)
                    videoIntent.putExtra("content", "Videos")
                    startActivity(videoIntent)
                }

                "Audio" -> {
                    val audioIntent = Intent(this, AllImagesActivity::class.java)
                    audioIntent.putExtra("content", "Audio")
                    startActivity(audioIntent)
                }

                "PDF" -> {
                    val documentIntent = Intent(this, AllImagesActivity::class.java)
                    documentIntent.putExtra("content", "PDF")
                    startActivity(documentIntent)
                }

                "APK" -> {
                    val apkIntent = Intent(this, AllAppsActivity::class.java)
                    apkIntent.putExtra("content", "APK")
                    startActivity(apkIntent)
                }

                "Installed Apps" -> {
                    val installAppIntent = Intent(this, AllAppsActivity::class.java)
                    installAppIntent.putExtra("content", "Installed Apps")
                    startActivity(installAppIntent)
                }

                "System Apps" -> {
                    val systemAppsIntent = Intent(this, AllAppsActivity::class.java)
                    systemAppsIntent.putExtra("content", "System Apps")
                    startActivity(systemAppsIntent)
                }




            }

        }
        binding.rvCategories.adapter = adapter
        binding.rvCategories.layoutManager = GridLayoutManager(this, 2)

        lifecycleScope.launch(Dispatchers.Main) {
            categoryList = getAllCategories(this@FileManagerActivity)
            adapter.addAll(ArrayList(categoryList))
        }

    }

    suspend fun getAllCategories(context: Context): List<CategoryModel> {

        val imageStats = getCategoryStats(
            context,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        )

        val videoStats = getCategoryStats(
            context,
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        )

        val audioStats = getCategoryStats(
            context,
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        )

        val docUri = MediaStore.Files.getContentUri("external")

        val docSelection =
            "${MediaStore.Files.FileColumns.MIME_TYPE} IN (?,?,?,?)"

        val docArgs = arrayOf(
            "application/pdf",
           /* "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "text/plain"*/
        )

        val docStats = getCategoryStats(
            context,
            docUri,
            docSelection,
            docArgs
        )

        val apkSelection =
            "${MediaStore.Files.FileColumns.MIME_TYPE}=?"

        val apkArgs = arrayOf(
            "application/vnd.android.package-archive"
        )

        val apkStats = getCategoryStats(
            context,
            docUri,
            apkSelection,
            apkArgs
        )

        val appStats = getAppStats(context)

        return listOf(
            CategoryModel(
                "Images",
                imageStats.count,
                formatSize(imageStats.totalSize),
                R.drawable.ic_launcher_foreground
            ),
            CategoryModel(
                "Videos",
                videoStats.count,
                formatSize(videoStats.totalSize),
                R.drawable.ic_launcher_foreground
            ),
            CategoryModel(
                "Audio",
                audioStats.count,
                formatSize(audioStats.totalSize),
                R.drawable.ic_launcher_foreground
            ),
            CategoryModel(
                "PDF",
                docStats.count,
                formatSize(docStats.totalSize),
                R.drawable.ic_launcher_foreground
            ),
            CategoryModel(
                "APK",
                apkStats.count,
                formatSize(apkStats.totalSize),
                R.drawable.ic_launcher_foreground
            ),
            CategoryModel(
                "Installed Apps",
                appStats.userCount,
                "",
                R.drawable.ic_launcher_foreground
            ),
            CategoryModel(
                "System Apps",
                appStats.systemCount,
                "",
                R.drawable.ic_launcher_foreground
            )
        )
    }


    fun formatSize(size: Long): String {

        val kb = 1024
        val mb = kb * 1024
        val gb = mb * 1024

        return when {
            size >= gb -> String.format("%.2f GB", size.toFloat() / gb)
            size >= mb -> String.format("%.2f MB", size.toFloat() / mb)
            size >= kb -> String.format("%.2f KB", size.toFloat() / kb)
            else -> "$size Bytes"
        }
    }

    suspend fun getCategoryStats(
        context: Context,
        uri: Uri,
        selection: String? = null,
        selectionArgs: Array<String>? = null
    ): CategoryStats = withContext(Dispatchers.IO) {

        var totalSize = 0L
        var count = 0

        val projection = arrayOf(
            MediaStore.MediaColumns.SIZE
        )

        context.contentResolver.query(
            uri,
            projection,
            selection,
            selectionArgs,
            null
        )?.use { cursor ->

            val sizeColumn =
                cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)

            while (cursor.moveToNext()) {
                totalSize += cursor.getLong(sizeColumn)
                count++
            }
        }

        CategoryStats(count, totalSize)
    }

    fun getAppStats(context: Context): AppStats {

        val pm = context.packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

        var systemCount = 0
        var userCount = 0

        apps.forEach { appInfo ->

            val isSystem =
                (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0

            val isUpdatedSystem =
                (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0

            if (isSystem && !isUpdatedSystem) {
                systemCount++
            } else {
                userCount++
            }
        }

        return AppStats(systemCount, userCount)
    }
}