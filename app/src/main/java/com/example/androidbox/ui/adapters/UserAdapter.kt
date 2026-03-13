package com.example.androidbox.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.androidbox.data.model.UserInfo
import com.example.androidbox.databinding.UserListDesignBinding

class UserAdapter : RecyclerView.Adapter<UserAdapter.UserData>() {
    private var originalList: List<UserInfo> = emptyList()
    private var filteredList: MutableList<UserInfo> = mutableListOf()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): UserData {
        val binding =
            UserListDesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserData(binding)
    }

    override fun onBindViewHolder(
        holder: UserData,
        position: Int
    ) {
        val itemData = filteredList[position]
        holder.setData(itemData)
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    fun addAll(userList: ArrayList<UserInfo>) {
        this.originalList = ArrayList()
        this.filteredList = ArrayList()
        this.originalList = userList
        this.filteredList.addAll(userList)
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        if (query.isEmpty()) {
            filteredList = originalList.toMutableList()
        } else {
            filteredList = originalList.filter {
                it.title.contains(query, ignoreCase = true)
            }.toMutableList()
        }
        notifyDataSetChanged()
    }

    class UserData(private val binding: UserListDesignBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun setData(data: UserInfo) {
            binding.tvTitle.text = data.title
            binding.tvDescription.text = data.body
            binding.tvId.text = "ID :- ${data.id}"
            binding.tvUserId.text = "UserID :- ${data.userId}"
        }

    }
}