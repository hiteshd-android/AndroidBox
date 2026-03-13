package com.example.androidbox.ui.activities

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.example.androidbox.R
import com.example.androidbox.databinding.ActivityAdsBinding
import com.example.androidbox.utils.AdManager
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds

class AdsActivity : AppCompatActivity() {
    lateinit var binding: ActivityAdsBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_ads)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initView()
    }

    private fun initView() {
        MobileAds.initialize(this)
        val adRequest = AdRequest.Builder().build()
        binding.adView.loadAd(adRequest)

        binding.adView.adListener = object : AdListener() {

            override fun onAdLoaded() {
                Log.d("Ads", "Banner Loaded")
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                Log.d("Ads", "Failed: ${error.message}")
            }
        }


        //**{Interstitial Ads}**\\

        binding.btnInterstitialLoadAds.isEnabled = false
        binding.btnInterstitialLoadAds.alpha = 0.5f

        // Load first time
        AdManager.loadInterstitial(
            this,
            getString(R.string.interstitial_ad_unit_id)
        ) {
            binding.btnInterstitialLoadAds.isEnabled = true
            binding.btnInterstitialLoadAds.alpha = 1f
        }

        binding.btnInterstitialLoadAds.setOnClickListener {

            binding.btnInterstitialLoadAds.isEnabled = false
            binding.btnInterstitialLoadAds.alpha = 0.5f

            AdManager.showInterstitial(this) {

                // After dismiss → preload next ad
                AdManager.loadInterstitial(
                    this,
                    getString(R.string.interstitial_ad_unit_id)
                ) {
                    binding.btnInterstitialLoadAds.isEnabled = true
                    binding.btnInterstitialLoadAds.alpha = 1f
                }
            }
        }

        //**{Reward Ads}**\\
        AdManager.loadRewarded(
            this,
            getString(R.string.reward_ad_unit_id)
        ) {
            binding.btnRewardedLoadAds.isEnabled = true
            binding.btnRewardedLoadAds.alpha = 1f
        }

        binding.btnRewardedLoadAds.setOnClickListener {

            binding.btnRewardedLoadAds.isEnabled = false
            binding.btnRewardedLoadAds.alpha = 0.5f

            AdManager.showRewarded(
                this,
                onRewardEarned = { rewardItem ->

                    val amount = rewardItem.amount
                    val type = rewardItem.type

                    Toast.makeText(this, "Earned $amount $type", Toast.LENGTH_SHORT).show()
                },
                onDismiss = {

                    // Preload next rewarded ad
                    AdManager.loadRewarded(
                        this,
                        getString(R.string.reward_ad_unit_id)
                    ) {
                        binding.btnRewardedLoadAds.isEnabled = true
                        binding.btnRewardedLoadAds.alpha = 1f
                    }
                }
            )
        }



        AdManager.loadNativeAd(
            this,
            getString(R.string.native_ad_unit_id),
            binding.flContainer
        )

    }

    override fun onResume() {
        super.onResume()
        AdManager.destroyNative()
    }
}