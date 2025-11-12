package com.example.weiboxx.ui.message.pages

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.weiboxx.R

class DynamicListFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // 创建一个简单的布局包含 RecyclerView
        val layout = android.widget.LinearLayout(requireContext())
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        
        val recyclerView = RecyclerView(requireContext())
        recyclerView.id = R.id.recyclerView
        recyclerView.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        recyclerView.setPadding(12, 12, 12, 12)
        recyclerView.clipToPadding = false
        
        layout.addView(recyclerView)
        return layout
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val rv = view.findViewById<RecyclerView>(R.id.recyclerView)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = SimpleTextAdapter(
            listOf(
                "用户A 刚刚发布了动态：今天天气真好！",
                "用户B 点赞了你的照片",
                "用户C 评论：加油，期待你的作品",
                "用户D 分享了你的帖子",
                "用户E 关注了你",
                "用户F 发布了 3 张新照片"
            )
        )
    }

    private class SimpleTextAdapter(private val items: List<String>) : RecyclerView.Adapter<SimpleTextAdapter.VH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val v = LayoutInflater.from(parent.context).inflate(R.layout.item_dynamic, parent, false)
            return VH(v)
        }
        override fun getItemCount(): Int = items.size
        override fun onBindViewHolder(holder: VH, position: Int) {
            holder.bind(items[position])
        }
        class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val user: TextView = itemView.findViewById(R.id.tv_username)
            private val time: TextView = itemView.findViewById(R.id.tv_time)
            private val content: TextView = itemView.findViewById(R.id.tv_content)
            fun bind(text: String) {
                user.text = "好友动态"
                time.text = "刚刚"
                content.text = text
            }
        }
    }
}


