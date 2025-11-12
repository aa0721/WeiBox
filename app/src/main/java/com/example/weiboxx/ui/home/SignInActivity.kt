package com.example.weiboxx.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.ViewModelProvider
import com.example.weiboxx.R
import com.example.weiboxx.database.AppDatabase
import com.example.weiboxx.repository.SignInRepository
import com.example.weiboxx.ui.welcome.SignInViewModel

class SignInActivity : ComponentActivity() {

    private lateinit var viewModel: SignInViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sign_in)

        val dao = AppDatabase.getDatabase(this).signInDao()
        val repository = SignInRepository(dao)
        viewModel = SignInViewModel(repository)

        val btnSignIn = findViewById<Button>(R.id.btnSignIn)
        val tvDays = findViewById<TextView>(R.id.tvDays)

        btnSignIn.setOnClickListener {
            viewModel.signIn()
        }

        viewModel.signInResult.observe(this) { success ->
            if (success) {
                Toast.makeText(this, "签到成功！", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "今天已经签到过了", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.consecutiveDays.observe(this) { days ->
            tvDays.text = "已连续签到 $days 天"
        }

        viewModel.loadConsecutiveDays()
    }
}