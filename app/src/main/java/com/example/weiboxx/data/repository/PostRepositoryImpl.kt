package com.example.weiboxx.data.repository

import android.content.Context
import android.util.Log
import com.example.weiboxx.data.model.Post
import com.example.weiboxx.database.dao.PostDao
import com.example.weiboxx.network.ApiService
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.*

class PostRepositoryImpl(
    private val apiService: ApiService,
    private val postDao: PostDao,
    private val context: Context
) : PostRepository {

    private var currentPage = 1
    private val postsCache = mutableListOf<Post>()

    // 移除虚拟数据相关方法，所有数据从网络和数据库获取

    override suspend fun getPosts(): List<Post> = withContext(Dispatchers.IO) {
        try {
            // 先获取本地数据
            val localPosts = postDao.getAllPosts().first()

            try {
                // 从网络获取最新数据
                val networkPosts = loadFromNetwork()
                // 筛选本地没有的新帖子
                val newPosts = networkPosts.filter { newPost ->
                    localPosts.none { it.id == newPost.id }
                }
                if (newPosts.isNotEmpty()) {
                    postDao.insertPosts(newPosts)
                }
            } catch (e: Exception) {
                Log.w("PostRepository", "网络更新失败: ${e.message}")
            }

            // 返回更新后的本地数据
            postDao.getAllPosts().first()
        } catch (e: Exception) {
            Log.e("PostRepository", "获取帖子失败: ${e.message}", e)
            emptyList() // 移除虚拟数据，返回空列表
        }
    }

    // 新增：按分类获取帖子
    override suspend fun getPostsByCategory(category: String): List<Post> = withContext(Dispatchers.IO) {
        try {
            // 1. 先尝试从网络获取该分类的帖子
            val response = apiService.getPostsByCategory(category, currentPage)
            if (response.isSuccessful) {
                val networkPosts = response.body() ?: emptyList()

                // 2. 保存到数据库
                postDao.insertPosts(networkPosts)

                // 3. 结合本地发布的帖子（保持本地帖子置顶）
                val localPosts = postDao.getLocalPosts().first()
                return@withContext localPosts + networkPosts
            } else {
                Log.e("PostRepository", "获取分类帖子失败: ${response.code()}")
                // 网络失败时返回本地数据
                val localPosts = postDao.getPostsByCategory(category).first()
                return@withContext localPosts
            }
        } catch (e: Exception) {
            Log.e("PostRepository", "获取分类帖子异常: ${e.message}", e)
            // 异常时返回本地数据
            val localPosts = postDao.getPostsByCategory(category).first()
            return@withContext localPosts
        }
    }

    private suspend fun loadFromNetwork(): List<Post> {
        try {
            val response = apiService.getPosts(currentPage)
            if (response.isSuccessful) {
                val posts = response.body() ?: emptyList()
                postDao.insertPosts(posts)
                return posts
            } else {
                throw Exception("网络请求失败: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e("PostRepository", "网络加载失败: ${e.message}", e)
            throw e
        }
    }

    // 新增：加载更多分类帖子
    suspend fun loadMoreCategoryPosts(category: String): List<Post> = withContext(Dispatchers.IO) {
        currentPage++
        try {
            val response = apiService.getPostsByCategory(category, currentPage)
            if (response.isSuccessful) {
                val posts = response.body() ?: emptyList()
                postDao.insertPosts(posts)
                return@withContext posts
            }
            emptyList()
        } catch (e: Exception) {
            Log.e("PostRepository", "加载更多分类帖子失败: ${e.message}", e)
            emptyList()
        }
    }

    // 刷新分类帖子
    suspend fun refreshCategoryPosts(category: String): List<Post> = withContext(Dispatchers.IO) {
        currentPage = 1
        try {
            val response = apiService.getPostsByCategory(category, currentPage)
            if (response.isSuccessful) {
                val networkPosts = response.body() ?: emptyList()

                // 保留本地发布的帖子
                val localPosts = postDao.getLocalPosts().first()

                // 合并数据
                val mergedPosts = localPosts + networkPosts

                // 更新数据库中该分类的帖子
                postDao.deleteCategoryPosts(category)
                postDao.insertPosts(mergedPosts)

                return@withContext mergedPosts
            }
            postDao.getPostsByCategory(category).first()
        } catch (e: Exception) {
            Log.e("PostRepository", "刷新分类帖子失败: ${e.message}", e)
            postDao.getPostsByCategory(category).first()
        }
    }

    override suspend fun likePost(postId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = apiService.likePost(postId)
            if (response.isSuccessful) {
                postDao.updateLikeStatus(postId, true, 1)
                true
            } else {
                // 即使网络失败也更新本地状态
                postDao.updateLikeStatus(postId, true, 1)
                true
            }
        } catch (e: Exception) {
            Log.e("PostRepository", "点赞失败: ${e.message}", e)
            try {
                postDao.updateLikeStatus(postId, true, 1)
                true
            } catch (dbE: Exception) {
                Log.e("PostRepository", "数据库更新失败: ${dbE.message}", dbE)
                false
            }
        }
    }

    override suspend fun sharePost(postId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val response = apiService.sharePost(postId)
            response.isSuccessful
        } catch (e: Exception) {
            Log.e("PostRepository", "分享失败: ${e.message}", e)
            false
        }
    }

    override suspend fun addPost(content: String, imageUrls: List<String>): Boolean = withContext(Dispatchers.IO) {
        try {
            val currentTime = System.currentTimeMillis()
            val postId = "local_$currentTime"
            val timeFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

            val newPost = Post(
                id = postId,
                username = "我",
                avatar = "",
                timestamp = timeFormat.format(Date(currentTime)),
                source = "手机客户端",
                content = content,
                imageUrls = imageUrls,
                likes = 0,
                comments = 0,
                shares = 0,
                isLiked = false,
                createdAt = currentTime
            )

            postDao.insertPost(newPost)

            // 尝试同步到服务器
            try {
                apiService.createPost(newPost)
            } catch (e: Exception) {
                Log.w("PostRepository", "同步到服务器失败: ${e.message}")
                // 可以在这里添加本地缓存，等待网络恢复后重试
            }

            true
        } catch (e: Exception) {
            Log.e("PostRepository", "发布带图帖子失败: ${e.message}", e)
            false
        }
    }

    override suspend fun addPost(content: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val currentTime = System.currentTimeMillis()
            val postId = "local_$currentTime"
            val timeFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

            val newPost = Post(
                id = postId,
                username = "我",
                avatar = "",
                timestamp = timeFormat.format(Date(currentTime)),
                source = "手机客户端",
                content = content,
                imageUrls = emptyList(),
                likes = 0,
                comments = 0,
                shares = 0,
                isLiked = false,
                createdAt = currentTime
            )

            postDao.insertPost(newPost)

            // 同步到服务器
            try {
                apiService.createPost(newPost)
            } catch (e: Exception) {
                Log.w("PostRepository", "同步到服务器失败: ${e.message}")
            }

            Log.d("PostRepository", "本地发布成功: $newPost")
            true
        } catch (e: Exception) {
            Log.e("PostRepository", "发布失败: ${e.message}", e)
            false
        }
    }

    override suspend fun addPost(content: String, postId: String): Boolean {
        try {
            Log.d("PostRepository", "开始发布帖子: $content")

            val currentTime = System.currentTimeMillis()
            val timeFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

            val newPost = Post(
                id = "local_$currentTime",
                username = "我",
                avatar = "",
                timestamp = timeFormat.format(Date(currentTime)),
                source = "桂林",
                content = content,
                likes = 0,
                comments = 0,
                shares = 0,
                isLiked = false,
                createdAt = currentTime
            )

            Log.d("PostRepository", "创建新帖子: $newPost")

            postDao.insertPost(newPost)
            Log.d("PostRepository", "成功插入数据库")

            // 同步到服务器
            try {
                apiService.createPost(newPost)
            } catch (e: Exception) {
                Log.w("PostRepository", "同步到服务器失败: ${e.message}")
            }

            return true

        } catch (e: Exception) {
            Log.e("PostRepository", "发布失败: ${e.message}", e)
            return false
        }
    }

    suspend fun loadMorePosts(): List<Post> = withContext(Dispatchers.IO) {
        currentPage++
        try {
            loadFromNetwork()
        } catch (e: Exception) {
            Log.e("PostRepository", "加载更多帖子失败: ${e.message}", e)
            emptyList()
        }
    }

    suspend fun refreshPosts(): List<Post> = withContext(Dispatchers.IO) {
        currentPage = 1
        try {
            val networkPosts = loadFromNetwork()

            // 获取本地帖子
            val localPosts = postDao.getAllPosts().first()

            // 保留本地发布的帖子
            val postsToKeep = localPosts.filter { it.id.startsWith("local_") }

            // 合并数据
            val mergedPosts = postsToKeep + networkPosts

            // 更新数据库
            postDao.deleteAll()
            postDao.insertPosts(mergedPosts)

            mergedPosts
        } catch (e: Exception) {
            Log.e("PostRepository", "刷新帖子失败: ${e.message}", e)
            postDao.getAllPosts().first()
        }
    }
    override suspend fun getLocalPosts(): List<Post> = withContext(Dispatchers.IO) {
        postDao.getLocalPosts().first() // 依赖 PostDao 中已定义的 getLocalPosts()
    }
}