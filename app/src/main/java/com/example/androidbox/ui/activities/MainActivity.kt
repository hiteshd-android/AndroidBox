package com.example.androidbox.ui.activities

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.example.androidbox.R
import com.example.androidbox.databinding.ActivityMainBinding
import com.example.androidbox.interfaces.OnClickHandler
import com.example.androidbox.ui.fragments.HomeFragment
import com.example.androidbox.ui.fragments.SecondFragment
import com.example.androidbox.ui.fragments.ThirdFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), OnClickHandler {
    private lateinit var binding: ActivityMainBinding
    private lateinit var homeFragment: HomeFragment
    private lateinit var secondFragment: SecondFragment
    private lateinit var thirdFragment: ThirdFragment
    private lateinit var activeFragment: Fragment


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initView()
    }

    private fun initView() {
        binding.clickHandler = this

        homeFragment = HomeFragment()
        secondFragment = SecondFragment()
        thirdFragment = ThirdFragment()

        supportFragmentManager.beginTransaction().add(binding.llMainView.id, secondFragment)
            .hide(secondFragment)
            .add(binding.llMainView.id, thirdFragment).hide(thirdFragment)
            .add(binding.llMainView.id, homeFragment).commit()

        activeFragment = homeFragment
        handleBackPress()
    }

    private fun switchFragments(target: Fragment) {
        if (activeFragment == target) return
        supportFragmentManager.beginTransaction().hide(activeFragment).show(target).commit()
        activeFragment = target
    }

    private fun handleBackPress() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (activeFragment !is HomeFragment) {
                    switchFragments(homeFragment)
                } else {
                    finish()
                }
            }
        })
    }

    override fun view(view: View) {
        when (view.id) {
            binding.llHome.id -> {
                switchFragments(homeFragment)
            }

            binding.llApiCalling.id -> {
                switchFragments(secondFragment)
            }

            binding.llDatabase.id -> {
                switchFragments(thirdFragment)
            }
        }
    }
}