package com.example.weiboxx.ui

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import androidx.viewpager2.widget.ViewPager2
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

import com.example.weiboxx.R
import com.example.weiboxx.data.repository.PostRepositoryImpl
import com.example.weiboxx.database.AppDatabase
import com.example.weiboxx.network.ApiService
import com.example.weiboxx.ui.home.FollowFragment
import com.example.weiboxx.ui.home.PostListFragment
import com.example.weiboxx.ui.home.ViewPagerAdapter
import com.example.weiboxx.ui.home.RecommendFragment

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var viewPager: ViewPager2

    // 底部导航相关
    private lateinit var navHome: ImageView
    private lateinit var navPlay: ImageView
    private lateinit var navSearch: ImageView
    private lateinit var navMail: ImageView
    private lateinit var navPerson: ImageView
    private var currentNavIndex = 0 // 当前选中的导航索引，默认首页

    // 标签词条相关（已移动到 RecommendFragment）

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViewModel()
        initViews()
        setupTopNavigation()
        setupBottomNavigation()
        // 标签导航已迁移至 RecommendFragment
        observeViewModel()
        signin()
    }

    private fun initViewModel() {
        val apiService = Retrofit.Builder()
            .baseUrl("https://api.example.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        val postDao = Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "weibo.db"
        ).build().postDao()

        val repository = PostRepositoryImpl(apiService, postDao, this)
        val factory = MainViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[MainViewModel::class.java]
    }

    private fun initViews() {
        viewPager = findViewById(R.id.viewPager)

        // 初始化底部导航视图
        navHome = findViewById(R.id.iv_nav_home)
        navPlay = findViewById(R.id.iv_nav_play)
        navSearch = findViewById(R.id.iv_nav_search)
        navMail = findViewById(R.id.iv_nav_mail)
        navPerson = findViewById(R.id.iv_nav_person)

        // 顶部“推荐/关注”两页
        val fragments = listOf(
            RecommendFragment(),
            FollowFragment()
        )
        viewPager.adapter = ViewPagerAdapter(this, fragments)

        // 绑定 iv_add 弹出菜单
        findViewById<ImageView>(R.id.iv_add).setOnClickListener { anchor ->
            showPublishPopup(anchor)
        }
    }

    private fun setupTopNavigation() {
        // 设置顶部导航点击事件
        findViewById<TextView>(R.id.tv_recommend).setOnClickListener {
            viewPager.currentItem = 0
            updateTopNavigation(0)
        }

        findViewById<TextView>(R.id.tv_follow).setOnClickListener {
            viewPager.currentItem = 1
            updateTopNavigation(1)
        }

        // 设置ViewPager页面变化监听
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updateTopNavigation(position)
            }
        })
    }

    private fun setupBottomNavigation() {
        // 设置底部导航点击事件
        navHome.setOnClickListener { selectBottomNavItem(0) }
        navPlay.setOnClickListener { selectBottomNavItem(1) }
        navSearch.setOnClickListener { selectBottomNavItem(2) }
        navMail.setOnClickListener { selectBottomNavItem(3) }
        navPerson.setOnClickListener { selectBottomNavItem(4) }

        // 默认选中首页
        selectBottomNavItem(0)
    }

    // 标签导航与视觉更新已迁移到 RecommendFragment

    private fun signin(){
        val signInButton: ImageView = findViewById(R.id.iv_home) // 红包图标
        signInButton.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
        }
    }

    private fun selectBottomNavItem(index: Int) {
        if (currentNavIndex == index) return // 如果点击的是当前选中项，不做处理

        currentNavIndex = index
        updateBottomNavigationUI()

        // 根据选中的导航项执行对应操作
        when (index) {
            0 -> {
                // 首页 - 显示主要内容
                Toast.makeText(this, "首页", Toast.LENGTH_SHORT).show()
                // 显示 ViewPager，隐藏发现容器
                val container = findViewById<View>(R.id.fragment_container)
                val vp = findViewById<View>(R.id.viewPager)
                val toolbar = findViewById<View>(R.id.toolbar)
                container.visibility = View.GONE
                vp.visibility = View.VISIBLE
                toolbar?.visibility = View.VISIBLE
            }
            1 -> {
                // 视频/播放
                Toast.makeText(this, "视频", Toast.LENGTH_SHORT).show()
                // TODO: 启动视频页面或Fragment
            }
            2 -> {
                // 搜索/发现
                Toast.makeText(this, "发现", Toast.LENGTH_SHORT).show()
                val container = findViewById<View>(R.id.fragment_container)
                val vp = findViewById<View>(R.id.viewPager)
                val toolbar = findViewById<View>(R.id.toolbar)
                vp.visibility = View.GONE
                container.visibility = View.VISIBLE
                toolbar?.visibility = View.GONE
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, com.example.weiboxx.ui.discover.DiscoverFragment())
                    .commit()
            }
            3 -> {
                // 消息：显示 MessageFragment
                val container = findViewById<View>(R.id.fragment_container)
                val vp = findViewById<View>(R.id.viewPager)
                vp.visibility = View.GONE
                container.visibility = View.VISIBLE
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, com.example.weiboxx.ui.message.MessageFragment())
                    .commit()
            }
            4 -> {
                // 个人中心：显示 PersonalCenterFragment
                val container = findViewById<View>(R.id.fragment_container)
                val vp = findViewById<View>(R.id.viewPager)
                vp.visibility = View.GONE
                container.visibility = View.VISIBLE
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, com.example.weiboxx.ui.profile.PersonalCenterFragment())
                    .commit()
            }
        }
    }

    private fun updateBottomNavigationUI() {
        val navItems = arrayOf(navHome, navPlay, navSearch, navMail, navPerson)

        for (i in navItems.indices) {
            if (i == currentNavIndex) {
                // 选中状态：黑色
                navItems[i].setColorFilter(ContextCompat.getColor(this, android.R.color.black))
                navItems[i].tag = "selected"
            } else {
                // 未选中状态：灰色
                navItems[i].setColorFilter(ContextCompat.getColor(this, android.R.color.darker_gray))
                navItems[i].tag = "unselected"
            }
        }
    }

    private fun updateTopNavigation(position: Int) {
        val tvRecommend = findViewById<TextView>(R.id.tv_recommend)
        val tvFollow = findViewById<TextView>(R.id.tv_follow)

        // 同步顶部“推荐/关注”与底部标签页第 0 页（热门）视为“推荐”
        when (position) {
            0 -> {
                tvRecommend.setTextColor(ContextCompat.getColor(this, android.R.color.black))
                tvRecommend.textSize = 18f
                tvRecommend.paint.isFakeBoldText = true

                tvFollow.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
                tvFollow.textSize = 18f
                tvFollow.paint.isFakeBoldText = false
            }
            else -> {
                tvFollow.setTextColor(ContextCompat.getColor(this, android.R.color.black))
                tvFollow.textSize = 18f
                tvFollow.paint.isFakeBoldText = true

                tvRecommend.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
                tvRecommend.textSize = 18f
                tvRecommend.paint.isFakeBoldText = false
            }
        }
    }

    private fun showPublishPopup(anchor: View) {
        val contentView = LayoutInflater.from(this).inflate(R.layout.popup_publish_menu, null)
        val popupWindow = PopupWindow(
            contentView,
            resources.getDimensionPixelSize(R.dimen.popup_width_default),
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )
        popupWindow.isOutsideTouchable = true
        popupWindow.elevation = 8f

        // 写微博
        contentView.findViewById<View>(R.id.ll_write_weibo)?.setOnClickListener {
            startActivity(Intent(this, com.example.weiboxx.ui.post.WritePostActivity::class.java))
            popupWindow.dismiss()
        }

        // 签到/点评 -> 跳转签到页面
        contentView.findViewById<View>(R.id.ll_check_in)?.setOnClickListener {
            startActivity(Intent(this, SignInActivity::class.java))
            popupWindow.dismiss()
        }

        // 相册 -> 发图片（进入发布页并自动打开图片选择）
        contentView.findViewById<View>(R.id.ll_album)?.setOnClickListener {
            val intent = Intent(this, com.example.weiboxx.ui.post.WritePostActivity::class.java)
            intent.putExtra("auto_pick_images", true)
            startActivity(intent)
            popupWindow.dismiss()
        }

        // 直播 -> 跳转直播界面
        contentView.findViewById<View>(R.id.ll_live)?.setOnClickListener {
            startActivity(Intent(this, com.example.weiboxx.ui.live.LiveStreamActivity::class.java))
            popupWindow.dismiss()
        }

        // 显示在锚点下方靠右
        popupWindow.showAsDropDown(anchor, 0, 12, Gravity.END)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                // 处理状态更新
            }
        }
    }

    // 可选：添加返回键处理，防止意外退出
    override fun onBackPressed() {
        if (currentNavIndex != 0) {
            // 如果不在首页，返回首页
            selectBottomNavItem(0)
        } else {
            // 在首页则正常退出
            super.onBackPressed()
        }
    }
}