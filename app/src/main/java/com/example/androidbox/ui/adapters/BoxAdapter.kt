package com.example.androidbox.ui.adapters

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.androidbox.data.model.BoxItem
import com.example.androidbox.databinding.ItemBoxDesingBinding

class BoxAdapter(
    private val items: List<BoxItem>,
    private val gridSize: Int,
    private val onClick: (Int) -> Unit
) : RecyclerView.Adapter<BoxAdapter.DataHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): DataHolder {
        val binding =
            ItemBoxDesingBinding.inflate(LayoutInflater.from(parent. context), parent, false)
        return DataHolder(binding)
    }

    override fun onBindViewHolder(
        holder: DataHolder,
        position: Int
    ) {
        val item = items[position]
        holder.setData(item,onClick,holder.adapterPosition)

        // 📏 Square size calculation
        val screenWidth = holder.itemView.resources.displayMetrics.widthPixels
        val size = screenWidth / gridSize

        holder.itemView.layoutParams.height = size

    }

    override fun getItemCount(): Int {
       return items.size
    }

    class DataHolder(val binding: ItemBoxDesingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun setData(item: BoxItem, onClick: (Int) -> Unit, adapterPosition: Int){
            val drawable = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 12f
                setColor(item.color)
                setStroke(
                    if (item.isCurrent) 6 else 3,
                    if (item.isCurrent) Color.RED else Color.BLACK
                )
            }

            binding.boxView.background = drawable

            binding.boxView.setOnClickListener {
                onClick(adapterPosition)
            }
        }
    }
}