package com.example.androidbox.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.androidbox.data.model.MediaModel
import com.example.androidbox.databinding.ImageDesignBinding

class AllImagesAdapter : RecyclerView.Adapter<AllImagesAdapter.ImageViewHolder>() {
    private var allImageList: ArrayList<MediaModel> = ArrayList()
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ImageViewHolder {
        val binding = ImageDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ImageViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ImageViewHolder,
        position: Int
    ) {
        val itemData = allImageList[position]
        holder.setData(itemData)
    }

    override fun getItemCount(): Int {
        return allImageList.size
    }

    fun addAll(fileList: ArrayList<MediaModel>) {
        this.allImageList = ArrayList()
        this.allImageList.addAll(fileList)
        notifyDataSetChanged()
    }

    class ImageViewHolder(val binding: ImageDesignBinding) : RecyclerView.ViewHolder(binding.root) {
        fun setData(itemData: MediaModel) {
            binding.tvTitle.text = itemData.name
            binding.tvSize.text = itemData.formattedSize
            Glide.with(binding.ivImage.context).load(itemData.uri).into(binding.ivImage)
        }
    }
}