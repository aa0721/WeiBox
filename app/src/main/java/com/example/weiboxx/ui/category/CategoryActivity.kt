package com.example.weiboxx.ui.category

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.weiboxx.R
import com.example.weiboxx.data.repository.PostRepositoryImpl
import com.example.weiboxx.database.AppDatabase
import com.example.weiboxx.network.ApiService
import com.example.weiboxx.ui.home.PostAction
import com.example.weiboxx.ui.home.PostAdapter
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CategoryActivity : AppCompatActivity() {

    private lateinit var viewModel: CategoryViewModel
    private lateinit var postAdapter: PostAdapter
    private lateinit var recyclerView: RecyclerView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var tvTitle: TextView

    companion object {
        const val EXTRA_CATEGORY = "extra_category"
        const val CATEGORY_HOT = "热门"
        const val CATEGORY_CITY = "同城"
        const val CATEGORY_REALTIME = "实时"
        const val CATEGORY_RANK = "榜单"
        const val CATEGORY_VIDEO = "视频"
        const val CATEGORY_GAME = "游戏"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_category)

        val category = intent.getStringExtra(EXTRA_CATEGORY) ?: CATEGORY_HOT

        initViews(category)
        initViewModel()
        setupRecyclerView()
        observeViewModel()

        // 加载对应分类的数据
        viewModel.loadCategoryPosts(category)
    }

    private fun initViews(category: String) {
        tvTitle = findViewById(R.id.tv_title)
        recyclerView = findViewById(R.id.recycler_view)
        swipeRefresh = findViewById(R.id.swipe_refresh)

        tvTitle.text = category

        // 设置返回按钮
        findViewById<TextView>(R.id.tv_back).setOnClickListener {
            finish()
        }

        // 设置下拉刷新
        swipeRefresh.setOnRefreshListener {
            viewModel.refreshCategoryPosts(category)
        }
    }

    private fun initViewModel() {
        val apiService = Retrofit.Builder()
            .baseUrl("https://api.example.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        val postDao = AppDatabase.getDatabase(this).postDao()
        val repository = PostRepositoryImpl(apiService, postDao, this)
        val factory = CategoryViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[CategoryViewModel::class.java]
    }

    private fun setupRecyclerView() {
        postAdapter = PostAdapter(
            onItemAction = { postId, action -> // Here, 'action' is a String
                when (action) {
                    "LIKE" -> viewModel.likePost(postId)
                    "COMMENT" -> { /* TODO: Implement comment functionality */ }
                    "SHARE" -> viewModel.sharePost(postId)
                }
            }
        )

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@CategoryActivity)
            adapter = postAdapter
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                swipeRefresh.isRefreshing = state.isRefreshing
                postAdapter.submitList(state.posts)

                state.error?.let { error ->
                    // 显示错误信息
                    // Toast.makeText(this@CategoryActivity, error, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}