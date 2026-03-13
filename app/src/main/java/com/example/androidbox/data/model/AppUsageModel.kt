package com.example.androidbox.data.model

import android.graphics.drawable.Drawable

data class AppUsageModel(
    val appName: String,
    val packageName: String,
    val usageTime: Long,
    val icon: Drawable
)
