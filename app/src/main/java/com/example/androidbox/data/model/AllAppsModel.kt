package com.example.androidbox.data.model

import android.graphics.drawable.Drawable

data class AllAppsModel(
    val appName: String,
    val packageName: String,
    val icon: Drawable? = null,
    val versionName: String,
    val isSystemApp: Boolean
)