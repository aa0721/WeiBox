package com.example.weiboxx.ui.login.EmailcodeLogin

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// 新增：Retrofit单例类（单独放在一个文件中，或在当前类外部）
object RetrofitClient {
    private const val BASE_URL = "http://117.72.48.167:8848/"

    // 全局唯一的Retrofit实例
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 提供AuthService实例
    val authService: EmailCodeActivity.AuthService by lazy {
        retrofit.create(EmailCodeActivity.AuthService::class.java)
    }
}