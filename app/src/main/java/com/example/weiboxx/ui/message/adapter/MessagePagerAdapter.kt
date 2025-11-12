package com.example.weiboxx.ui.message.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.weiboxx.ui.message.pages.DynamicListFragment
import com.example.weiboxx.ui.message.pages.MessageListFragment

class MessagePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 2
    override fun createFragment(position: Int): Fragment =
        if (position == 0) DynamicListFragment() else MessageListFragment()
}




