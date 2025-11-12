package com.example.weiboxx.ui.welcome

import androidx.lifecycle.*
import com.example.weiboxx.repository.SignInRepository
import kotlinx.coroutines.launch

class SignInViewModel(private val repository: SignInRepository) : ViewModel() {

    private val _signInResult = MutableLiveData<Boolean>()
    val signInResult: LiveData<Boolean> = _signInResult

    private val _consecutiveDays = MutableLiveData<Int>()
    val consecutiveDays: LiveData<Int> = _consecutiveDays

    fun signIn() {
        viewModelScope.launch {
            val success = repository.signIn()
            _signInResult.value = success
            _consecutiveDays.value = repository.getConsecutiveDays()
        }
    }

    fun loadConsecutiveDays() {
        viewModelScope.launch {
            _consecutiveDays.value = repository.getConsecutiveDays()
        }
    }
}