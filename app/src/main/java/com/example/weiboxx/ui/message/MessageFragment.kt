package com.example.weiboxx.ui.message

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import androidx.viewpager2.widget.ViewPager2
import com.example.weiboxx.R
import com.example.weiboxx.ui.message.adapter.MessagePagerAdapter

class MessageFragment : Fragment() {
    private lateinit var viewPager: ViewPager2

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_message, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewPager = view.findViewById(R.id.view_pager)
        viewPager.adapter = MessagePagerAdapter(this)

        // tabs 切换（简单处理）
        val tvDynamics = view.findViewById<android.widget.TextView>(R.id.tv_dynamics)
        val tvMessages = view.findViewById<android.widget.TextView>(R.id.tv_messages)
        val indicatorDynamics = view.findViewById<View>(R.id.indicator_dynamics)
        val indicatorMessages = view.findViewById<View>(R.id.indicator_messages)

        tvDynamics.setOnClickListener {
            viewPager.currentItem = 0
            indicatorDynamics.setBackgroundColor(0xFFFF6600.toInt())
            indicatorMessages.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
        tvMessages.setOnClickListener {
            viewPager.currentItem = 1
            indicatorMessages.setBackgroundColor(0xFFFF6600.toInt())
            indicatorDynamics.setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                if (position == 0) {
                    indicatorDynamics.setBackgroundColor(0xFFFF6600.toInt())
                    indicatorMessages.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                } else {
                    indicatorMessages.setBackgroundColor(0xFFFF6600.toInt())
                    indicatorDynamics.setBackgroundColor(android.graphics.Color.TRANSPARENT)
                }
            }
        })
    }
}