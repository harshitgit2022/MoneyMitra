package com.example.moneymitra.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FinanceViewModel @Inject constructor() : ViewModel() {
    val welcomeMessage = "Track your income & expenses easily!"
}