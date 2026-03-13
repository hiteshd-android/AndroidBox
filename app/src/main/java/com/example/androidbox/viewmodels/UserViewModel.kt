package com.example.androidbox.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidbox.data.model.UserInfo
import com.example.androidbox.data.repository.PostRepository
import kotlinx.coroutines.launch

class UserViewModel: ViewModel() {
    private val repository = PostRepository()

    private val _posts = MutableLiveData<List<UserInfo>>()
    val posts: LiveData<List<UserInfo>> = _posts

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> = _error

    fun loadPosts(page: Int, limit: Int) {

        viewModelScope.launch {

            _posts.value = emptyList()

            try {
                val response = repository.getPosts(page, limit)

                if (response.isSuccessful) {
                    _posts.value = response.body() ?: emptyList()
                } else {
                    _error.value = "Error: ${response.code()}"
                }

            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}