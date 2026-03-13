package com.example.androidbox.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.androidbox.data.model.AllAppsModel
import com.example.androidbox.databinding.AppsDesignBinding

class AllAppsAdapter : RecyclerView.Adapter<AllAppsAdapter.AppsViewHolder>() {

    private var allAppsList: ArrayList<AllAppsModel> = ArrayList()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AppsViewHolder {
        val binding = AppsDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return AppsViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: AppsViewHolder,
        position: Int
    ) {
        val itemData = allAppsList[position]
        holder.setData(itemData)
    }

    override fun getItemCount(): Int {
        return allAppsList.size
    }

    fun addAll(fileList: ArrayList<AllAppsModel>) {
        this.allAppsList = ArrayList()
        this.allAppsList.addAll(fileList)
        notifyDataSetChanged()
    }

    class AppsViewHolder(val binding: AppsDesignBinding) : RecyclerView.ViewHolder(binding.root) {
        fun setData(itemData: AllAppsModel) {
            binding.tvAppName.text = itemData.appName
//            Glide.with(binding.ivImage.context).load(itemData.uri).into(binding.ivImage)
        }
    }
}