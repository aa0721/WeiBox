package com.example.weiboxx.data.repository

import com.example.weiboxx.data.model.Post
import kotlinx.coroutines.CoroutineDispatcher

interface PostRepository {
    suspend fun getPosts(): List<Post>
    suspend fun likePost(postId: String): Boolean
    suspend fun sharePost(postId: String): Boolean
    suspend fun addPost(content: String): Boolean // 添加这个方法
    suspend fun addPost(content: String, postId: String): Boolean
    suspend fun addPost(content: String, imageUrls: List<String>): Boolean // 带图发布接口
    suspend fun getPostsByCategory(category: String): List<Post>
    suspend fun getLocalPosts(): List<Post> // 新增：获取本地发布的帖子

    // 删除不需要的 launch 方法

}