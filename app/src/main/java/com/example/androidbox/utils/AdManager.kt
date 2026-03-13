package com.example.androidbox.utils

import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.androidbox.databinding.CustomeAdsDesignBinding
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.rewarded.RewardItem
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

object AdManager {

    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var nativeAd: NativeAd? = null

    fun loadInterstitial(context: Context, adUnitId: String, onLoaded: () -> Unit) {

        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(
            context,
            adUnitId,
            adRequest,
            object : InterstitialAdLoadCallback() {

                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                    onLoaded()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    fun showInterstitial(activity: Activity, onDismiss: () -> Unit) {

        interstitialAd?.let { ad ->

            ad.fullScreenContentCallback =
                object : FullScreenContentCallback() {

                    override fun onAdDismissedFullScreenContent() {
                        interstitialAd = null
                        onDismiss()
                    }
                }

            ad.show(activity)
        }
    }

    fun loadRewarded(
        context: Context,
        adUnitId: String,
        onLoaded: () -> Unit
    ) {

        val adRequest = AdRequest.Builder().build()

        RewardedAd.load(
            context,
            adUnitId,
            adRequest,
            object : RewardedAdLoadCallback() {

                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                    onLoaded()
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                }
            }
        )
    }

    fun showRewarded(
        activity: Activity,
        onRewardEarned: (RewardItem) -> Unit,
        onDismiss: () -> Unit
    ) {

        rewardedAd?.let { ad ->

            ad.fullScreenContentCallback =
                object : FullScreenContentCallback() {

                    override fun onAdDismissedFullScreenContent() {
                        rewardedAd = null
                        onDismiss()
                    }

                    override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                        rewardedAd = null
                        onDismiss()
                    }
                }

            ad.show(activity) { rewardItem ->
                onRewardEarned(rewardItem)
            }

        } ?: run {
            onDismiss()
        }
    }

    fun loadNativeAd(
        activity: Activity,
        adUnitId: String,
        container: ViewGroup
    ) {

        // Purana ad destroy karo
        nativeAd?.destroy()
        nativeAd = null

        val adLoader = AdLoader.Builder(activity, adUnitId)
            .forNativeAd { ad ->

                nativeAd = ad

                val binding = CustomeAdsDesignBinding.inflate(
                    LayoutInflater.from(activity),
                    container,
                    false
                )

                binding.nativeAdView.headlineView = binding.adHeadline
                binding.nativeAdView.bodyView = binding.adBody
                binding.nativeAdView.callToActionView = binding.adCallToAction
                binding.nativeAdView.iconView = binding.ivAds

                // Set Data
                binding.adHeadline.text = ad.headline
                binding.adBody.text = ad.body
                binding.adCallToAction.text = ad.callToAction

                ad.icon?.let {
                    binding.ivAds.setImageDrawable(it.drawable)
                    binding.ivAds.visibility = View.VISIBLE
                } ?: run {
                    binding.ivAds.visibility = View.GONE
                }

                // VERY IMPORTANT
                binding.nativeAdView.setNativeAd(ad)

                container.removeAllViews()
                container.addView(binding.root)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: LoadAdError) {
                    container.removeAllViews()
                }
            })
            .build()

        adLoader.loadAd(AdRequest.Builder().build())
    }

    fun destroyNative() {
        nativeAd?.destroy()
        nativeAd = null
    }

}