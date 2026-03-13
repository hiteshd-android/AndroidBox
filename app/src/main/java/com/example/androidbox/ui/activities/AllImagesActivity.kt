package com.example.androidbox.ui.activities

import android.content.ContentUris
import android.content.Context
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
import com.example.androidbox.data.model.MediaModel
import com.example.androidbox.databinding.ActivityAllImagesBinding
import com.example.androidbox.ui.adapters.AllImagesAdapter
import com.example.androidbox.utils.Common
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AllImagesActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAllImagesBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_all_images)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()
    }

    private fun initView() {
        val adapter = AllImagesAdapter()
        binding.rvAllImages.adapter = adapter
        binding.rvAllImages.layoutManager = GridLayoutManager(this, 2)

        val content = intent.getStringExtra("content")
        Log.e("TAG", "initView:33 $content")

        when (content) {
            "Images" -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    val imageList = getAllImages(this@AllImagesActivity)
                    adapter.addAll(ArrayList(imageList))
                }
            }

            "Videos" -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    val videoList = getAllVideos(this@AllImagesActivity)
                    adapter.addAll(ArrayList(videoList))
                }
            }

            "Audio" -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    val audioList = getAllAudio(this@AllImagesActivity)
                    adapter.addAll(ArrayList(audioList))
                }
            }

            "PDF" -> {
                lifecycleScope.launch(Dispatchers.Main) {
                    val documentList = getAllDocuments(this@AllImagesActivity)
                    adapter.addAll(ArrayList(documentList))
                }
            }
        }


    }

    suspend fun getAllImages(context: Context): List<MediaModel> =
        withContext(Dispatchers.IO) {

            val imageList = mutableListOf<MediaModel>()

            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                MediaStore.Images.Media.SIZE
            )

            val sortOrder =
                "${MediaStore.Images.Media.DATE_ADDED} DESC"

            context.contentResolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->

                val idColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val sizeColumn =
                    cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)

                while (cursor.moveToNext()) {

                    val id = cursor.getLong(idColumn)
                    val name = cursor.getString(nameColumn)
                    val size = cursor.getLong(sizeColumn)

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        id
                    )

                    imageList.add(
                        MediaModel(
                            name = name ?: "Unknown",
                            size = size,
                            formattedSize = Common.formatSize(size),
                            uri = contentUri,
                            type = MediaType.IMAGE,
                            null
                        )
                    )
                }
            }

            imageList
        }


    suspend fun getAllVideos(context: Context): List<MediaModel> =
        withContext(Dispatchers.IO) {

            val list = mutableListOf<MediaModel>()

            val projection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DURATION
            )

            context.contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Video.Media.DATE_ADDED} DESC"
            )?.use { cursor ->

                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)

                while (cursor.moveToNext()) {

                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol)
                    val size = cursor.getLong(sizeCol)
                    val duration = cursor.getLong(durationCol)

                    val uri = ContentUris.withAppendedId(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        id
                    )

                    list.add(
                        MediaModel(
                            name = name ?: "Unknown",
                            size = size,
                            formattedSize = Common.formatSize(size),
                            uri = uri,
                            type = MediaType.VIDEO,
                            duration = duration
                        )
                    )
                }
            }

            list
        }


    suspend fun getAllAudio(context: Context): List<MediaModel> =
        withContext(Dispatchers.IO) {

            val list = mutableListOf<MediaModel>()

            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DISPLAY_NAME,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.DURATION
            )

            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
                null,
                "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            )?.use { cursor ->

                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

                while (cursor.moveToNext()) {

                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol)
                    val size = cursor.getLong(sizeCol)
                    val duration = cursor.getLong(durationCol)

                    val uri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        id
                    )

                    list.add(
                        MediaModel(
                            name = name ?: "Unknown",
                            size = size,
                            formattedSize = Common.formatSize(size),
                            uri = uri,
                            type = MediaType.AUDIO,
                            duration = duration
                        )
                    )
                }
            }

            list
        }


    suspend fun getAllDocuments(context: Context): List<MediaModel> =
        withContext(Dispatchers.IO) {

            val list = mutableListOf<MediaModel>()

            val uri = MediaStore.Files.getContentUri("external")

            val projection = arrayOf(
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns.SIZE,
                MediaStore.Files.FileColumns.MIME_TYPE
            )

            val selection =
                "${MediaStore.Files.FileColumns.MIME_TYPE}=?"

            val selectionArgs = arrayOf("application/pdf")

            context.contentResolver.query(
                uri,
                projection,
                selection,
                selectionArgs,
                "${MediaStore.Files.FileColumns.DATE_ADDED} DESC"
            )?.use { cursor ->

                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                val nameCol =
                    cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)

                while (cursor.moveToNext()) {

                    val id = cursor.getLong(idCol)
                    val name = cursor.getString(nameCol)
                    val size = cursor.getLong(sizeCol)

                    val contentUri = ContentUris.withAppendedId(uri, id)

                    list.add(
                        MediaModel(
                            name = name ?: "Unknown",
                            size = size,
                            formattedSize = Common.formatSize(size),
                            uri = contentUri,
                            type = MediaType.DOCUMENT
                        )
                    )
                }
            }

            list
        }


}

enum class MediaType {
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT
}