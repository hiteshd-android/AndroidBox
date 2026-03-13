package com.example.androidbox.data.model
import android.graphics.Color

data class BoxItem(
    var color: Int = Color.WHITE,
    var isFilled: Boolean = false,
    var isCurrent: Boolean = false
)
