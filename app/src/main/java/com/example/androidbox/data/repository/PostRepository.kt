package com.example.androidbox.data.repository

import com.example.androidbox.data.model.UserInfo
import com.example.androidbox.utils.RetrofitClient
import retrofit2.Response

class PostRepository {
    suspend fun getPosts(page: Int, limit: Int): Response<List<UserInfo>> {
        return RetrofitClient.api.getPosts(page, limit)
    }
}