package com.doc4u.pro.viewmodel

import androidx.lifecycle.ViewModel
import com.doc4u.pro.R
import com.doc4u.pro.core.model.OnboardingPage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor() : ViewModel() {
    private val _pages = MutableStateFlow(
        listOf(
            OnboardingPage(
                title = "Manage all documents in one place",
                description = "Centralize your workspace with a unified viewer for all your professional files.",
                image = R.drawable.digi_img
            ),
            OnboardingPage(
                title = "All-in-one Document Reader",
                description = "Read PDF, DOCX, XLSX, and more with ease.",
                image = R.drawable.digi_img
            ),
            OnboardingPage(
                title = "Secure & Private",
                description = "Your documents are stored securely on your device.",
                image = R.drawable.digi_img
            )
        )
    )
    val pages: StateFlow<List<OnboardingPage>> = _pages.asStateFlow()

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    fun onNextPage() {
        if (_currentPage.value < _pages.value.size - 1) {
            _currentPage.value += 1
        }
    }

    fun onSkip() {
        _currentPage.value = _pages.value.size - 1
    }
}
