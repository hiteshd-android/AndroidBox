package com.example.androidbox.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.androidbox.data.model.CategoryModel
import com.example.androidbox.databinding.FileDesignBinding

class FileCatAdapter(val onClick: (itemData: CategoryModel) -> Unit) :
    RecyclerView.Adapter<FileCatAdapter.FileDataHolder>() {
    private var fileList: ArrayList<CategoryModel> = ArrayList()
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FileDataHolder {
        val binding = FileDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FileDataHolder(binding)
    }

    override fun onBindViewHolder(
        holder: FileDataHolder,
        position: Int
    ) {
        val itemData = fileList[position]
        holder.setData(itemData)

        holder.itemView.setOnClickListener {
            onClick.invoke(itemData)
        }
    }

    override fun getItemCount(): Int {
        return fileList.size
    }

    fun addAll(fileList: ArrayList<CategoryModel>) {
        this.fileList = ArrayList()
        this.fileList.addAll(fileList)
        notifyDataSetChanged()
    }

    class FileDataHolder(val binding: FileDesignBinding) : RecyclerView.ViewHolder(binding.root) {

        fun setData(itemData: CategoryModel) {
            binding.tvTitle.text = itemData.name
            binding.tvCount.text = "${itemData.count}"
            binding.tvSize.text = itemData.totalSize
        }

    }
}