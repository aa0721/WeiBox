package com.example.weiboxx.ui.post

import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.weiboxx.R
import com.example.weiboxx.data.repository.PostRepositoryImpl
import com.example.weiboxx.database.AppDatabase
import com.example.weiboxx.network.ApiService
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class WritePostActivity : AppCompatActivity() {

    private lateinit var etPostContent: EditText
    private lateinit var btnPublish: TextView
    private lateinit var ivBack: ImageView
    private lateinit var btnSelectImage: Button
    private val selectedImages = mutableListOf<String>()
    private val pickImages = registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            selectedImages.clear()
            selectedImages.addAll(uris.map { it.toString() })
            Toast.makeText(this, "已选择 ${uris.size} 张图片", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_write_post)

        initViews()
        setupListeners()

        // 如果来自“相册”，自动拉起多选图片
        if (intent.getBooleanExtra("auto_pick_images", false)) {
            pickImages.launch("image/*")
        }
    }

    private fun initViews() {
        etPostContent = findViewById(R.id.et_post_content)
        btnPublish = findViewById(R.id.btn_publish)
        ivBack = findViewById(R.id.iv_back)
        btnSelectImage = findViewById(R.id.btn_select_image)
    }

    private fun setupListeners() {
        ivBack.setOnClickListener { finish() }

        btnPublish.setOnClickListener {
            val content = etPostContent.text.toString().trim()
            if (content.isEmpty()) {
                Toast.makeText(this, "请输入内容", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val apiService = Retrofit.Builder()
                .baseUrl("https://api.example.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)

            val postDao = AppDatabase.getDatabase(this).postDao()
            val repository = PostRepositoryImpl(apiService, postDao, this)

            lifecycleScope.launch {
                val success = if (selectedImages.isEmpty()) {
                    repository.addPost(content)
                } else {
                    repository.addPost(content, selectedImages)
                }
                if (success) {
                    Toast.makeText(this@WritePostActivity, "发布成功", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@WritePostActivity, "发布失败", Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnSelectImage.setOnClickListener {
            pickImages.launch("image/*")
        }
    }
}
