package com.example.weiboxx.ui.login.EmailcodeLogin

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.InputFilter
import android.text.Spanned
import android.text.TextWatcher
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.weiboxx.R
import com.example.weiboxx.databinding.EmailCodeLoginBinding
import com.example.weiboxx.ui.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.http.GET
import retrofit2.http.Query

class EmailCodeActivity : AppCompatActivity() {

    private lateinit var binding: EmailCodeLoginBinding

    private var countDownTimer: CountDownTimer? = null
    // 标记是否正在请求（防止重复点击）
    private var isSendingCode = false  // 发送验证码请求标记
    private var isLoggingIn = false    // 登录请求标记
    private val BASE_URL = "http://117.72.48.167:8848/"
    private val authService by lazy {
        RetrofitClient.authService
    }

    private class AlphaNumericInputFilter : InputFilter {
        // 定义允许的字符正则（大小写字母 + 数字）
        private val allowedCharRegex = Regex("[a-zA-Z0-9]")

        override fun filter(
            source: CharSequence?,  // 新输入的字符
            start: Int,             // 新输入字符的起始位置
            end: Int,               // 新输入字符的结束位置
            dest: Spanned?,         // 输入框中已有的内容
            dstart: Int,            // 新字符插入的起始位置
            dend: Int               // 新字符插入的结束位置
        ): CharSequence? {
            // 遍历新输入的字符，过滤不允许的字符
            source?.forEachIndexed { index, char ->
                if (!allowedCharRegex.matches(char.toString())) {
                    // 返回合法字符的子序列（过滤掉非法字符）
                    return source.subSequence(start, start + index)
                }
            }
            // 所有字符合法，允许输入
            return null
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = EmailCodeLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnSendRequest.isEnabled = false
        binding.btnLogin.isEnabled = false
        setupListeners()
    }

    /**
     * 设置输入框和按钮的监听事件
     */
    private fun setupListeners() {
        // 邮箱输入监听：实时校验格式，更新按钮状态
        binding.emailEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                updateButtonStates()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        binding.codeEditText.apply {
            // 同时设置两个过滤器：字符类型过滤 + 最大长度6位
            filters = arrayOf(
                AlphaNumericInputFilter(),  // 仅允许字母+数字
                InputFilter.LengthFilter(6) // 限制最大输入长度（与后端验证码长度保持一致）
            )
        }

        // 验证码输入监听：输入6位后更新登录按钮状态
        binding.codeEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                updateButtonStates()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // 发送验证码按钮点击事件
        binding.btnSendRequest.setOnClickListener {
            if (isSendingCode) return@setOnClickListener  // 防止重复发送

            val email = binding.emailEditText.text.toString().trim()
            if (isEmailValid(email)) {
                sendVerificationCode(email)  // 调用发送验证码接口
            } else {
                Toast.makeText(this, "请输入正确的邮箱格式", Toast.LENGTH_SHORT).show()
            }
        }

        // 登录按钮点击事件
        binding.btnLogin.setOnClickListener {
            if (isLoggingIn) return@setOnClickListener  // 防止重复登录

            val email = binding.emailEditText.text.toString().trim()
            val code = binding.codeEditText.text.toString().trim()

            // 校验输入合法性
            if (!isEmailValid(email)) {
                Toast.makeText(this, "请输入正确的邮箱", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            // 调用校验验证码并登录接口
            verifyCodeAndLogin(email, code)
        }
    }

    /**
     * 更新按钮状态：
     * - 发送按钮：邮箱合法且不在发送中时启用
     * - 登录按钮：邮箱合法、验证码4位且不在登录中时启用
     */
    private fun updateButtonStates() {
        val email = binding.emailEditText.text.toString().trim()
        val code = binding.codeEditText.text.toString().trim()
        val emailValid = isEmailValid(email)
        val codeValid = code.length == 6

        // 更新发送按钮状态
        binding.btnSendRequest.isEnabled = emailValid && !isSendingCode
        // 更新登录按钮状态
        binding.btnLogin.isEnabled = emailValid && codeValid && !isLoggingIn
    }

    /**
     * 校验邮箱格式（正则匹配）
     */
    private fun isEmailValid(email: String): Boolean {
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")
        return email.isNotEmpty() && email.matches(emailRegex)
    }

    /**
     * 发送验证码（调用后端 get-code 接口）
     */
    private fun sendVerificationCode(email: String) {
        // 更新状态：发送中
        isSendingCode = true
        binding.btnSendRequest.text = "发送中..."
        binding.btnSendRequest.isEnabled = false

        // 协程发起网络请求（IO线程，避免阻塞主线程）
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 调用后端发送验证码接口
                val response = authService.sendCode(email)
                // 打印请求信息
                val requestUrl = "${BASE_URL}api/v1/common/get-code?email=$email"  // 拼接完整请求URL
                Log.d("RetrofitRequest", "发送验证码请求：")  // 日志标签（便于筛选）
                Log.d("RetrofitRequest", "URL: $requestUrl")  // 打印完整URL
                Log.d("RetrofitRequest", "参数: email=$email")  // 打印请求参数

                Log.d("response",response.toString())

                // 打印响应参数（新增部分）
                Log.d("RetrofitResponse", "发送验证码响应：")
                Log.d("RetrofitResponse", "success: ${response.code}")  // 响应状态（成功/失败）
                Log.d("RetrofitResponse", "message: ${response.message}")  // 后端提示信息

                // 主线程处理结果
                withContext(Dispatchers.Main) {
                    isSendingCode = false  // 重置发送状态
                    if (response.code == 0) {
                        // 发送成功逻辑（原逻辑不变）
                        Toast.makeText(this@EmailCodeActivity, "验证码已发送至 $email", Toast.LENGTH_SHORT).show()
                        startCountDown()
                    } else {
                        // 发送失败：兜底处理空 message
                        val tipMsg = if (response.message.isNullOrEmpty()) {
                            "发送失败，请重试"
                        } else {
                            response.message
                        }
                        binding.btnSendRequest.text = "发送中"
                        updateButtonStates()  // 重新启用按钮（邮箱合法时）
                        Toast.makeText(this@EmailCodeActivity, tipMsg, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                // 异常处理（网络错误、服务器错误等）
                withContext(Dispatchers.Main) {
                    isSendingCode = false
                    binding.btnSendRequest.text = "发送中"
                    updateButtonStates()

                    val errorMsg = when (e) {
                        is java.io.IOException -> "网络异常，请检查连接"
                        is retrofit2.HttpException -> "服务器错误：${e.code()}"
                        else -> "发送失败：${e.message ?: "未知错误"}"
                    }
                    Toast.makeText(this@EmailCodeActivity, errorMsg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * 启动60秒倒计时（防止频繁发送验证码）
     */
    private fun startCountDown() {
        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                binding.btnSendRequest.text = "${seconds}秒后重发"
                binding.btnSendRequest.isEnabled = false  // 倒计时期间禁用
            }

            override fun onFinish() {
                // 倒计时结束：恢复按钮状态
                binding.btnSendRequest.text = "发送"
                updateButtonStates()  // 邮箱合法时重新启用
            }
        }.start()
    }

    /**
     * 校验验证码并登录（调用后端 code-check 接口）
     */
    private fun verifyCodeAndLogin(email: String, code: String) {
        // 更新状态：登录中
        isLoggingIn = true
        binding.btnLogin.text = "登录中..."
        binding.btnLogin.isEnabled = false

        // 协程发起网络请求（IO线程）
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // 打印请求信息（可选：也可添加校验请求的URL和参数）
                val requestUrl = "${BASE_URL}api/v1/common/code-check?email=$email&code=$code"
                Log.d("RetrofitRequest", "校验验证码请求：")
                Log.d("RetrofitRequest", "URL: $requestUrl")
                Log.d("RetrofitRequest", "参数: email=$email, code=$code")
                // 调用后端校验验证码接口
                val response = authService.verifyCode(email, code)

                // 打印响应参数
                Log.d("RetrofitResponse", "校验验证码响应：")
                Log.d("RetrofitResponse", "success: ${response.code}")  // 校验状态（成功/失败）
                Log.d("RetrofitResponse", "message: ${response.message}")  // 后端提示信息
                // 打印data中的数据（需判断是否为null，避免空指针）
                if (response.data != null) {
                    Log.d("RetrofitResponse", "data.token: ${response.data.token}")  // 登录凭证
                    Log.d("RetrofitResponse", "data.userId: ${response.data.userId}")  // 用户ID
                } else {
                    Log.d("RetrofitResponse", "data: null（校验失败或无数据）")
                }

                // 主线程处理结果
                withContext(Dispatchers.Main) {
                    isLoggingIn = false  // 重置登录状态
                    binding.btnLogin.text = "登录"  // 恢复按钮文字

                    if (response.code == 0) {
                        handleLoginSuccess(response.data)
                        val intent = Intent(this@EmailCodeActivity, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                        startActivity(intent)
                        finish()

                    } else {
                        // 校验失败：兜底处理空 message
                        val loginTipMsg = if (response.message.isNullOrEmpty()) {
                            "登录失败，请重试"
                        } else {
                            response.message
                        }
                        updateButtonStates()
                        Toast.makeText(this@EmailCodeActivity, loginTipMsg, Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                // 异常处理
                withContext(Dispatchers.Main) {
                    isLoggingIn = false
                    binding.btnLogin.text = "登录"
                    updateButtonStates()

                    val errorMsg = when (e) {
                        is java.io.IOException -> "网络异常，请检查连接"
                        is retrofit2.HttpException -> "服务器错误：${e.code()}"
                        else -> "登录失败：${e.message ?: "未知错误"}"
                    }
                    Toast.makeText(this@EmailCodeActivity, errorMsg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    /**
     * 登录成功处理：保存Token，跳转主页面
     */
    private fun handleLoginSuccess(data: VerifyData?) {
        data?.let {
            // 保存Token和用户ID到本地（使用SharedPreferences）
            getSharedPreferences("user_info", Context.MODE_PRIVATE).edit()
                .putString("token", it.token)
                .putString("userId", it.userId)
                .apply()

            Toast.makeText(this, "登录成功！", Toast.LENGTH_SHORT).show()
            // 跳转到主界面并关闭当前登录页
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        } ?: run {
            Toast.makeText(this, "登录失败，数据异常", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }

    /**
     * 后端接口定义（与后端保持一致）
     */
    interface AuthService {
        // 发送验证码接口（get-code）
        @GET("/api/v1/common/get-code")
        suspend fun sendCode(@Query("email") email: String): CodeResponse

        // 校验验证码接口（code-check）
        @GET("/api/v1/common/code-check")
        suspend fun verifyCode(
            @Query("email") email: String,
            @Query("code") code: String
        ): VerifyResponse
    }

    /**
     * 发送验证码的响应实体类
     */
    data class CodeResponse(
        val code: Int,  // 发送是否成功
        val message: String    // 提示信息（如“验证码已发送”或“邮箱不存在”）
    )

    /**
     * 校验验证码的响应实体类
     */
    data class VerifyResponse(
        val code: Int,  // 校验是否成功
        val message: String,   // 提示信息（如“登录成功”或“验证码错误”）
        val data: VerifyData?  // 成功时返回的用户数据（含Token）
    )

    /**
     * 校验成功返回的用户数据
     */
    data class VerifyData(
        val token: String,     // 登录凭证Token
        val userId: String     // 用户ID（可选，根据后端返回字段调整）
    )
}
