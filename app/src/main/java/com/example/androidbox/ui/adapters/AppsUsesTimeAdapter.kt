package com.example.androidbox.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.androidbox.databinding.AppsUsesDesignBinding
import com.example.androidbox.ui.fragments.TodayAppUsage
import java.util.concurrent.TimeUnit

class AppsUsesTimeAdapter(private val onClick: (TodayAppUsage) -> Unit) :
    RecyclerView.Adapter<AppsUsesTimeAdapter.TimeUsesData>() {

    var appsList: ArrayList<TodayAppUsage> = ArrayList()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TimeUsesData {

        val binding =
            AppsUsesDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return TimeUsesData(binding)

    }

    override fun onBindViewHolder(
        holder: TimeUsesData,
        position: Int
    ) {
        val itemData = appsList[position]
        holder.setData(itemData)
        holder.itemView.setOnClickListener {
            onClick(itemData)
        }
    }

    override fun getItemCount(): Int {
        return appsList.size
    }

    fun addAll(appList: ArrayList<TodayAppUsage>) {
        this.appsList = ArrayList()
        this.appsList.addAll(appList)
        notifyDataSetChanged()
    }

    class TimeUsesData(private val binding: AppsUsesDesignBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun setData(itemData: TodayAppUsage) {
            binding.tvAppName.text = itemData.appName
            binding.tvAppTime.text = formatTime(itemData.totalTimeInForeground)
            Glide.with(binding.ivAppIcon.context).load(itemData.icon).into(binding.ivAppIcon)
        }

        fun formatTime(millis: Long): String {
            val hours = TimeUnit.MILLISECONDS.toHours(millis)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
            return "${hours}h ${minutes}m"
        }

    }
}