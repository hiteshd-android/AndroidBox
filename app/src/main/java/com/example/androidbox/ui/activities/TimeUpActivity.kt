package com.example.androidbox.ui.activities

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.example.androidbox.R
import com.example.androidbox.databinding.ActivityTimeUpBinding
import com.example.androidbox.utils.Common

class TimeUpActivity : AppCompatActivity() {
    lateinit var binding: ActivityTimeUpBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
        binding = DataBindingUtil.setContentView(this, R.layout.activity_time_up)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val limit = intent.getLongExtra("limit", 0L)
        binding.tvTime.text = Common.formatTime(limit)

    }
}