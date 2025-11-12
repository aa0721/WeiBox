package com.example.weiboxx.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.weiboxx.R

class RecommendFragment : Fragment() {

    private lateinit var categoryPager: ViewPager2
    private lateinit var tvHot: TextView
    private lateinit var tvCity: TextView
    private lateinit var tvRealtime: TextView
    private lateinit var tvRank: TextView
    private lateinit var tvVideo: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_recommend, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        categoryPager = view.findViewById(R.id.categoryPager)

        tvHot = view.findViewById(R.id.tv_hot)
        tvCity = view.findViewById(R.id.tv_city)
        tvRealtime = view.findViewById(R.id.tv_realtime)
        tvRank = view.findViewById(R.id.tv_rank)
        tvVideo = view.findViewById(R.id.tv_video)

        val fragments = listOf(
            CategoryPageFragment.newInstance(com.example.weiboxx.ui.category.CategoryActivity.CATEGORY_HOT),
            CategoryPageFragment.newInstance(com.example.weiboxx.ui.category.CategoryActivity.CATEGORY_CITY),
            CategoryPageFragment.newInstance(com.example.weiboxx.ui.category.CategoryActivity.CATEGORY_REALTIME),
            CategoryPageFragment.newInstance(com.example.weiboxx.ui.category.CategoryActivity.CATEGORY_RANK),
            CategoryPageFragment.newInstance(com.example.weiboxx.ui.category.CategoryActivity.CATEGORY_VIDEO)
        )
        categoryPager.adapter = ViewPagerAdapter(requireActivity(), fragments)

        tvHot.setOnClickListener { selectTab(0) }
        tvCity.setOnClickListener { selectTab(1) }
        tvRealtime.setOnClickListener { selectTab(2) }
        tvRank.setOnClickListener { selectTab(3) }
        tvVideo.setOnClickListener { selectTab(4) }

        categoryPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                when (position) {
                    0 -> updateTagSelection(tvHot)
                    1 -> updateTagSelection(tvCity)
                    2 -> updateTagSelection(tvRealtime)
                    3 -> updateTagSelection(tvRank)
                    4 -> updateTagSelection(tvVideo)
                }
            }
        })

        updateTagSelection(tvHot)
    }

    private fun selectTab(index: Int) {
        categoryPager.currentItem = index
        when (index) {
            0 -> updateTagSelection(tvHot)
            1 -> updateTagSelection(tvCity)
            2 -> updateTagSelection(tvRealtime)
            3 -> updateTagSelection(tvRank)
            4 -> updateTagSelection(tvVideo)
        }
    }

    private fun updateTagSelection(selectedTag: TextView) {
        val ctx = requireContext()
        val allTags = arrayOf(tvHot, tvCity, tvRealtime, tvRank, tvVideo)
        for (tag in allTags) {
            if (tag == selectedTag) {
                tag.setTextColor(ContextCompat.getColor(ctx, android.R.color.black))
                tag.textSize = 16f
                tag.paint.isFakeBoldText = true
            } else {
                tag.setTextColor(ContextCompat.getColor(ctx, android.R.color.darker_gray))
                tag.textSize = 16f
                tag.paint.isFakeBoldText = false
            }
        }
    }
}


