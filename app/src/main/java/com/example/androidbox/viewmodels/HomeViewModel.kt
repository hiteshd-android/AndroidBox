package com.example.androidbox.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.androidbox.data.model.UserInfo
import com.example.androidbox.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: UserRepository) : ViewModel() {

    private var _users = MutableLiveData<ArrayList<UserInfo>>()
    val users: LiveData<ArrayList<UserInfo>> = _users

    private var _isLoading: MutableLiveData<Boolean> = MutableLiveData()
    val isLoadingData: LiveData<Boolean> = _isLoading

    private var currentPage = 1

    private var isLastPage = false
    private var isLoading = false
    private val limit = 20
    private val userList = mutableListOf<UserInfo>()

    fun loadUsers() {
        if (isLoading || isLastPage) return

        isLoading = true
        if (currentPage != 1) {
            _isLoading.postValue(true)
        }


        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.getUser(currentPage, limit)

                if (response.isSuccessful) {
                    val responseData = response.body()

                    if (responseData.isNullOrEmpty()) {
                        isLastPage = true
                    } else {
                        userList.addAll(responseData)
                        _users.postValue(ArrayList(userList))
                        currentPage++
                    }
                } else {
                    Log.e("TAG", "loadUsers: ${response.errorBody()}")
                }

            } catch (e: Exception) {
                Log.e("TAG", "loadUsers: ${e.message}")
            } finally {
                isLoading = false
                _isLoading.postValue(false)
            }
        }
    }
}