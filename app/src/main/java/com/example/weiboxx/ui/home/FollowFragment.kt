package com.example.weiboxx.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.weiboxx.R
import com.example.weiboxx.data.model.Post

class FollowFragment : Fragment() {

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

        // 初始化适配器，保留基本交互提示
        adapter = PostAdapter { _, action ->
            when (action) {
                "like" -> Toast.makeText(requireContext(), "点赞", Toast.LENGTH_SHORT).show()
                "share" -> Toast.makeText(requireContext(), "分享", Toast.LENGTH_SHORT).show()
            }
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
        recyclerView.itemAnimator = DefaultItemAnimator()

        // 下拉刷新仅清空状态（后续可接入API请求）
        swipeRefresh.setOnRefreshListener {
            swipeRefresh.isRefreshing = false
        }

        // 初始加载：删除虚拟数据，显示空列表（后续替换为API请求）
        bindFollowData()
    }

    // 删除所有虚拟数据，暂时返回空列表
    private fun bindFollowData() {
        adapter.submitList(emptyList()) // 清空列表，后续从API获取数据后替换此处
    }
}