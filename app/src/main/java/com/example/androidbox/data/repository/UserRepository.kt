package com.example.androidbox.data.repository

import com.example.androidbox.data.model.UserInfo
import com.example.androidbox.data.network.ApiInterface
import retrofit2.Response
import javax.inject.Inject

class UserRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun getUser(page: Int, limit: Int): Response<ArrayList<UserInfo>> {
        return apiInterface.getPosts(page, limit)
    }
}