package com.example.weiboxx.ui.category

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weiboxx.data.model.Post
import com.example.weiboxx.data.repository.PostRepositoryImpl
import com.example.weiboxx.ui.MainUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CategoryViewModel(private val repository: PostRepositoryImpl) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun loadCategoryPosts(category: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val posts = getCategoryPostsSuspend(category)
                _uiState.value = _uiState.value.copy(
                    posts = posts,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                Log.e("CategoryViewModel", "Failed to load category posts: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }

    fun refreshCategoryPosts(category: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            try {
                val posts = getCategoryPostsSuspend(category)
                _uiState.value = _uiState.value.copy(
                    posts = posts,
                    isRefreshing = false,
                    error = null
                )
            } catch (e: Exception) {
                Log.e("CategoryViewModel", "Failed to refresh category posts: ${e.message}", e)
                _uiState.value = _uiState.value.copy(
                    isRefreshing = false,
                    error = e.message
                )
            }
        }
    }

    fun likePost(postId: String) {
        viewModelScope.launch {
            try {
                val success = repository.likePost(postId)
                if (success) {
                    val updatedPosts = _uiState.value.posts.map { post ->
                        if (post.id == postId) {
                            post.copy(likes = post.likes + 1, isLiked = true)
                        } else {
                            post
                        }
                    }
                    _uiState.value = _uiState.value.copy(posts = updatedPosts)
                }
            } catch (e: Exception) {
                Log.e("CategoryViewModel", "Failed to like post: ${e.message}", e)
            }
        }
    }

    fun sharePost(postId: String) {
        viewModelScope.launch {
            try {
                repository.sharePost(postId)
            } catch (e: Exception) {
                Log.e("CategoryViewModel", "Failed to share post: ${e.message}", e)
            }
        }
    }

    // 核心修改：所有分类均通过仓库调用API获取数据
    private suspend fun getCategoryPostsSuspend(category: String): List<Post> {
        // 1. 先从仓库获取对应分类的网络数据
        val networkPosts = repository.getPostsByCategory(category)
        // 2. 获取本地发布的帖子（保留本地发布内容置顶逻辑）
        val localPosts = repository.getLocalPosts().filter { it.id.startsWith("local_") }
        // 3. 合并数据（本地帖子置顶 + 网络数据）
        return localPosts + networkPosts
    }

    // 移除所有原有的虚拟数据生成方法（getHotPosts、getCityPosts等）
}