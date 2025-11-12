package com.example.weiboxx.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.weiboxx.R
import com.example.weiboxx.data.repository.PostRepositoryImpl
import com.example.weiboxx.database.AppDatabase
import com.example.weiboxx.network.ApiService
import com.example.weiboxx.ui.category.CategoryActivity
import com.example.weiboxx.ui.category.CategoryViewModel
import com.example.weiboxx.ui.category.CategoryViewModelFactory
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class CategoryPageFragment : Fragment() {

    companion object {
        private const val ARG_CATEGORY = "arg_category"
        fun newInstance(category: String): CategoryPageFragment {
            val f = CategoryPageFragment()
            f.arguments = Bundle().apply { putString(ARG_CATEGORY, category) }
            return f
        }
    }

    private lateinit var viewModel: CategoryViewModel
    private lateinit var recyclerView: RecyclerView
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var adapter: PostAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_post_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        swipeRefresh = view.findViewById(R.id.swipeRefresh)

        adapter = PostAdapter { postId, action ->
            when (action) {
                "like" -> viewModel.likePost(postId)
                "share" -> viewModel.sharePost(postId)
                "comment" -> Toast.makeText(requireContext(), "评论功能开发中", Toast.LENGTH_SHORT).show()
            }
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        recyclerView.itemAnimator = DefaultItemAnimator()

        val apiService = Retrofit.Builder()
            .baseUrl("https://api.example.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        val postDao = AppDatabase.getDatabase(requireContext()).postDao()
        val repository = PostRepositoryImpl(apiService, postDao, requireContext())
        viewModel = ViewModelProvider(this, CategoryViewModelFactory(repository))[CategoryViewModel::class.java]

        val category = arguments?.getString(ARG_CATEGORY) ?: CategoryActivity.CATEGORY_HOT

        swipeRefresh.setOnRefreshListener {
            viewModel.refreshCategoryPosts(category)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                adapter.submitList(state.posts.toList())
                swipeRefresh.isRefreshing = state.isRefreshing
            }
        }

        viewModel.loadCategoryPosts(category)
    }

    override fun onResume() {
        super.onResume()
        val category = arguments?.getString(ARG_CATEGORY) ?: CategoryActivity.CATEGORY_HOT
        viewModel.refreshCategoryPosts(category)
    }
}


