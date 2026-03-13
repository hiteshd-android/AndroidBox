package com.example.androidbox.data.model

import android.net.Uri
import com.example.androidbox.ui.activities.MediaType

data class MediaModel(
    val name: String,
    val size: Long,
    val formattedSize: String,
    val uri: Uri,
    val type: MediaType? = null,
    val duration: Long? = null   // video ke liye
)
