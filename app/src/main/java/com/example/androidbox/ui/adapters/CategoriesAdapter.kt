package com.example.androidbox.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.androidbox.databinding.CategoriesDesignBinding
import com.example.androidbox.ui.fragments.CategoryUsage
import com.example.androidbox.ui.fragments.TodayAppUsage
import com.example.androidbox.utils.Common
import java.util.concurrent.TimeUnit

class CategoriesAdapter : RecyclerView.Adapter<CategoriesAdapter.CategoriesData>() {
    var catList: ArrayList<CategoryUsage> = ArrayList()

    companion object {
        var clickListener: ClickListener? = null
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CategoriesData {
        val binding =
            CategoriesDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoriesData(binding)
    }

    override fun onBindViewHolder(
        holder: CategoriesData,
        position: Int
    ) {
        val itemData = catList[position]
        holder.setData(itemData)
        holder.itemView.setOnClickListener {
            val appList = ArrayList(Common.getTodayUsedApps(holder.itemView.context))
            appList.removeIf { it.category != itemData.categoryName }
            clickListener?.onViewClickListener(appList, itemData)
        }
    }

    override fun getItemCount(): Int {
        return catList.size
    }

    fun addAll(todayCategoryUsage: ArrayList<CategoryUsage>) {
        catList = ArrayList()
        catList.addAll(todayCategoryUsage)
        notifyDataSetChanged()
    }

    class CategoriesData(val binding: CategoriesDesignBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(itemData: CategoryUsage) {
            binding.tvAppName.text = itemData.categoryName
            binding.tvAppTime.text = formatTime(itemData.totalTime)

        }

        fun formatTime(millis: Long): String {
            val hours = TimeUnit.MILLISECONDS.toHours(millis)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(millis) % 60
            return "${hours}h ${minutes}m"
        }
    }

    interface ClickListener {
        fun onViewClickListener(appList: List<TodayAppUsage>, itemData: CategoryUsage)
    }
}